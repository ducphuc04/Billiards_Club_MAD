package com.example.billiard.domain.model

/**
 * Voucher hiển thị/chọn tại ứng dụng.
 *
 * @property voucherType `CASH` hoặc `PERCENTAGE` theo contract backend.
 * @property minimumAmount mức hóa đơn tối thiểu để có thể áp mã.
 */
data class Voucher(
    val id: Long,
    val code: String,
    val voucherType: String,
    val value: Double,
    val source: String,
    val status: String,
    val startTime: String,
    val endTime: String,
    val quantity: Int,
    val minimumAmount: Double
)
