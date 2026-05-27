package com.example.billiard.domain.model

/**
 * Hóa đơn được hiển thị trong bước xem trước và xác nhận thanh toán.
 *
 * Tổng tiền trả về là kết quả backend tính tại thời điểm tải chi tiết; backend
 * tiếp tục tính lại khi yêu cầu chốt hóa đơn được gửi.
 */
data class Invoice(
    val id: Int,
    val startTime: String,
    val endTime: String?,
    val status: String,
    val paymentMethod: String?,
    val serviceAmount: Double?,
    val productAmount: Double?,
    val taxAmount: Double,
    val totalAmount: Double,
    val voucherId: Int?,
    val voucherCode: String?,
    val employeeId: Int,
    val employeeName: String,
    val billiardTableId: Int,
    val billiardTableName: String,
    val orderDetails: List<OrderDetail>?
)
