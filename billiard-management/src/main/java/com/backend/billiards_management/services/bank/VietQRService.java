package com.backend.billiards_management.services.bank;

import com.backend.billiards_management.configuration.CloudinaryConfig;
import com.backend.billiards_management.configuration.RestTemplateConfig;
import com.backend.billiards_management.dtos.request.bank.VietQRRequest;
import com.backend.billiards_management.dtos.response.bank.DataObjectResponse;
import com.backend.billiards_management.dtos.response.bank.ShortVietQRRes;
import com.backend.billiards_management.dtos.response.bank.VietQRResponse;
import com.backend.billiards_management.entities.bank.Bank;
import com.backend.billiards_management.entities.invoice.Invoice;
import com.backend.billiards_management.entities.invoice.enums.PaymentStatus;
import com.backend.billiards_management.exceptions.AppException;
import com.backend.billiards_management.exceptions.ErrorCode;
import com.backend.billiards_management.repositories.BankRepository;
import com.backend.billiards_management.repositories.InvoiceRepository;
import com.backend.billiards_management.services.invoice.InvoiceService;
import com.backend.billiards_management.services.invoice.InvoiceServiceImpl;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import org.springframework.http.*;

import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Tích hợp dịch vụ ngoài để sinh ảnh VietQR từ số tiền hóa đơn và tài khoản active.
 *
 * <p>Luồng này gọi VietQR Generate API, sau đó tải data URL của mã QR lên Cloudinary
 * để ứng dụng mobile nhận một URL ảnh có thể hiển thị trực tiếp.</p>
 */
@Service
@RequiredArgsConstructor
public class VietQRService {

    private final RestTemplateConfig restTemplateConfig;
    private final InvoiceRepository invoiceRepository;
    private final BankRepository bankRepository;
    private final CloudinaryConfig cloudinaryConfig;
    private static final String VIETQR_URL = "https://api.vietqr.io/v2/generate";
    private final InvoiceService invoiceService;

    /**
     * Gọi API VietQR ngoài hệ thống để tạo nội dung QR cho hóa đơn.
     *
     * @param invoiceId mã hóa đơn cần thanh toán; không phải mã tài khoản ngân hàng
     * @return dữ liệu QR trả về từ VietQR khi lời gọi thành công
     */
    public DataObjectResponse generateVietQR(int invoiceId) {
        Optional<Invoice> invoiceOpt = invoiceRepository.findById(invoiceId);
        if (invoiceOpt.isEmpty()) {
            throw new AppException(ErrorCode.NOT_FOUND, "Invoice not found");
        }

        Invoice invoice = invoiceOpt.get();
//        if (invoice.getStatus() == PaymentStatus.UNPAID) {
//            throw new AppException(ErrorCode.BAD_REQUEST, "Please update the invoice before generating VietQR code");
//        }

        Bank bank = bankRepository.findByBankStatus(true);
        if (bank == null) {
            throw new AppException(ErrorCode.NOT_FOUND, "Please create bank account first");
        }
        VietQRRequest req = new VietQRRequest();
        req.setAccountNo(bank.getBankAccountNo());
        req.setAccountName(bank.getBankAccountName());
        req.setAcqId(Integer.parseInt(bank.getBankBin()));
        req.setAmount(invoice.getTotalAmount().setScale(0, RoundingMode.HALF_UP));
        req.setAddInfo("Payment for invoice #" + invoiceId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<VietQRRequest> entity = new HttpEntity<>(req, headers);

        ResponseEntity<VietQRResponse> resEntity = restTemplateConfig.restTemplate().postForEntity(
                VIETQR_URL, entity, VietQRResponse.class);

        VietQRResponse response = resEntity.getBody();

        if (response != null && "00".equals(response.getCode()) && response.getData() != null) {
            return response.getData();
        } throw new AppException(ErrorCode.INTERNAL_ERROR, "Failed to generate VietQR code");
    }

    /**
     * Tạo QR theo hóa đơn rồi gọi Cloudinary để lưu ảnh QR và rút gọn payload cho mobile.
     *
     * @param invoiceId mã hóa đơn được dùng khi tạo số tiền và nội dung chuyển khoản
     * @return mã QR và URL HTTPS của ảnh đã upload
     */
    public ShortVietQRRes getShortVietQR(int invoiceId) {
        DataObjectResponse response = generateVietQR(invoiceId);

        try {
            // API ngoài Cloudinary lưu data URL của VietQR thành ảnh công khai để Glide tải được.
            Map uploadResult = cloudinaryConfig.cloudinary().uploader()
                    .upload(response.getQrDataURL(), ObjectUtils.emptyMap());

            String shortImageUrl = uploadResult.get("secure_url").toString();

            return new ShortVietQRRes(response.getQrCode(), shortImageUrl);
        } catch (Exception e) {
            throw new AppException(ErrorCode.INTERNAL_ERROR, "Upload failed: " + e.getMessage());
        }
    }

}
