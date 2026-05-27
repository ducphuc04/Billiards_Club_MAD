package com.backend.billiards_management.controllers;

import com.backend.billiards_management.dtos.request.invoice.CreateInvoiceReq;
import com.backend.billiards_management.dtos.request.invoice.UpdateInvoiceReq;
import com.backend.billiards_management.dtos.response.ApiResponse;
import com.backend.billiards_management.dtos.response.invoice.InvoiceRes;
import com.backend.billiards_management.services.invoice.InvoiceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * API quản lý hóa đơn sử dụng bàn và thao tác chốt thanh toán.
 *
 * <p>Hóa đơn là điểm nối giữa bàn, sản phẩm/dịch vụ, voucher và phương thức
 * thanh toán. Service backend là nơi tính lại số tiền cuối cùng khi cập nhật hóa đơn.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/invoices")
public class InvoiceController {
    @Autowired
    private final InvoiceService invoiceService;

    /** Mở hóa đơn chưa thanh toán cho một bàn và nhân viên phụ trách. */
    @PostMapping
    public ResponseEntity<ApiResponse<InvoiceRes>> createInvoice(@RequestBody CreateInvoiceReq req) {
        InvoiceRes invoiceRes = invoiceService.createInvoice(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<InvoiceRes>builder()
                        .status(HttpStatus.CREATED.value())
                        .message("Invoice created successfully")
                        .body(invoiceRes)
                        .build()
        );
    }

    /**
     * Chốt hóa đơn với phương thức thanh toán và voucher tùy chọn.
     *
     * @param req chứa id hóa đơn cùng lựa chọn thanh toán từ mobile
     * @return hóa đơn đã được backend tính tiền và cập nhật trạng thái
     */
    @PutMapping
    public ResponseEntity<ApiResponse<InvoiceRes>> updateInvoice(@RequestBody UpdateInvoiceReq req) {
        InvoiceRes invoiceRes = invoiceService.updateInvoice(req);
        return ResponseEntity.ok(
                ApiResponse.<InvoiceRes>builder()
                        .status(HttpStatus.OK.value())
                        .message("Invoice updated successfully")
                        .body(invoiceRes)
                        .build()
        );
    }

    /** Lấy chi tiết hóa đơn và số tiền được tính theo thời điểm truy vấn hiện tại. */
    @GetMapping("/{invoiceId}")
    public ResponseEntity<ApiResponse<InvoiceRes>> getInvoiceById(@PathVariable int invoiceId) {
        InvoiceRes invoiceRes = invoiceService.getInvoiceById(invoiceId);
        return ResponseEntity.ok(
                ApiResponse.<InvoiceRes>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get invoice successfully")
                        .body(invoiceRes)
                        .build()
        );
    }

    /** Lấy danh sách hóa đơn chưa bị xóa mềm. */
    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceRes>>> getAllInvoices() {
        List<InvoiceRes> invoices = invoiceService.getAllInvoices();
        return ResponseEntity.ok(
                ApiResponse.<List<InvoiceRes>>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get all invoices successfully")
                        .body(invoices)
                        .build()
        );
    }

    /** Xóa mềm hóa đơn và giải phóng bàn đang liên kết. */
    @DeleteMapping("/{invoiceId}")
    public ResponseEntity<ApiResponse<String>> deleteInvoice(@PathVariable int invoiceId) {
        invoiceService.deleteInvoice(invoiceId);
        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .status(HttpStatus.OK.value())
                        .message("Invoice deleted successfully")
                        .build()
        );
    }

    /** Tra cứu hóa đơn theo trạng thái {@code PAID} hoặc {@code UNPAID}. */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<InvoiceRes>>> getInvoicesByStatus(@PathVariable String status) {
        List<InvoiceRes> invoices = invoiceService.getInvoicesByStatus(status);
        return ResponseEntity.ok(
                ApiResponse.<List<InvoiceRes>>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get invoices by status successfully")
                        .body(invoices)
                        .build()
        );
    }

    /** Tra cứu các hóa đơn do một nhân viên phụ trách. */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<InvoiceRes>>> getInvoicesByEmployeeId(@PathVariable int employeeId) {
        List<InvoiceRes> invoices = invoiceService.getInvoicesByEmployeeId(employeeId);
        return ResponseEntity.ok(
                ApiResponse.<List<InvoiceRes>>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get invoices by employee successfully")
                        .body(invoices)
                        .build()
        );
    }

    /** Xác nhận hóa đơn đã thanh toán theo endpoint xác nhận hiện có. */
    @PostMapping("/{invoiceId}")
    public ResponseEntity<ApiResponse<String>> confirmInvoice(@PathVariable int invoiceId) {
        invoiceService.confirmInvoice(invoiceId);
        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .status(HttpStatus.OK.value())
                        .message("confirm invoice successfully")
                        .body(null)
                        .build()
        );
    }

    /** Lấy hóa đơn phát sinh trong khoảng ngày tối đa 30 ngày. */
    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<InvoiceRes>>> getInvoicesByRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<InvoiceRes> invoices = invoiceService.getInvoicesByRange(startDate, endDate);
        return ResponseEntity.ok(
                ApiResponse.<List<InvoiceRes>>builder()
                        .status(HttpStatus.OK.value())
                        .message("")
                        .body(invoices)
                        .build()
        );
    }
}
