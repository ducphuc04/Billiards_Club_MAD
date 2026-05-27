package com.backend.billiards_management.repositories;

import com.backend.billiards_management.entities.voucher.Voucher;
import com.backend.billiards_management.entities.voucher.enums.VoucherStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Truy vấn voucher dùng bởi màn quản trị và quá trình thanh toán. */
public interface VoucherRepository extends JpaRepository<Voucher, Long> {
    /** Lấy voucher theo trạng thái nghiệp vụ, thường là {@code ACTIVE}. */
    List<Voucher> findAllByStatus(VoucherStatus status);
}
