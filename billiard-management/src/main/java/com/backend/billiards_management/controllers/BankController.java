package com.backend.billiards_management.controllers;

import com.backend.billiards_management.dtos.request.bank.CreateBankReq;
import com.backend.billiards_management.dtos.request.bank.UpdateBankReq;
import com.backend.billiards_management.dtos.response.ApiResponse;
import com.backend.billiards_management.dtos.response.bank.BankRes;
import com.backend.billiards_management.dtos.response.bank.DataObjectResponse;
import com.backend.billiards_management.dtos.response.bank.ShortVietQRRes;
import com.backend.billiards_management.services.bank.BankService;
import com.backend.billiards_management.services.bank.VietQRService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Cung cấp API quản lý tài khoản nhận chuyển khoản và tạo mã VietQR cho hóa đơn.
 *
 * <p>Tài khoản có {@code bankStatus = true} là tài khoản được luồng thanh toán
 * sử dụng để nhận tiền. Tham số của API VietQR là mã hóa đơn, không phải mã ngân hàng.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/banks")
public class BankController {

    private final BankService bankService;

    private final VietQRService vietQRService;

    /**
     * Tạo tài khoản ngân hàng mới ở trạng thái chưa được chọn làm tài khoản nhận tiền.
     *
     * @param req thông tin ngân hàng và số tài khoản do quản lý nhập
     * @return tài khoản vừa lưu
     */
    @PostMapping
    public ResponseEntity<ApiResponse<BankRes>> createBank(@RequestBody CreateBankReq req) {
        BankRes bankRes = bankService.createBank(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.<BankRes>builder()
                        .status(HttpStatus.CREATED.value())
                        .message("Bank created successfully")
                        .body(bankRes)
                        .build()
        );
    }

    /**
     * Cập nhật tài khoản; khi yêu cầu kích hoạt, service sẽ bỏ kích hoạt tài khoản cũ.
     *
     * @param req dữ liệu cập nhật kèm mã tài khoản
     * @return tài khoản sau cập nhật
     */
    @PutMapping
    public ResponseEntity<ApiResponse<BankRes>> updateBank(@RequestBody UpdateBankReq req) {
        BankRes bankRes = bankService.updateBank(req);
        return ResponseEntity.ok(
                ApiResponse.<BankRes>builder()
                        .status(HttpStatus.OK.value())
                        .message("Bank updated successfully")
                        .body(bankRes)
                        .build()
        );
    }

    /**
     * Lấy chi tiết một tài khoản ngân hàng chưa bị xóa mềm.
     *
     * @param bankId mã tài khoản cần tra cứu
     * @return chi tiết tài khoản
     */
    @GetMapping("/{bankId}")
    public ResponseEntity<ApiResponse<BankRes>> getBankById(@PathVariable Integer bankId) {
        BankRes bankRes = bankService.getBankById(bankId);
        return ResponseEntity.ok(
                ApiResponse.<BankRes>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get bank successfully")
                        .body(bankRes)
                        .build()
        );
    }

    /**
     * Lấy danh sách tài khoản ngân hàng còn hiệu lực trong hệ thống.
     *
     * @return danh sách không bao gồm tài khoản đã xóa mềm
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<BankRes>>> getAllBanks() {
        List<BankRes> banks = bankService.getAllBanks();
        return ResponseEntity.ok(
                ApiResponse.<List<BankRes>>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get all banks successfully")
                        .body(banks)
                        .build()
        );
    }

    /**
     * Xóa mềm tài khoản và bảo đảm tài khoản đó không còn được dùng để tạo QR.
     *
     * @param bankId mã tài khoản cần xóa
     * @return phản hồi xác nhận thao tác
     */
    @DeleteMapping("/{bankId}")
    public ResponseEntity<ApiResponse<String>> deleteBank(@PathVariable int bankId) {
        bankService.deleteBank(bankId);
        return ResponseEntity.ok(
                ApiResponse.<String>builder()
                        .status(HttpStatus.OK.value())
                        .message("Bank deleted successfully")
                        .build()
        );
    }

    /**
     * Trả về tài khoản hiện được cấu hình để nhận thanh toán.
     *
     * @return tài khoản có trạng thái active
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<BankRes>> getActiveBank() {
        BankRes bankRes = bankService.getActiveBank();
        return ResponseEntity.ok(
                ApiResponse.<BankRes>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get active bank successfully")
                        .body(bankRes)
                        .build()
        );
    }

    /**
     * Sinh QR thanh toán cho tổng tiền đang lưu của một hóa đơn.
     *
     * @param id mã hóa đơn ({@code invoiceId}); tên route hiện giữ theo contract sẵn có
     * @return chuỗi QR và URL ảnh QR đã tải lên kho ảnh
     */
    @GetMapping("/vietqr/{id}")
    public ResponseEntity<ApiResponse<ShortVietQRRes>> getVietQRDataObject(@PathVariable Integer id) {
        ShortVietQRRes dataObject = vietQRService.getShortVietQR(id);
        return ResponseEntity.ok(
                ApiResponse.<ShortVietQRRes>builder()
                        .status(HttpStatus.OK.value())
                        .message("Get VietQR data object successfully")
                        .body(dataObject)
                        .build()
        );
    }
}
