package com.example.billiard.data.remote.api

import com.example.billiard.data.remote.dto.request.CreateInvoiceRequest
import com.example.billiard.data.remote.dto.request.UpdateInvoiceRequest
import com.example.billiard.data.remote.dto.response.ApiResponse
import com.example.billiard.data.remote.dto.response.InvoiceDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit contract cho vòng đời hóa đơn sử dụng bàn và bước chốt thanh toán.
 */
interface InvoiceApiService {

    /** Lấy danh sách hóa đơn chưa xóa mềm. */
    @GET("api/v1/invoices")
    suspend fun getInvoices(): Response<ApiResponse<List<InvoiceDto>>>

    /**
     * Lấy hóa đơn để hiển thị trang thanh toán; backend tính lại tiền theo thời điểm gọi.
     */
    @GET("api/v1/invoices/{invoiceId}")
    suspend fun getInvoiceById(
        @Path("invoiceId") invoiceId: Int
    ): Response<ApiResponse<InvoiceDto>>

    /** Mở hóa đơn mới khi nhân viên nhận bàn. */
    @POST("api/v1/invoices")
    suspend fun createInvoice(
        @Body request: CreateInvoiceRequest
    ): Response<ApiResponse<InvoiceDto>>

    /** Chốt hóa đơn với voucher/phương thức thanh toán đã chọn. */
    @PUT("api/v1/invoices")
    suspend fun updateInvoice(
        @Body request: UpdateInvoiceRequest
    ): Response<ApiResponse<InvoiceDto>>

    /** Xóa mềm hóa đơn và giải phóng bàn. */
    @DELETE("api/v1/invoices/{invoiceId}")
    suspend fun deleteInvoice(
        @Path("invoiceId") invoiceId: Int
    ): Response<ApiResponse<String>>

}
