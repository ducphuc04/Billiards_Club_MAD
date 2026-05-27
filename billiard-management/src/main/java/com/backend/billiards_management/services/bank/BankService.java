package com.backend.billiards_management.services.bank;

import com.backend.billiards_management.dtos.request.bank.CreateBankReq;
import com.backend.billiards_management.dtos.request.bank.UpdateBankReq;
import com.backend.billiards_management.dtos.response.bank.BankRes;

import java.util.List;

/**
 * Nghiệp vụ cấu hình tài khoản ngân hàng dùng để nhận tiền tại quầy.
 */
public interface BankService {
    /** Tạo tài khoản mới, mặc định chưa active. */
    BankRes createBank(CreateBankReq req);

    /** Cập nhật thông tin hoặc chọn tài khoản active duy nhất. */
    BankRes updateBank(UpdateBankReq req);

    /** Lấy tài khoản theo mã nếu chưa bị xóa mềm. */
    BankRes getBankById(int id);

    /** Lấy tất cả tài khoản chưa bị xóa mềm. */
    List<BankRes> getAllBanks();

    /** Xóa mềm và vô hiệu hóa tài khoản. */
    void deleteBank(int id);

    /** Lấy tài khoản active phục vụ thanh toán QR. */
    BankRes getActiveBank();
}
