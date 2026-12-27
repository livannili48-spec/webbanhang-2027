const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(db.collection("reviews").where("productId", "==", "p_phone_1").where("visibility", "==", "PUBLIC").get());
  await assertFails(db.collection("reviews").doc("rev_1").set({
    productId: "p_phone_1",
    authorId: ALICE_UID,
    authorName: "Alice",
    rating: 5,
    comment: "Great",
    visibility: "PUBLIC",
    createdAt: now,
    updatedAt: now,
  }));
});

test("User profile: owner CRUD works, cross-user read & tier escalation fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Nguyễn Minh Anh",
      email: "anh@example.com",
      phone: "0901234567",
      address: "123 Lê Lợi, Q1, TP.HCM",
      memberTier: "MEMBER",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      phone: "0987654321",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Role/tier escalation blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      memberTier: "GOLD",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field blocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user PII read blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({
    displayName: "Hack",
    updatedAt: new Date(Date.now() - 500),
  }));
});

test("Cart items & Favorites: owner operations succeed, extra id field & cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("p_phone_1").set({
      productId: "p_phone_1",
      productName: "TitanPhone 16 Pro",
      brand: "Apple",
      categoryId: "phone",
      price: 29990000,
      originalPrice: 33990000,
      imageKey: "phone",
      selectedVariant: "Titan Tự Nhiên",
      quantity: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("p_phone_1").update({
      quantity: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("p_phone_1").update({
      quantity: 150,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").doc("p_phone_2").set({
      id: "p_phone_2",
      productId: "p_phone_2",
      productName: "Bad",
      brand: "Apple",
      categoryId: "phone",
      price: 1000,
      originalPrice: 1000,
      imageKey: "phone",
      selectedVariant: "Đen",
      quantity: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("favorites").doc("p_phone_1").set({
      productId: "p_phone_1",
      productName: "TitanPhone 16 Pro",
      brand: "Apple",
      categoryId: "phone",
      price: 29990000,
      imageKey: "phone",
      rating: 4.9,
      createdAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cartItems").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("favorites").get());
});

test("Orders: create, advance, cancel, terminal lock, and no delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      orderCode: "LM3D-202601",
      itemsSummary: ["p_phone_1|TitanPhone 16 Pro|Titan Tự Nhiên|1|29990000|phone"],
      itemCount: 1,
      subtotal: 29990000,
      shippingFee: 0,
      discount: 50000,
      totalAmount: 29940000,
      customerName: "Nguyễn Minh Anh",
      customerPhone: "0901234567",
      shippingAddress: "123 Lê Lợi, Q1, TP.HCM",
      voucherCode: "MOMO3D50",
      paymentMethod: "MOMO_3D",
      paymentStatus: "PAID_DEMO",
      orderStatus: "CONFIRMED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Advance status CONFIRMED -> SHIPPING -> DELIVERED
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      orderStatus: "SHIPPING",
      paymentStatus: "PAID_DEMO",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      orderStatus: "DELIVERED",
      paymentStatus: "PAID_DEMO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: cannot revert DELIVERED to CANCELLED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      orderStatus: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Tampering totalAmount fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      totalAmount: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_2").set({
      userId: ALICE_UID,
      orderCode: "LM3D-FUTURE",
      itemsSummary: ["p_phone_1|TitanPhone|Đen|1|1000|phone"],
      itemCount: 1,
      subtotal: 1000,
      shippingFee: 0,
      discount: 0,
      totalAmount: 1000,
      customerName: "Anh",
      customerPhone: "0901234567",
      shippingAddress: "123 Lê Lợi, Q1",
      paymentMethod: "COD",
      paymentStatus: "PENDING",
      orderStatus: "PENDING",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  await assertFails(aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").delete());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").get());
});

test("Notifications: owner create, mark seen, delete; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("noti_1").set({
      title: "Thanh toán MoMo 3D thành công",
      body: "Đơn hàng LM3D-202601 đã được xác nhận.",
      type: "PAYMENT",
      seen: false,
      orderCode: "LM3D-202601",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("noti_1").update({
      seen: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("noti_1").delete());
});

test("Reviews: scoped public list works, author-only edit/delete enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").set({
      productId: "p_phone_1",
      authorId: ALICE_UID,
      authorName: "Minh Anh",
      rating: 5,
      comment: "Giao hàng cực nhanh, đóng gói 3D đẹp mắt!",
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Scoped query matching client repository succeeds
  await assertSucceeds(
    bobDb.collection("reviews")
      .where("productId", "==", "p_phone_1")
      .where("visibility", "==", "PUBLIC")
      .get()
  );

  // Author can edit
  await assertSucceeds(
    aliceDb.collection("reviews").doc("rev_1").update({
      rating: 4,
      comment: "Rất hài lòng với sản phẩm.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Non-author cannot edit or delete
  await assertFails(
    bobDb.collection("reviews").doc("rev_1").update({
      comment: "Fake review",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("reviews").doc("rev_1").delete());

  // Cannot spoof authorId
  await assertFails(
    bobDb.collection("reviews").doc("rev_2").set({
      productId: "p_phone_1",
      authorId: ALICE_UID,
      authorName: "Spoof",
      rating: 1,
      comment: "Bad",
      visibility: "PUBLIC",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("reviews").doc("rev_1").delete());
});
