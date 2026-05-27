package com.example.billiard.domain.repository

import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.CreateInvoiceParam
import com.example.billiard.domain.model.Invoice
import com.example.billiard.domain.model.UpdateInvoiceParam

/** Ranh giới domain cho hóa đơn từ lúc mở bàn tới lúc thanh toán. */
interface InvoiceRepository {
    /** Lấy danh sách hóa đơn. */
    suspend fun getInvoices(): Resource<List<Invoice>>

    /** Lấy hóa đơn cùng tổng tiền xem trước. */
    suspend fun getInvoiceById(invoiceId: Int): Resource<Invoice>

    /** Tạo hóa đơn khi bắt đầu sử dụng bàn. */
    suspend fun createInvoice(param: CreateInvoiceParam): Resource<Invoice>

    /** Chốt hóa đơn với phương thức thanh toán/voucher đã chọn. */
    suspend fun updateInvoice(param: UpdateInvoiceParam): Resource<Invoice>

    /** Xóa mềm hóa đơn và giải phóng bàn. */
    suspend fun deleteInvoice(invoiceId: Int): Resource<String>
}
