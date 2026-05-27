package com.example.billiard.data.repository

import com.example.billiard.core.base.BaseRepository
import com.example.billiard.core.network.Resource
import com.example.billiard.data.mapper.toDomain
import com.example.billiard.data.mapper.toDto
import com.example.billiard.data.remote.api.InvoiceApiService
import com.example.billiard.domain.model.CreateInvoiceParam
import com.example.billiard.domain.model.Invoice
import com.example.billiard.domain.model.UpdateInvoiceParam
import com.example.billiard.domain.repository.InvoiceRepository
import javax.inject.Inject

/** Repository điều phối REST API hóa đơn và model dùng trong giao diện thanh toán. */
class InvoiceRepositoryImpl @Inject constructor(
    private val api: InvoiceApiService
) : BaseRepository(), InvoiceRepository {

    /** Tải danh sách hóa đơn. */
    override suspend fun getInvoices(): Resource<List<Invoice>> {
        return safeApiCall(
            apiCall = { api.getInvoices() },
            mapper = { listDto -> listDto.map { it.toDomain() } }
        )
    }

    /** Tải chi tiết/tổng tiền xem trước của hóa đơn. */
    override suspend fun getInvoiceById(invoiceId: Int): Resource<Invoice> {
        return safeApiCall(
            apiCall = { api.getInvoiceById(invoiceId) },
            mapper = { it.toDomain() }
        )
    }

    /** Mở hóa đơn sử dụng bàn mới. */
    override suspend fun createInvoice(param: CreateInvoiceParam): Resource<Invoice> {
        return safeApiCall(
            apiCall = { api.createInvoice(param.toDto()) },
            mapper = { it.toDomain() }
        )
    }

    /** Chốt hóa đơn và nhận kết quả tiền đã được backend tính lại. */
    override suspend fun updateInvoice(param: UpdateInvoiceParam): Resource<Invoice> {
        return safeApiCall(
            apiCall = { api.updateInvoice(param.toDto()) },
            mapper = { it.toDomain() }
        )
    }

    /** Xóa mềm hóa đơn khỏi backend. */
    override suspend fun deleteInvoice(invoiceId: Int): Resource<String> {
        return safeApiCall(
            apiCall = { api.deleteInvoice(invoiceId) },
            mapper = { "Xóa hóa đơn thành công" }
        )
    }
}
