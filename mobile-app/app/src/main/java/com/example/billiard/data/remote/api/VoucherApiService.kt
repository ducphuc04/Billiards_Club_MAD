package com.example.billiard.data.remote.api

import com.example.billiard.data.remote.dto.request.CreateVoucherRequest
import com.example.billiard.data.remote.dto.request.UpdateVoucherRequest
import com.example.billiard.data.remote.dto.response.ApiResponse
import com.example.billiard.data.remote.dto.response.VoucherDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit contract cho quản trị và lựa chọn voucher khi thanh toán.
 */
interface VoucherApiService {

    /** Lấy voucher active để hiển thị cho quản trị hoặc người thu ngân. */
    @GET("api/v1/vouchers")
    suspend fun getActiveVouchers(): Response<ApiResponse<List<VoucherDto>>>

    /** Lấy chi tiết một voucher khi mở màn sửa. */
    @GET("api/v1/vouchers/{voucherId}")
    suspend fun getVoucherById(
        @Path("voucherId") voucherId: Long
    ): Response<ApiResponse<VoucherDto>>

    /** Tạo voucher mới; code hiển thị được backend sinh tự động. */
    @POST("api/v1/vouchers")
    suspend fun createVoucher(
        @Body request: CreateVoucherRequest
    ): Response<ApiResponse<VoucherDto>>

    /** Cập nhật trạng thái, thời hạn và số lượng còn dùng được của voucher. */
    @PATCH("api/v1/vouchers/{voucherId}")
    suspend fun updateVoucher(
        @Path("voucherId") voucherId: Long,
        @Body request: UpdateVoucherRequest
    ): Response<ApiResponse<VoucherDto>>

    /**
     * Yêu cầu lọc voucher theo tổng tiền hóa đơn.
     *
     * Lưu ý contract hiện chưa đồng nhất: backend triển khai `GET` với query
     * `totalBillAmount`, trong khi khai báo mobile hiện dùng `POST` và body.
     * Phương thức này chỉ sử dụng được sau khi hai phía thống nhất contract.
     */
    @POST("api/v1/vouchers/validate_vouchers")
    suspend fun validateVouchers(
        @Body totalBillAmount: Double
    ): Response<ApiResponse<List<VoucherDto>>>

    /** Xóa mềm voucher khỏi danh sách sử dụng. */
    @DELETE("api/v1/vouchers/{voucherId}")
    suspend fun deleteVoucher(
        @Path("voucherId") voucherId: Long
    ): Response<ApiResponse<String>>
}
