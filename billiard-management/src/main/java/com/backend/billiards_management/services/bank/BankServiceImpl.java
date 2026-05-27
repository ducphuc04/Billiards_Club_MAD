package com.backend.billiards_management.services.bank;

import com.backend.billiards_management.dtos.request.bank.CreateBankReq;
import com.backend.billiards_management.dtos.request.bank.UpdateBankReq;
import com.backend.billiards_management.dtos.response.bank.BankRes;
import com.backend.billiards_management.entities.bank.Bank;
import com.backend.billiards_management.entities.employee.Employee;
import com.backend.billiards_management.exceptions.AppException;
import com.backend.billiards_management.exceptions.ErrorCode;
import com.backend.billiards_management.repositories.BankRepository;
import com.backend.billiards_management.repositories.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Triển khai CRUD ngân hàng và quy tắc chỉ một tài khoản được chọn để nhận tiền.
 */
@Service
@RequiredArgsConstructor
public class BankServiceImpl implements BankService {

    private final BankRepository bankRepository;

    /**
     * Lưu một tài khoản mới. Trạng thái active luôn được khởi tạo là {@code false}
     * để thao tác tạo mới không tự đổi tài khoản nhận tiền hiện tại.
     */
    @Override
    @Transactional
    public BankRes createBank(CreateBankReq req) {
        Bank bank = Bank.builder()
                .bankBin(req.getBankBin())
                .bankAccountNo(req.getBankAccountNo())
                .bankAccountName(req.getBankAccountName())
                .bankStatus(false)
                .bankName(req.getBankName())
                .bankShortName(req.getBankShortName())
                .bankLogo(req.getBankLogo())
                .build();

        Bank savedBank = bankRepository.save(bank);
        return mapToRes(savedBank);
    }

    /**
     * Cập nhật tài khoản; nếu chuyển sang active thì vô hiệu hóa các tài khoản active trước đó.
     */
    @Override
    @Transactional
    public BankRes updateBank(UpdateBankReq req) {
        Bank bank = bankRepository.findById(req.getId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find bank with id: " + req.getId()));

        if (bank.isDeleted()) {
            throw new AppException(ErrorCode.NOT_FOUND, "Bank with id " + req.getId() + " has been deleted");
        }

        if (req.getBankBin() != null) {
            bank.setBankBin(req.getBankBin());
        }
        if (req.getBankAccountNo() != null) {
            bank.setBankAccountNo(req.getBankAccountNo());
        }
        if (req.getBankAccountName() != null) {
            bank.setBankAccountName(req.getBankAccountName());
        }

        if (req.isBankStatus() && !bank.isBankStatus()) {
            deactivateAllBanks();
        }
        bank.setBankStatus(req.isBankStatus());

        Bank updatedBank = bankRepository.save(bank);
        return mapToRes(updatedBank);
    }

    /** Lấy chi tiết tài khoản hợp lệ và loại bỏ trường hợp đã xóa mềm. */
    @Override
    public BankRes getBankById(int id) {
        Bank bank = bankRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find bank with id: " + id));

        if (bank.isDeleted()) {
            throw new AppException(ErrorCode.NOT_FOUND, "Bank with id " + id + " has been deleted");
        }

        return mapToRes(bank);
    }

    /** Lấy danh sách tài khoản còn hiển thị trên màn quản trị. */
    @Override
    public List<BankRes> getAllBanks() {
        List<Bank> banks = bankRepository.findByDeletedFalse();
        List<BankRes> bankResList = new ArrayList<>();
        for (Bank bank : banks) {
            bankResList.add(mapToRes(bank));
        }
        return bankResList;
    }

    /** Xóa mềm tài khoản và tắt trạng thái active để QR không dùng tài khoản đã xóa. */
    @Override
    @Transactional
    public void deleteBank(int id) {
        Bank bank = bankRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find bank with id: " + id));

        if (bank.isDeleted()) {
            throw new AppException(ErrorCode.NOT_FOUND, "Bank with id " + id + " has already been deleted");
        }

        bank.setDeleted(true);
        bank.setBankStatus(false);
        bankRepository.save(bank);
    }

    /** Tìm tài khoản active chưa bị xóa để cung cấp cho bước thanh toán. */
    @Override
    public BankRes getActiveBank() {
        Bank bank = bankRepository.findByBankStatusAndDeletedFalse(true);
        if (bank == null) {
            throw new AppException(ErrorCode.NOT_FOUND, "No active bank account found");
        }
        return mapToRes(bank);
    }

    /**
     * Tắt trạng thái active trên mọi tài khoản còn tồn tại trước khi kích hoạt tài khoản mới.
     * Phương thức chạy trong transaction của {@link #updateBank(UpdateBankReq)}.
     */
    private void deactivateAllBanks() {
        List<Bank> activeBanks = bankRepository.findByDeletedFalse();
        for (Bank b : activeBanks) {
            if (b.isBankStatus()) {
                b.setBankStatus(false);
                bankRepository.save(b);
            }
        }
    }

    /** Chuyển entity lưu trữ thành DTO trả về cho API. */
    private BankRes mapToRes(Bank bank) {
        return BankRes.builder()
                .id(bank.getId())
                .bankBin(bank.getBankBin())
                .bankAccountNo(bank.getBankAccountNo())
                .bankAccountName(bank.getBankAccountName())
                .bankStatus(bank.isBankStatus())
                .bankName(bank.getBankName())
                .bankShortName(bank.getBankShortName())
                .bankLogo(bank.getBankLogo())
                .createdAt(bank.getCreatedAt())
                .updatedAt(bank.getUpdatedAt())
                .build();
    }
}
