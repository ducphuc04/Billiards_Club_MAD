package com.backend.billiards_management.repositories;

import com.backend.billiards_management.entities.bank.Bank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Truy vấn lưu trữ cho tài khoản nhận thanh toán.
 */
public interface BankRepository extends JpaRepository<Bank, Integer> {
    /** Tìm tài khoản theo trạng thái, được luồng VietQR hiện tại sử dụng. */
    Bank findByBankStatus(boolean bankStatus);

    /** Tìm tài khoản active chưa xóa để hiển thị/kiểm tra cấu hình thanh toán. */
    Bank findByBankStatusAndDeletedFalse(boolean bankStatus);

    /** Danh sách tài khoản chưa xóa mềm. */
    List<Bank> findByDeletedFalse();
}
