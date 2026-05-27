package com.example.billiard.domain.repository

import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.CreateVoucherParam
import com.example.billiard.domain.model.UpdateVoucherParam
import com.example.billiard.domain.model.Voucher

/** Ranh giới domain cho CRUD và lựa chọn voucher trong thanh toán. */
interface VoucherRepository {
    /** Lấy voucher active hiện có. */
    suspend fun getActiveVouchers(): Resource<List<Voucher>>

    /** Lấy chi tiết voucher phục vụ chỉnh sửa. */
    suspend fun getVoucherById(voucherId: Long): Resource<Voucher>

    /** Tạo voucher mới. */
    suspend fun createVoucher(param: CreateVoucherParam): Resource<Voucher>

    /** Cập nhật các trường mutable của voucher. */
    suspend fun updateVoucher(param: UpdateVoucherParam): Resource<Voucher>

    /** Lọc voucher theo ngưỡng giá trị hóa đơn. */
    suspend fun validateVouchers(totalBillAmount: Double): Resource<List<Voucher>>

    /** Xóa mềm voucher. */
    suspend fun deleteVoucher(voucherId: Long): Resource<String>
}
