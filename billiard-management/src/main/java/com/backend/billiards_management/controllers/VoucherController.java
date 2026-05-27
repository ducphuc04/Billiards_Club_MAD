package com.backend.billiards_management.controllers;

import com.backend.billiards_management.dtos.request.voucher.CreateVoucherRequest;
import com.backend.billiards_management.dtos.request.voucher.UpdateVoucherRequest;
import com.backend.billiards_management.dtos.response.ApiResponse;
import com.backend.billiards_management.dtos.response.voucher.VoucherResponse;
import com.backend.billiards_management.services.voucher.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * API quản trị voucher và lấy voucher đủ điều kiện để áp vào hóa đơn.
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/vouchers")
public class VoucherController {
    private final VoucherService voucherService;

    /**
     * Lấy các voucher active còn thời hạn theo kiểm tra của service.
     *
     * @return danh sách voucher dùng để hiển thị cho quản lý hoặc bước thanh toán
     */
    @GetMapping("")
    public ResponseEntity<ApiResponse<List<VoucherResponse>>> getActiveVouchers() {
        return ResponseEntity.ok(
                ApiResponse.<List<VoucherResponse>>builder()
                        .status(200)
                        .body(voucherService.getActiveVouchers())
                        .message("Get all vouchers success")
                        .build());
    }

    /** Lấy chi tiết voucher theo mã định danh. */
    @GetMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<VoucherResponse>> getVoucherById(@PathVariable Long voucherId) {
        return ResponseEntity.ok(
                ApiResponse.<VoucherResponse>builder()
                        .status(200)
                        .body(voucherService.getVoucherById(voucherId))
                        .message("Get voucher success")
                        .build());
    }

    /**
     * Tạo voucher và để backend tự phát sinh mã voucher từ nguồn, loại và giá trị giảm.
     */
    @PostMapping("")
    public ResponseEntity<ApiResponse<VoucherResponse>> createVoucher(@RequestBody CreateVoucherRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<VoucherResponse>builder()
                        .status(200)
                        .body(voucherService.createVoucher(request))
                        .message("Create voucher success")
                        .build()
        );
    }

    /** Cập nhật các thuộc tính được phép thay đổi của voucher hiện có. */
    @PatchMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<VoucherResponse>> updateVoucher(@PathVariable Long voucherId,
                                                                      @RequestBody UpdateVoucherRequest request) {
        return ResponseEntity.ok(
                ApiResponse.<VoucherResponse>builder()
                        .status(200)
                        .body(voucherService.updateVoucher(voucherId, request))
                        .message("Update voucher success")
                        .build()
        );
    }

    /**
     * Lọc voucher theo số tiền hóa đơn tối thiểu.
     *
     * @param totalBillAmount tổng tiền dùng để so sánh với {@code minimumAmount}
     * @return voucher có thể hiển thị để người dùng lựa chọn
     */
    @GetMapping("/validate_vouchers")
    public ResponseEntity<ApiResponse<List<VoucherResponse>>> getActiveVouchers(@RequestParam BigDecimal totalBillAmount) {
        return ResponseEntity.ok(
                ApiResponse.<List<VoucherResponse>>builder()
                        .status(200)
                        .body(voucherService.validateVouchers(totalBillAmount))
                        .message("Get vouchers by amount success")
                        .build()
        );
    }

    /** Xóa mềm voucher khỏi danh sách sử dụng. */
    @DeleteMapping("/{voucherId}")
    public ResponseEntity<ApiResponse<String>> deleteVoucher(@PathVariable Long voucherId) {
        voucherService.deleteVoucher(voucherId);
        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .status(200)
                        .body("Delete voucher success")
                        .message("Delete voucher success")
                        .build()
        );
    }
}
