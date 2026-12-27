package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class Category(
    val id: String,
    val name: String,
    val iconKey: String,
    val accentHex: Long
)

data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val categoryId: String,
    val price: Long,
    val originalPrice: Long,
    val rating: Double,
    val reviewCount: Int,
    val soldCount: Int,
    val imageKey: String,
    val description: String,
    val variants: List<String>,
    val isFeatured: Boolean = false,
    val isFlashSale: Boolean = false,
    val badge: String? = null
) {
    val discountPercent: Int
        get() = if (originalPrice > price && originalPrice > 0) {
            (((originalPrice - price) * 100) / originalPrice).toInt()
        } else 0
}

data class PromoBanner(
    val id: String,
    val tag: String,
    val title: String,
    val subtitle: String,
    val voucherCode: String,
    val imageKey: String,
    val ctaLabel: String
)

data class Voucher(
    val code: String,
    val title: String,
    val description: String,
    val discountAmount: Long,
    val discountPercent: Int = 0,
    val minOrderAmount: Long,
    val maxDiscount: Long = Long.MAX_VALUE
) {
    fun calculateDiscount(subtotal: Long, shippingFee: Long): Long {
        if (subtotal < minOrderAmount) return 0L
        return when {
            code == "FREESHIP" -> shippingFee
            discountPercent > 0 -> minOf((subtotal * discountPercent) / 100, maxDiscount)
            else -> discountAmount
        }
    }
}

object ProductCatalog {

    val categories: List<Category> = listOf(
        Category("all", "ທັງໝົດ", "grid", 0xFFA50064),
        Category("phone", "ໂທລະສັບ", "phone", 0xFF7B2CBF),
        Category("fashion", "ແຟຊັ່ນ", "fashion", 0xFFD82D8B),
        Category("shoes", "ເກີບ", "shoes", 0xFF0096C7),
        Category("beauty", "ເຄື່ອງສຳອາງ", "beauty", 0xFFE6397A),
        Category("accessories", "ອຸປະກອນເສີມ", "accessories", 0xFF00A86B),
        Category("home", "ເຄື່ອງໃຊ້ເຮືອນ", "home", 0xFFFF8A00)
    )

    val banners: List<PromoBanner> = listOf(
        PromoBanner(
            id = "b_momo3d",
            tag = "ໂປຣໂມຊັ່ນ MOMO 3D",
            title = "ມະຫາກຳຊື້ເຄື່ອງ 3D",
            subtitle = "ຫຼຸດທັນທີ 50.000 ₭ ເມື່ອຊຳລະຜ່ານກະເປົາເງິນ MoMo 3D",
            voucherCode = "MOMO3D50",
            imageKey = "hero",
            ctaLabel = "ຮັບສ່ວນຫຼຸດ"
        ),
        PromoBanner(
            id = "b_tech",
            tag = "ເຕັກໂນໂລຊີລະດັບພຣີມ້ຽມ",
            title = "ຄໍເລັກຊັ່ນ Titan 2026",
            subtitle = "ສົ່ງຟຣີທົ່ວປະເທດສຳລັບຄຳສັ່ງຊື້ແຕ່ 500.000 ₭ ຂຶ້ນໄປ",
            voucherCode = "FREESHIP",
            imageKey = "tech_banner",
            ctaLabel = "ຄົ້ນພົບ"
        ),
        PromoBanner(
            id = "b_beauty",
            tag = "ຄວາມງາມ & ສະໄຕລ໌",
            title = "Glow Up ຫຼຸດສູງສຸດ 35%",
            subtitle = "ໃສ່ລະຫັດ GIAM10 ຮັບສ່ວນຫຼຸດເພີ່ມ 10% ທຸກຄຳສັ່ງຊື້",
            voucherCode = "GIAM10",
            imageKey = "beauty_banner",
            ctaLabel = "ເບິ່ງໂປຣ"
        )
    )

    val vouchers: List<Voucher> = listOf(
        Voucher(
            code = "MOMO3D50",
            title = "ຫຼຸດ 50.000 ₭ MoMo 3D",
            description = "ໃຊ້ໄດ້ກັບຄຳສັ່ງຊື້ແຕ່ 300.000 ₭ ຂຶ້ນໄປ",
            discountAmount = 50_000L,
            minOrderAmount = 300_000L
        ),
        Voucher(
            code = "FREESHIP",
            title = "ສົ່ງຟຣີທົ່ວປະເທດ",
            description = "ສົ່ງຟຣີມາດຕະຖານສຳລັບຄຳສັ່ງຊື້ແຕ່ 200.000 ₭",
            discountAmount = 25_000L,
            minOrderAmount = 200_000L
        ),
        Voucher(
            code = "GIAM10",
            title = "ຫຼຸດ 10% ທັງຮ້ານ",
            description = "ຫຼຸດສູງສຸດ 150.000 ₭ ສຳລັບຄຳສັ່ງຊື້ແຕ່ 500.000 ₭",
            discountAmount = 0L,
            discountPercent = 10,
            minOrderAmount = 500_000L,
            maxDiscount = 150_000L
        )
    )

    val products: List<Product> = listOf(
        Product(
            id = "p_phone_1",
            name = "TitanPhone 16 Pro Max 256GB",
            brand = "Apple",
            categoryId = "phone",
            price = 25_990_000L,
            originalPrice = 29_990_000L,
            rating = 4.9,
            reviewCount = 428,
            soldCount = 1240,
            imageKey = "phone",
            description = "ຕົວເຄື່ອງໄທທານຽມນ້ຳໜັກເບົາ, ກ້ອງຊູມ 5x ຄົມຊັດ, ໜ້າຈໍ Super Retina XDR 120Hz ແລະ ແບັດເຕີຣີໃຊ້ໄດ້ໝົດມື້.",
            variants = listOf("ໄທທານຽມທຳມະຊາດ", "ໄທທານຽມດຳ", "ໄທທານຽມບົວ"),
            isFeatured = true,
            isFlashSale = true,
            badge = "HOT"
        ),
        Product(
            id = "p_earbuds_1",
            name = "AirPods Pro 3D Spatial ANC",
            brand = "Apple",
            categoryId = "accessories",
            price = 4_890_000L,
            originalPrice = 5_690_000L,
            rating = 4.8,
            reviewCount = 312,
            soldCount = 980,
            imageKey = "earbuds",
            description = "ຫູຟັງໄຮ້ສາຍຕັດສຽງລົບກວນອັດສະລິຍະ, ສຽງຮອບທິດທາງ 3D ຄົມຊັດ ພ້ອມກ່ອງສາກ MagSafe ກະທັດຮັດ.",
            variants = listOf("ສີຂາວໄຂ່ມຸກ", "ສີເງິນເມທາລິກ"),
            isFeatured = true,
            isFlashSale = true,
            badge = "SALE"
        ),
        Product(
            id = "p_watch_1",
            name = "Galaxy Watch Ultra S9",
            brand = "Samsung",
            categoryId = "accessories",
            price = 7_590_000L,
            originalPrice = 8_990_000L,
            rating = 4.7,
            reviewCount = 186,
            soldCount = 540,
            imageKey = "watch",
            description = "ໂມງອັດສະລິຍະຂອບໄທທານຽມກັນນ້ຳ 10ATM, ວັດອັດຕາການເຕັ້ນຫົວໃຈ, ການນອນ ແລະ GPS ຄູ່ແມ້ນຍຳສູງ.",
            variants = listOf("ສີດຳ Graphite", "ສີເງິນ Titan", "ສີຟ້າເຂັ້ມ"),
            isFeatured = true
        ),
        Product(
            id = "p_bag_1",
            name = "ກະເປົາໜັງ Sculpted Magenta",
            brand = "Zara",
            categoryId = "fashion",
            price = 1_590_000L,
            originalPrice = 2_190_000L,
            rating = 4.8,
            reviewCount = 245,
            soldCount = 870,
            imageKey = "bag",
            description = "ດີໄຊນ໌ຊົງ 3D ທັນສະໄໝ, ໜັງຄຸນນະພາບສູງພ້ອມຕົວລັອກສີທອງ ແລະ ສາຍສະພາຍຖອດອອກໄດ້.",
            variants = listOf("ສີບົວ Magenta", "ສີຄຣີມນົມ", "ສີດຳຄລາສຊິກ"),
            isFeatured = true,
            isFlashSale = true,
            badge = "TREND"
        ),
        Product(
            id = "p_sneakers_1",
            name = "ເກີບ Sneaker Nova Run Magenta 3D",
            brand = "Nike",
            categoryId = "shoes",
            price = 2_390_000L,
            originalPrice = 2_990_000L,
            rating = 4.9,
            reviewCount = 510,
            soldCount = 1650,
            imageKey = "sneakers",
            description = "ພື້ນເກີບຮອງຮັບແຮງກະແທກນຸ່ມນວນ, ຜ້າຕາໜ່າງລະບາຍອາກາດນ້ຳໜັກເບົາ ພ້ອມສີບົວ Magenta ໂດດເດັ່ນ.",
            variants = listOf("ໄຊສ໌ 38 - ຂາວ/ບົວ", "ໄຊສ໌ 40 - ຂາວ/ບົວ", "ໄຊສ໌ 42 - ຂາວ/ບົວ"),
            isFeatured = true,
            isFlashSale = true,
            badge = "ຂາຍດີ"
        ),
        Product(
            id = "p_glasses_1",
            name = "ແວ່ນຕາກັນແດດຂອບໃສ Crystal",
            brand = "Zara",
            categoryId = "fashion",
            price = 590_000L,
            originalPrice = 820_000L,
            rating = 4.6,
            reviewCount = 129,
            soldCount = 610,
            imageKey = "glasses",
            description = "ເລນປ້ອງກັນແສງ UV400, ຂອບໃສນ້ຳໜັກເບົາໃສ່ສະບາຍເຂົ້າກັບທຸກຮູບໜ້າ.",
            variants = listOf("ສີໃສ", "ສີດຳຄວັນ", "ສີບົວອ່ອນ"),
            isFeatured = false
        ),
        Product(
            id = "p_serum_1",
            name = "ເຊຣັ່ມ Rose Glow HA + Niacinamide",
            brand = "Laneige",
            categoryId = "beauty",
            price = 790_000L,
            originalPrice = 1_050_000L,
            rating = 4.9,
            reviewCount = 674,
            soldCount = 2430,
            imageKey = "serum",
            description = "ເຊຣັ່ມບຳລຸງຜິວໃສເພີ່ມຄວາມຊຸ່ມຊື່ນດ້ວຍ Hyaluronic Acid ແລະ ສານສະກັດດອກກຸຫຼາບໃຫ້ຜິວເປັ່ງປັ່ງ.",
            variants = listOf("30ml", "50ml ປະຢັດ"),
            isFeatured = true,
            isFlashSale = true,
            badge = "TOP 1"
        ),
        Product(
            id = "p_lipstick_1",
            name = "ລິບສະຕິກແມັດ Velvet Matte Rose",
            brand = "Dior",
            categoryId = "beauty",
            price = 920_000L,
            originalPrice = 1_120_000L,
            rating = 4.8,
            reviewCount = 388,
            soldCount = 1120,
            imageKey = "lipstick",
            description = "ເນື້ອລິບກຳມະຢີ່ນຸ່ມບໍ່ເຮັດໃຫ້ປາກແຫ້ງ, ຕິດທົນດົນເຖິງ 10 ຊົ່ວໂມງ ສີສວຍທັນສະໄໝ.",
            variants = listOf("ສີບົວດິນ 720", "ສີແດງ 999", "ສີສົ້ມພີຊ 525"),
            isFeatured = true
        ),
        Product(
            id = "p_diffuser_1",
            name = "ເຄື່ອງພົ່ນນ້ຳມັນຫອມເຊຣາມິກ Minimal 3D",
            brand = "Dyson",
            categoryId = "home",
            price = 1_150_000L,
            originalPrice = 1_490_000L,
            rating = 4.7,
            reviewCount = 152,
            soldCount = 490,
            imageKey = "diffuser",
            description = "ຕົວເຄື່ອງເຊຣາມິກດ້ານມິນິມໍ, ລະບົບອັລຕ້າໂຊນິກສຽງງຽບ ຊ່ວຍກະຈາຍກິ່ນຫອມຜ່ອນຄາຍໃນຫ້ອງນອນ.",
            variants = listOf("ສີຂາວຄຣີມ", "ສີບົວອ່ອນ", "ສີເທົາຫີນ"),
            isFeatured = true
        ),
        Product(
            id = "p_phone_2",
            name = "Galaxy S25 Ultra 5G 512GB",
            brand = "Samsung",
            categoryId = "phone",
            price = 22_990_000L,
            originalPrice = 26_990_000L,
            rating = 4.8,
            reviewCount = 290,
            soldCount = 815,
            imageKey = "tech_banner",
            description = "ມາພ້ອມປາກກາ S-Pen ໃນຕົວ, ກ້ອງ 200MP ຊູມຄົມຊັດ ແລະ ກັນນ້ຳກັນຝຸ່ນມາດຕະຖານ IP68.",
            variants = listOf("ສີເທົາ Titan", "ສີດຳສະໜິດ", "ສີມ່ວງລາເວນເດີ"),
            badge = "ໃໝ່"
        ),
        Product(
            id = "p_sneakers_2",
            name = "ເກີບກິລາ CloudStride White",
            brand = "Adidas",
            categoryId = "shoes",
            price = 1_990_000L,
            originalPrice = 2_490_000L,
            rating = 4.7,
            reviewCount = 204,
            soldCount = 740,
            imageKey = "fashion_banner",
            description = "ດີໄຊນ໌ຮຽບຫຼູຈັບຄູ່ໄດ້ກັບທຸກຊຸດ, ພື້ນໂຟມນຸ່ມສະບາຍເໝາະສຳລັບຍ່າງໝົດມື້.",
            variants = listOf("ໄຊສ໌ 37", "ໄຊສ໌ 39", "ໄຊສ໌ 41", "ໄຊສ໌ 43")
        ),
        Product(
            id = "p_beauty_set_1",
            name = "ຊຸດບຳລຸງຜິວ & ນ້ຳຫອມ Mini",
            brand = "Dior",
            categoryId = "beauty",
            price = 1_750_000L,
            originalPrice = 2_350_000L,
            rating = 4.9,
            reviewCount = 178,
            soldCount = 620,
            imageKey = "beauty_banner",
            description = "ກ່ອງຂອງຂວັນ 3D ຫຼູຫຼາປະກອບດ້ວຍເຊຣັ່ມ, ລິບສະຕິກມິນິ ແລະ ນ້ຳຫອມກິ່ນດອກໄມ້ອ່ອນໆ.",
            variants = listOf("ຊຸດດອກກຸຫຼາບ", "ຊຸດສະໝຸນໄພ"),
            badge = "GIFT"
        ),
        Product(
            id = "p_audio_2",
            name = "ລຳໂພງ Bluetooth SoundCore Mini",
            brand = "Sony",
            categoryId = "home",
            price = 1_390_000L,
            originalPrice = 1_750_000L,
            rating = 4.6,
            reviewCount = 135,
            soldCount = 430,
            imageKey = "earbuds",
            description = "ສຽງເບດແໜ້ນ 360 ອົງສາ, ແບັດເຕີຣີໃຊ້ໄດ້ 18 ຊົ່ວໂມງ ກັນນ້ຳ IP67 ພົກພາສະດວກ.",
            variants = listOf("ສີຂາວ", "ສີບົວພີຊ", "ສີດຳດ້ານ")
        ),
        Product(
            id = "p_fashion_2",
            name = "ຊຸດເສື້ອ Tweed & ກະເປົາມິນິ",
            brand = "Zara",
            categoryId = "fashion",
            price = 1_290_000L,
            originalPrice = 1_690_000L,
            rating = 4.7,
            reviewCount = 164,
            soldCount = 520,
            imageKey = "bag",
            description = "ສະໄຕລ໌ຫຼູຫຼາສຸພາບ, ຜ້າທວີດຄຸນນະພາບດີນຸ່ມເບົາລະບາຍອາກາດ.",
            variants = listOf("ໄຊສ໌ S", "ໄຊສ໌ M", "ໄຊສ໌ L")
        ),
        Product(
            id = "p_phone_3",
            name = "Xiaomi 15 Pro 5G 256GB",
            brand = "Xiaomi",
            categoryId = "phone",
            price = 14_990_000L,
            originalPrice = 17_490_000L,
            rating = 4.8,
            reviewCount = 214,
            soldCount = 640,
            imageKey = "phone",
            description = "ກ້ອງ Leica ຄົມຊັດລະດັບມືອາຊີບ, ຊິບ Snapdragon ລຸ້ນໃໝ່ ແລະ ສາກໄວ HyperCharge 120W.",
            variants = listOf("ສີດຳ Ceramic", "ສີເງິນ Titanium", "ສີຂຽວ Emerald"),
            isFeatured = true,
            isFlashSale = true,
            badge = "ໃໝ່"
        ),
        Product(
            id = "p_phone_4",
            name = "Samsung Galaxy A56 5G 128GB",
            brand = "Samsung",
            categoryId = "phone",
            price = 8_990_000L,
            originalPrice = 10_490_000L,
            rating = 4.7,
            reviewCount = 192,
            soldCount = 720,
            imageKey = "tech_banner",
            description = "ໜ້າຈໍ Super AMOLED 120Hz ສີສົດໃສ, ກ້ອງ 50MP ກັນສັ່ນ OIS ແລະ ແບັດເຕີຣີ 5000mAh ໃຊ້ໄດ້ດົນ.",
            variants = listOf("ສີຟ້າ Iceblue", "ສີດຳ Graphite", "ສີບົວ Awesome Pink"),
            isFlashSale = true,
            badge = "SALE"
        ),
        Product(
            id = "p_acc_3",
            name = "Sony WF-1000XM5 Wireless ANC",
            brand = "Sony",
            categoryId = "accessories",
            price = 5_490_000L,
            originalPrice = 6_490_000L,
            rating = 4.9,
            reviewCount = 268,
            soldCount = 590,
            imageKey = "earbuds",
            description = "ຕັດສຽງລົບກວນລະດັບທັອບ, ຮອງຮັບ Hi-Res Audio ໄຮ້ສາຍ ແລະ ໃສ່ສະບາຍກະທັດຮັດຕະຫຼອດມື້.",
            variants = listOf("ສີດຳດ້ານ", "ສີເງິນ Platinum"),
            isFeatured = true,
            badge = "TOP"
        ),
        Product(
            id = "p_acc_4",
            name = "Apple Watch Series 10 45mm",
            brand = "Apple",
            categoryId = "accessories",
            price = 9_790_000L,
            originalPrice = 11_290_000L,
            rating = 4.9,
            reviewCount = 305,
            soldCount = 810,
            imageKey = "watch",
            description = "ຈໍຂະໜາດໃຫຍ່ບາງເບົາຂຶ້ນ, ວັດອອກຊີເຈນໃນເລືອດ, ຕິດຕາມການອອກກຳລັງກາຍ ແລະ ສາກໄວ 80% ໃນ 30 ນາທີ.",
            variants = listOf("ສີດຳ Jet Black", "ສີທອງ Rose Gold", "ສີເງິນ"),
            isFeatured = true,
            isFlashSale = true,
            badge = "HOT"
        ),
        Product(
            id = "p_fashion_3",
            name = "ກະເປົາຖື Mini Quilted Rose",
            brand = "Charles & Keith",
            categoryId = "fashion",
            price = 1_190_000L,
            originalPrice = 1_550_000L,
            rating = 4.8,
            reviewCount = 187,
            soldCount = 650,
            imageKey = "bag",
            description = "ລາຍຫຍິບຕາໝາກຮຸກຫຼູຫຼາ, ໜັງນຸ່ມລະອຽດພ້ອມສາຍໂສ້ສີທອງປັບຄວາມຍາວໄດ້.",
            variants = listOf("ສີບົວ Rose", "ສີຂາວໄຂ່ມຸກ", "ສີດຳ"),
            isFeatured = true,
            badge = "TREND"
        ),
        Product(
            id = "p_fashion_4",
            name = "ແວ່ນຕາກັນແດດ Polarized Aviator",
            brand = "Ray-Ban",
            categoryId = "fashion",
            price = 1_690_000L,
            originalPrice = 2_190_000L,
            rating = 4.8,
            reviewCount = 143,
            soldCount = 470,
            imageKey = "glasses",
            description = "ເລນໂພລາໄຣສ໌ຫຼຸດແສງສະທ້ອນ UV400, ຂອບໂລຫະເບົາທົນທານເໝາະກັບທັງຊາຍ ແລະ ຍິງ.",
            variants = listOf("ຂອບທອງ / ເລນຂຽວ", "ຂອບເງິນ / ເລນດຳ"),
            isFlashSale = false
        ),
        Product(
            id = "p_shoes_3",
            name = "Puma Velocity Nitro 3D Run",
            brand = "Puma",
            categoryId = "shoes",
            price = 1_890_000L,
            originalPrice = 2_390_000L,
            rating = 4.8,
            reviewCount = 229,
            soldCount = 780,
            imageKey = "sneakers",
            description = "ພື້ນໂຟມ Nitro ຄືນແຮງສົ່ງນຸ່ມສະບາຍ, ໜ້າຜ້າລະບາຍອາກາດດີເໝາະກັບການແລ່ນ ແລະ ໃສ່ປະຈຳວັນ.",
            variants = listOf("ໄຊສ໌ 38", "ໄຊສ໌ 40", "ໄຊສ໌ 42"),
            isFeatured = true,
            isFlashSale = true,
            badge = "ຂາຍດີ"
        ),
        Product(
            id = "p_shoes_4",
            name = "New Balance 530 Retro Silver",
            brand = "New Balance",
            categoryId = "shoes",
            price = 2_190_000L,
            originalPrice = 2_690_000L,
            rating = 4.9,
            reviewCount = 342,
            soldCount = 930,
            imageKey = "fashion_banner",
            description = "ສະໄຕລ໌ Retro Y2K ສຸດຮິດ, ພື້ນ ABZORB ຮອງຮັບແຮງກະແທກດີ ໃສ່ແລ້ວເບົາສະບາຍທັງມື້.",
            variants = listOf("ໄຊສ໌ 37", "ໄຊສ໌ 39", "ໄຊສ໌ 41", "ໄຊສ໌ 43"),
            isFeatured = true,
            badge = "TREND"
        ),
        Product(
            id = "p_beauty_2",
            name = "ຄຣີມກັນແດດ Aqua Glow SPF50+ PA++++",
            brand = "Laneige",
            categoryId = "beauty",
            price = 520_000L,
            originalPrice = 680_000L,
            rating = 4.9,
            reviewCount = 418,
            soldCount = 1520,
            imageKey = "serum",
            description = "ເນື້ອເຈວບາງເບົາຊຶມໄວບໍ່ໜຽວເໜີ້, ປ້ອງກັນແສງແດດ UVA/UVB ແລະ ຊ່ວຍເພີ່ມຄວາມຊຸ່ມຊື່ນ.",
            variants = listOf("50ml", "100ml ຄຸ້ມຄ່າ"),
            isFlashSale = true,
            badge = "HOT"
        ),
        Product(
            id = "p_home_3",
            name = "ເຄື່ອງຟອກອາກາດ & ກິ່ນຫອມ PureMist",
            brand = "Philips",
            categoryId = "home",
            price = 2_450_000L,
            originalPrice = 2_990_000L,
            rating = 4.7,
            reviewCount = 119,
            soldCount = 360,
            imageKey = "diffuser",
            description = "ກອງຝຸ່ນ PM2.5 ລະດັບ 99.97% ພ້ອມຊ່ອງກະຈາຍກິ່ນຫອມອ່ອນໆ, ສຽງງຽບເໝາະກັບຫ້ອງນອນ 35m².",
            variants = listOf("ສີຂາວ Minimal", "ສີເທົາອ່ອນ"),
            isFeatured = true,
            badge = "ໃໝ່"
        )
    )

    val brands: List<String> by lazy {
        listOf("ທັງໝົດ") + products.map { it.brand }.distinct().sorted()
    }

    fun findById(id: String): Product? = products.firstOrNull { it.id == id }

    fun findVoucher(code: String): Voucher? {
        val normalized = code.trim().uppercase()
        return vouchers.firstOrNull { it.code == normalized }
    }

    @DrawableRes
    fun resolveDrawable(imageKey: String): Int = when (imageKey) {
        "hero" -> R.drawable.img_hero_mega_sale
        "tech_banner" -> R.drawable.img_cat_tech_3d
        "fashion_banner" -> R.drawable.img_cat_fashion_shoes_3d
        "beauty_banner" -> R.drawable.img_cat_beauty_home_3d
        "phone" -> R.drawable.img_prod_phone
        "earbuds" -> R.drawable.img_prod_earbuds
        "watch" -> R.drawable.img_prod_watch
        "bag" -> R.drawable.img_prod_bag
        "glasses" -> R.drawable.img_prod_glasses
        "sneakers" -> R.drawable.img_prod_sneakers
        "serum" -> R.drawable.img_prod_serum
        "lipstick" -> R.drawable.img_prod_lipstick
        "diffuser" -> R.drawable.img_prod_diffuser
        else -> R.drawable.img_hero_mega_sale
    }
}
