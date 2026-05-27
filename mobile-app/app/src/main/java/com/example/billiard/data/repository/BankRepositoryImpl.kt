package com.example.billiard.data.repository

import com.example.billiard.core.base.BaseRepository
import com.example.billiard.core.network.Resource
import com.example.billiard.data.mapper.toDomain
import com.example.billiard.data.mapper.toDto
import com.example.billiard.data.remote.api.BankApiService
import com.example.billiard.domain.model.Bank
import com.example.billiard.domain.model.CreateBankParam
import com.example.billiard.domain.model.UpdateBankParam
import com.example.billiard.domain.model.VietQr
import com.example.billiard.domain.repository.BankRepository
import javax.inject.Inject

/**
 * Chuyển các API ngân hàng/VietQR sang model domain và chuẩn hóa lỗi qua [safeApiCall].
 */
class BankRepositoryImpl @Inject constructor(
    private val api: BankApiService
) : BaseRepository(), BankRepository {

    /** Tải danh sách tài khoản hiển thị trong trang quản trị ngân hàng. */
    override suspend fun getBanks(): Resource<List<Bank>> {
        return safeApiCall(
            apiCall = { api.getBanks() },
            mapper = { listDto -> listDto.map { it.toDomain() } }
        )
    }

    /** Gửi thông tin tài khoản mới đến backend. */
    override suspend fun createBank(param: CreateBankParam): Resource<Bank> {
        return safeApiCall(
            apiCall = { api.createBank(param.toDto()) },
            mapper = { it.toDomain() }
        )
    }

    /** Cập nhật tài khoản, bao gồm thao tác chọn tài khoản active. */
    override suspend fun updateBank(param: UpdateBankParam): Resource<Bank> {
        return safeApiCall(
            apiCall = { api.updateBank(param.toDto()) },
            mapper = { it.toDomain() }
        )
    }

    /** Yêu cầu backend xóa mềm tài khoản ngân hàng. */
    override suspend fun deleteBank(bankId: Int): Resource<String> {
        return safeApiCall(
            apiCall = { api.deleteBank(bankId) },
            mapper = { "Xóa tài khoản ngân hàng thành công" }
        )
    }

    /** Lấy ảnh VietQR của một hóa đơn; backend tự chọn tài khoản active. */
    override suspend fun getVietQr(invoiceId: Int): Resource<VietQr> {
        return safeApiCall(
            apiCall = { api.getVietQr(invoiceId) },
            mapper = { it.toDomain() }
        )
    }

    /** Lấy tài khoản active để kiểm tra hệ thống đã cấu hình nhận QR. */
    override suspend fun getActive(): Resource<Bank> {
        return safeApiCall(
            apiCall = { api.getActive() },
            mapper = { it.toDomain() }
        )
    }
}
