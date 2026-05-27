package com.backend.billiards_management.dtos.response.voucher;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Payload voucher trả về client.
 *
 * <p>Response hiện không khai báo id của voucher; client cần id để cập nhật,
 * xóa hoặc gắn voucher vào hóa đơn nên contract này cần được hoàn thiện.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VoucherResponse {
    String code;
    String voucherType;
    BigDecimal value;
    String source;
    String status;
    LocalDateTime startTime;
    LocalDateTime endTime;
    Integer quantity;
    BigDecimal minimumAmount;
}
