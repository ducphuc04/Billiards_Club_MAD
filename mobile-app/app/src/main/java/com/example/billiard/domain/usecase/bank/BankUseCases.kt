package com.example.billiard.domain.usecase.bank

import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.Bank
import com.example.billiard.domain.model.CreateBankParam
import com.example.billiard.domain.model.UpdateBankParam
import com.example.billiard.domain.model.VietQr
import com.example.billiard.domain.repository.BankRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/** Phát trạng thái tải và danh sách tài khoản ngân hàng chưa xóa. */
class GetBanksUseCase @Inject constructor(private val repository: BankRepository) {
    operator fun invoke(): Flow<Resource<List<Bank>>> = flow {
        emit(Resource.Loading)
        emit(repository.getBanks())
    }
}

/** Phát trạng thái tạo tài khoản nhận tiền mới. */
class CreateBankUseCase @Inject constructor(private val repository: BankRepository) {
    operator fun invoke(param: CreateBankParam): Flow<Resource<Bank>> = flow {
        emit(Resource.Loading)
        emit(repository.createBank(param))
    }
}

/** Phát trạng thái cập nhật/chọn tài khoản active. */
class UpdateBankUseCase @Inject constructor(private val repository: BankRepository) {
    operator fun invoke(param: UpdateBankParam): Flow<Resource<Bank>> = flow {
        emit(Resource.Loading)
        emit(repository.updateBank(param))
    }
}

/** Phát trạng thái xóa mềm tài khoản. */
class DeleteBankUseCase @Inject constructor(private val repository: BankRepository) {
    operator fun invoke(bankId: Int): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        emit(repository.deleteBank(bankId))
    }
}

/** Phát trạng thái tạo QR thanh toán theo hóa đơn. */
class GetVietQrUseCase @Inject constructor(private val repository: BankRepository) {
    /** @param invoiceId mã hóa đơn; backend sẽ tự sử dụng ngân hàng active. */
    operator fun invoke(invoiceId: Int): Flow<Resource<VietQr>> = flow {
        emit(Resource.Loading)
        emit(repository.getVietQr(invoiceId))
    }
}

/** Phát trạng thái tải tài khoản active dùng để nhận QR. */
class getActiveUseCase @Inject constructor(private val repository: BankRepository){
    operator fun invoke(): Flow<Resource<Bank>> = flow {
        emit(Resource.Loading)
        emit(repository.getActive())
    }
}
