package com.example.billiard.data.remote.api

import com.example.billiard.data.remote.dto.request.CreateBankRequest
import com.example.billiard.data.remote.dto.request.UpdateBankRequest
import com.example.billiard.data.remote.dto.response.ApiResponse
import com.example.billiard.data.remote.dto.response.BankDto
import com.example.billiard.data.remote.dto.response.VietQrDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Retrofit contract cho tài khoản nhận tiền và mã VietQR.
 *
 * Mã QR được backend tạo từ hóa đơn và tài khoản active, vì vậy tham số route
 * `vietqr/{id}` mang ý nghĩa `invoiceId`, không phải `bankId`.
 */
interface BankApiService {

    /** Lấy tất cả tài khoản ngân hàng chưa bị xóa mềm. */
    @GET("api/v1/banks")
    suspend fun getBanks(): Response<ApiResponse<List<BankDto>>>

    /** Tạo tài khoản nhận tiền mới, backend mặc định chưa kích hoạt tài khoản này. */
    @Headers("Content-Type: application/json")
    @POST("api/v1/banks")
    suspend fun createBank(
        @Body request: CreateBankRequest
    ): Response<ApiResponse<BankDto>>

    /** Cập nhật thông tin hoặc chọn tài khoản làm tài khoản active. */
    @Headers("Content-Type: application/json")
    @PUT("api/v1/banks")
    suspend fun updateBank(
        @Body request: UpdateBankRequest
    ): Response<ApiResponse<BankDto>>

    /** Xóa mềm một tài khoản khỏi cấu hình nhận tiền. */
    @DELETE("api/v1/banks/{bankId}")
    suspend fun deleteBank(
        @Path("bankId") bankId: Int
    ): Response<ApiResponse<String>>

    /**
     * Yêu cầu backend sinh QR cho số tiền của hóa đơn đang thanh toán.
     *
     * @param invoiceId mã hóa đơn; backend tự tìm tài khoản active để nhận tiền
     */
    @GET("api/v1/banks/vietqr/{id}")
    suspend fun getVietQr(
        @Path("id") invoiceId: Int
    ): Response<ApiResponse<VietQrDto>>

    /** Lấy tài khoản hiện được dùng để nhận thanh toán QR. */
    @GET("api/v1/banks/active")
    suspend fun getActive(
    ): Response<ApiResponse<BankDto>>
}
