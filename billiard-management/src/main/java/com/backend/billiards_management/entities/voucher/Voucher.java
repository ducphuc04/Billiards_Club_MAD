package com.backend.billiards_management.entities.voucher;

import com.backend.billiards_management.entities.BaseEntity;
import com.backend.billiards_management.entities.voucher.enums.VoucherSource;
import com.backend.billiards_management.entities.voucher.enums.VoucherStatus;
import com.backend.billiards_management.entities.voucher.enums.VoucherType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Cấu hình mã giảm giá có thể gắn vào hóa đơn khi chốt thanh toán.
 */
@Entity
@Table(name = "vouchers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Voucher extends BaseEntity {

    /** Mã hiển thị cho người dùng, được backend sinh khi tạo voucher. */
    @Column(name = "voucher_code", unique = true)
    private String voucherCode;

    /** Cách tính giảm: tiền cố định hoặc phần trăm. */
    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private VoucherType type;

    @Column(name = "value")
    private BigDecimal value;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", length = 20)
    private VoucherSource source;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private VoucherStatus status;
    /** Khoảng thời gian voucher được cấu hình có hiệu lực. */
    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "quantity")
    private Integer quantity;

    /** Giá trị hóa đơn tối thiểu cần đạt trước khi chọn voucher. */
    @Column(name = "minimum_amount", precision = 10, scale = 2)
    private BigDecimal minimumAmount;

    /** Trần giảm giá, được luồng hóa đơn áp dụng cho voucher phần trăm. */
    @Column(name = "maximum_amount", precision = 10, scale = 2)
    private BigDecimal maximumValue;
}
