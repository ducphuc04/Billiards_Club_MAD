package com.example.billiard.domain.usecase.voucher

import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.CreateVoucherParam
import com.example.billiard.domain.model.UpdateVoucherParam
import com.example.billiard.domain.model.Voucher
import com.example.billiard.domain.repository.VoucherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/** Lấy voucher active để hiển thị và lựa chọn. */
class GetActiveVouchersUseCase @Inject constructor(private val repository: VoucherRepository) {
    operator fun invoke(): Flow<Resource<List<Voucher>>> = flow {
        emit(Resource.Loading)
        emit(repository.getActiveVouchers())
    }
}

/** Lấy chi tiết voucher cho màn chỉnh sửa. */
class GetVoucherByIdUseCase @Inject constructor(private val repository: VoucherRepository) {
    operator fun invoke(voucherId: Long): Flow<Resource<Voucher>> = flow {
        emit(Resource.Loading)
        emit(repository.getVoucherById(voucherId))
    }
}

/** Tạo voucher cấu hình từ màn quản trị. */
class CreateVoucherUseCase @Inject constructor(private val repository: VoucherRepository) {
    operator fun invoke(param: CreateVoucherParam): Flow<Resource<Voucher>> = flow {
        emit(Resource.Loading)
        emit(repository.createVoucher(param))
    }
}

/** Cập nhật voucher hiện có. */
class UpdateVoucherUseCase @Inject constructor(private val repository: VoucherRepository) {
    operator fun invoke(param: UpdateVoucherParam): Flow<Resource<Voucher>> = flow {
        emit(Resource.Loading)
        emit(repository.updateVoucher(param))
    }
}

/** Lọc voucher đủ mức hóa đơn tối thiểu trước khi lựa chọn. */
class ValidateVouchersUseCase @Inject constructor(private val repository: VoucherRepository) {
    operator fun invoke(totalBillAmount: Double): Flow<Resource<List<Voucher>>> = flow {
        emit(Resource.Loading)
        emit(repository.validateVouchers(totalBillAmount))
    }
}

/** Xóa mềm voucher khỏi danh sách quản trị. */
class DeleteVoucherUseCase @Inject constructor(private val repository: VoucherRepository) {
    operator fun invoke(voucherId: Long): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        emit(repository.deleteVoucher(voucherId))
    }
}
