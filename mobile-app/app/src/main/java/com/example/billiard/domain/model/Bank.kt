package com.example.billiard.domain.model

/**
 * Tài khoản nhận chuyển khoản hiển thị trên mobile.
 *
 * @property bankStatus `true` khi backend chọn tài khoản này để tạo QR.
 */
data class Bank(
    val id: Int,
    val bankBin: String,
    val bankAccountNo: String,
    val bankAccountName: String,
    val bankStatus: Boolean,
    val bankName: String,
    val bankShortName: String,
    val bankLogo: String
)

/** Dữ liệu mã QR trả về để màn thanh toán hiển thị ảnh chuyển khoản. */
data class VietQr(
    val qrCode: String,
    val qrImageUrl: String
)
