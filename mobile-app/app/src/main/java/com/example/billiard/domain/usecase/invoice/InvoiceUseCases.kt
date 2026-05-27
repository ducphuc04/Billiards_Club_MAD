package com.example.billiard.domain.usecase.invoice

import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.CreateInvoiceParam
import com.example.billiard.domain.model.Invoice
import com.example.billiard.domain.model.UpdateInvoiceParam
import com.example.billiard.domain.repository.InvoiceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/** Lấy danh sách hóa đơn cho màn quản lý/lịch sử. */
class GetInvoicesUseCase @Inject constructor(private val repository: InvoiceRepository) {
    operator fun invoke(): Flow<Resource<List<Invoice>>> = flow {
        emit(Resource.Loading)
        emit(repository.getInvoices())
    }
}

/** Lấy chi tiết hóa đơn và tổng tiền xem trước ở bước thanh toán. */
class GetInvoiceByIdUseCase @Inject constructor(private val repository: InvoiceRepository) {
    operator fun invoke(invoiceId: Int): Flow<Resource<Invoice>> = flow {
        emit(Resource.Loading)
        emit(repository.getInvoiceById(invoiceId))
    }
}

/** Mở hóa đơn mới cho một phiên sử dụng bàn. */
class CreateInvoiceUseCase @Inject constructor(private val repository: InvoiceRepository) {
    operator fun invoke(param: CreateInvoiceParam): Flow<Resource<Invoice>> = flow {
        emit(Resource.Loading)
        emit(repository.createInvoice(param))
    }
}

/** Chốt hóa đơn và nhận dữ liệu tổng tiền do backend tính lại. */
class UpdateInvoiceUseCase @Inject constructor(private val repository: InvoiceRepository) {
    operator fun invoke(param: UpdateInvoiceParam): Flow<Resource<Invoice>> = flow {
        emit(Resource.Loading)
        emit(repository.updateInvoice(param))
    }
}

/** Xóa mềm hóa đơn. */
class DeleteInvoiceUseCase @Inject constructor(private val repository: InvoiceRepository) {
    operator fun invoke(invoiceId: Int): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        emit(repository.deleteInvoice(invoiceId))
    }
}
