package com.example.billiard.domain.repository

import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.Bank
import com.example.billiard.domain.model.CreateBankParam
import com.example.billiard.domain.model.UpdateBankParam
import com.example.billiard.domain.model.VietQr

/** Ranh giới domain cho cấu hình ngân hàng nhận tiền và QR thanh toán. */
interface BankRepository {
    /** Lấy các tài khoản chưa xóa mềm. */
    suspend fun getBanks(): Resource<List<Bank>>

    /** Tạo tài khoản chưa được kích hoạt mặc định. */
    suspend fun createBank(param: CreateBankParam): Resource<Bank>

    /** Cập nhật hoặc kích hoạt một tài khoản. */
    suspend fun updateBank(param: UpdateBankParam): Resource<Bank>

    /** Xóa mềm tài khoản theo id. */
    suspend fun deleteBank(bankId: Int): Resource<String>

    /** Tạo QR theo id hóa đơn bằng tài khoản active ở backend. */
    suspend fun getVietQr(invoiceId: Int): Resource<VietQr>

    /** Lấy tài khoản hiện đang active. */
    suspend fun getActive(): Resource<Bank>
}

