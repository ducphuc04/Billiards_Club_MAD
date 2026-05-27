package com.backend.billiards_management.repositories;

import com.backend.billiards_management.entities.employee.Employee;
import com.backend.billiards_management.entities.invoice.Invoice;
import com.backend.billiards_management.entities.invoice.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/** Truy vấn dữ liệu hóa đơn phục vụ thanh toán và báo cáo lịch sử. */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {
    /** Danh sách hóa đơn chưa xóa mềm. */
    List<Invoice> findByDeletedFalse();

    /** Danh sách hóa đơn chưa xóa theo trạng thái thanh toán. */
    List<Invoice> findByStatusAndDeletedFalse(PaymentStatus status);

    /** Danh sách hóa đơn chưa xóa do một nhân viên thực hiện. */
    List<Invoice> findByEmployeeAndDeletedFalse(Employee employee);

    /** Danh sách hóa đơn bắt đầu trong khoảng thời gian được yêu cầu. */
    List<Invoice> findByDeletedFalseAndStartTimeBetween(LocalDateTime startTime, LocalDateTime startTime2);
}
