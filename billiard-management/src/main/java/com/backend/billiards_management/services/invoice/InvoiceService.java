package com.backend.billiards_management.services.invoice;

import com.backend.billiards_management.dtos.request.invoice.CreateInvoiceReq;
import com.backend.billiards_management.dtos.request.invoice.UpdateInvoiceReq;
import com.backend.billiards_management.dtos.response.invoice.InvoiceRes;

import java.time.LocalDate;
import java.util.List;

/**
 * Hợp đồng nghiệp vụ cho vòng đời hóa đơn và bước thanh toán cuối phiên chơi.
 */
public interface InvoiceService {
    /** Mở một hóa đơn chưa thanh toán và giữ bàn tương ứng. */
    InvoiceRes createInvoice(CreateInvoiceReq req);

    /** Chốt hóa đơn, tính tổng tiền cuối và giải phóng bàn. */
    InvoiceRes updateInvoice(UpdateInvoiceReq req);

    /** Tải chi tiết hóa đơn để hiển thị trước khi thanh toán. */
    InvoiceRes getInvoiceById(int id);

    /** Lấy danh sách hóa đơn chưa xóa mềm. */
    List<InvoiceRes> getAllInvoices();

    /** Xóa mềm hóa đơn và chi tiết liên quan. */
    void deleteInvoice(int id);

    /** Lọc hóa đơn theo trạng thái thanh toán. */
    List<InvoiceRes> getInvoicesByStatus(String status);

    /** Lọc hóa đơn theo nhân viên thao tác. */
    List<InvoiceRes> getInvoicesByEmployeeId(int employeeId);

    /** Xác nhận trạng thái đã thanh toán cho hóa đơn. */
    void confirmInvoice(int id);

    /** Lấy hóa đơn trong một khoảng ngày hợp lệ. */
    List<InvoiceRes> getInvoicesByRange(LocalDate startDate, LocalDate endDate);
}
