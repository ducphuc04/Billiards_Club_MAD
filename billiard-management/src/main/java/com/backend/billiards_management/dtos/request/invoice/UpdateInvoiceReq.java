package com.backend.billiards_management.dtos.request.invoice;

import lombok.Data;
import org.springframework.cglib.core.Local;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * Dữ liệu backend nhận khi nhân viên chốt hóa đơn.
 *
 * <p>Các khoản tiền không nhận từ mobile; {@code InvoiceServiceImpl} tính lại
 * từ dữ liệu hóa đơn, bảng giá và voucher được gửi lên.</p>
 */
@Data
public class UpdateInvoiceReq {
    private int id;
    private String paymentMethod;
    private int voucherId;
    private int employeeId;
    private int billiardTableId;
}
