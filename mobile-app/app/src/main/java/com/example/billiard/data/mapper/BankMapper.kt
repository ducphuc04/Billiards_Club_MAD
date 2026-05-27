package com.example.billiard.data.mapper

import com.example.billiard.data.remote.dto.request.CreateBankRequest
import com.example.billiard.data.remote.dto.request.UpdateBankRequest
import com.example.billiard.data.remote.dto.response.BankDto
import com.example.billiard.data.remote.dto.response.VietQrDto
import com.example.billiard.domain.model.Bank
import com.example.billiard.domain.model.CreateBankParam
import com.example.billiard.domain.model.UpdateBankParam
import com.example.billiard.domain.model.VietQr

/** Chuyển payload ngân hàng API sang model giao diện với giá trị mặc định an toàn. */
fun BankDto.toDomain(): Bank {
    return Bank(
        id = this.id ?: 0,
        bankBin = this.bankBin.orEmpty(),
        bankAccountNo = this.bankAccountNo.orEmpty(),
        bankAccountName = this.bankAccountName.orEmpty(),
        bankStatus = this.bankStatus ?: false,
        bankName = this.bankName.orEmpty(),
        bankShortName = this.bankShortName.orEmpty(),
        bankLogo = this.bankLogo.orEmpty()
    )
}

/** Chuyển response VietQR/Cloudinary sang model ảnh QR cho màn thanh toán. */
fun VietQrDto.toDomain(): VietQr {
    return VietQr(
        qrCode = this.qrCode.orEmpty(),
        qrImageUrl = this.qrImageUrl.orEmpty()
    )
}

/** Tạo request thêm tài khoản từ dữ liệu form quản trị. */
fun CreateBankParam.toDto(): CreateBankRequest {
    return CreateBankRequest(
        bankBin = this.bankBin,
        bankAccountNo = this.bankAccountNo,
        bankAccountName = this.bankAccountName,
        bankStatus = this.bankStatus,
        bankName = this.bankName,
        bankShortName = this.bankShortName,
        bankLogo = this.bankLogo
    )
}

/** Tạo request chọn/cập nhật tài khoản active. */
fun UpdateBankParam.toDto(): UpdateBankRequest {
    return UpdateBankRequest(
        id = this.id,
        bankBin = this.bankBin,
        bankAccountNo = this.bankAccountNo,
        bankAccountName = this.bankAccountName,
        bankStatus = this.bankStatus,
        employeeId = this.employeeId
    )
}
