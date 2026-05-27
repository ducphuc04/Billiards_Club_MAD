package com.backend.billiards_management.services.voucher;

import com.backend.billiards_management.dtos.request.voucher.CreateVoucherRequest;
import com.backend.billiards_management.dtos.request.voucher.UpdateVoucherRequest;
import com.backend.billiards_management.dtos.response.voucher.VoucherResponse;
import com.backend.billiards_management.entities.voucher.Voucher;

import java.math.BigDecimal;
import java.util.List;

/**
 * Nghiệp vụ vòng đời voucher và tính giá trị giảm cho hóa đơn.
 */
public interface VoucherService {
    /** Tạo voucher mới và sinh mã code nghiệp vụ. */
    VoucherResponse createVoucher(CreateVoucherRequest request);

    /** Lấy chi tiết voucher theo id. */
    VoucherResponse getVoucherById(Long id);

    /** Lấy voucher active còn trong thời hạn hiển thị. */
    List<VoucherResponse> getActiveVouchers();

    /** Cập nhật trạng thái, thời hạn hoặc số lượng voucher. */
    VoucherResponse updateVoucher(Long id, UpdateVoucherRequest request);

    /** Lọc voucher đạt điều kiện giá trị hóa đơn tối thiểu. */
    List<VoucherResponse> validateVouchers(BigDecimal totalBillAmount);

    /** Xóa mềm voucher. */
    void deleteVoucher(Long id);
}
