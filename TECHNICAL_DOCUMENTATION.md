# Tài liệu phân tích ba module phụ trách - Billiards Club Mobile

## 1. Mục đích và phạm vi báo cáo

Tài liệu này tập trung vào ba module thuộc phạm vi phụ trách:

1. **Quản lý tài khoản ngân hàng**: quản lý tài khoản nhận tiền và sinh mã VietQR.
2. **Quản lý voucher**: quản lý mã giảm giá và cung cấp dữ liệu giảm giá cho bước thanh toán.
3. **Thanh toán hóa đơn**: chốt phiên sử dụng bàn, tính tiền, áp voucher và thanh toán qua QR.

Nội dung được đối chiếu trực tiếp với mã nguồn backend Spring Boot, ứng dụng Android Kotlin và schema PostgreSQL trong workspace tại ngày **25/05/2026**. Các chức năng bàn, bảng giá, sản phẩm và chi tiết gọi món chỉ được trình bày ở vai trò dữ liệu đầu vào cho thanh toán, không được coi là phạm vi triển khai chính của ba module này.

Tài liệu phân biệt hai loại thông tin:

- **Chức năng đã thể hiện trong mã nguồn**: mô tả theo controller, service, entity và luồng mobile hiện có.
- **Điểm cần hoàn thiện**: sai lệch contract hoặc rủi ro nghiệp vụ được phát hiện khi đối chiếu, phù hợp để đưa vào phần đánh giá và hướng phát triển của báo cáo.

## 2. Vị trí của ba module trong hệ thống

### 2.1 Kiến trúc liên quan

```text
Android Mobile App
  Presentation: Bank / Voucher / Payment screens
    -> ViewModel -> UseCase -> RepositoryImpl -> Retrofit ApiService
      -> Spring Boot Backend :9090
          -> BankController -> BankService / VietQRService
          -> VoucherController -> VoucherService
          -> InvoiceController -> InvoiceService
              -> PostgreSQL: bank, vouchers, invoices, order_details
              -> VietQR Generate API
              -> Cloudinary (lưu ảnh QR trả về)
```

| Module | Người dùng chính | Mục tiêu nghiệp vụ | Thành phần backend chính | Thành phần mobile chính |
| --- | --- | --- | --- | --- |
| Quản lý ngân hàng | Quản lý | Thiết lập tài khoản nhận chuyển khoản mặc định và cung cấp QR khi thu tiền. | `BankController`, `BankServiceImpl`, `VietQRService` | `BankFragment`, `AddBankBottomSheet`, `BankViewModel` |
| Quản lý voucher | Quản lý, nhân viên thanh toán | Tạo chương trình giảm giá và chọn mã giảm khi lập hóa đơn. | `VoucherController`, `VoucherServiceImpl` | `VoucherFragment`, `CreateVoucherFragment`, `VoucherBottomSheet` |
| Thanh toán hóa đơn | Nhân viên | Chốt hóa đơn theo thời gian chơi, dịch vụ, thuế, voucher và phương thức trả tiền. | `InvoiceController`, `InvoiceServiceImpl` | `PaymentFragment`, `InvoicePaymentFragment`, `PaymentViewModel`, `InVoicePaymentViewModel` |

### 2.2 Quan hệ nghiệp vụ giữa ba module

```text
Voucher (0..1)
     |
     v
Invoice ---- lấy số tiền phải trả ----> VietQRService ---- dùng ----> Bank active (1)
   |
   +---- tổng hợp OrderDetail và PriceList để tính tiền
```

- Một hóa đơn có thể không dùng voucher hoặc liên kết một voucher qua `voucher_id`.
- Việc tạo QR không lựa chọn tài khoản từ hóa đơn; backend tự lấy tài khoản ngân hàng đang có `bank_status = true`.
- Tham số `{id}` của endpoint VietQR thực tế là **ID hóa đơn**, dùng để lấy `total_amount`, không phải ID ngân hàng.

## 3. Mô hình dữ liệu liên quan

Tất cả entity kế thừa `BaseEntity`, gồm `id`, `created_at`, `updated_at` và cờ xóa mềm `deleted`.

| Bảng | Trường chính | Ý nghĩa trong phạm vi báo cáo |
| --- | --- | --- |
| `bank` | `bank_bin`, `bank_account_no`, `bank_account_name`, `bank_status`, `bank_name`, `bank_short_name`, `bank_logo` | Tài khoản nhận thanh toán qua QR; `bank_status` biểu diễn tài khoản được sử dụng mặc định. |
| `vouchers` | `voucher_code`, `type`, `value`, `source`, `status`, `start_date`, `end_date`, `quantity`, `minimum_amount`, `maximum_amount` | Chính sách giảm giá được chọn khi chốt hóa đơn. |
| `invoices` | `start_time`, `end_time`, `status`, `payment_method`, `service_amount`, `product_amount`, `tax_amount`, `total_amount`, `voucher_id`, `employee_id`, `billiard_table_id` | Dữ liệu trung tâm của quy trình thanh toán. |
| `order_details` | `price`, `quantity`, `start_time`, `end_time`, `invoice_id`, `product_id` | Các sản phẩm hoặc dịch vụ thuê được cộng vào hóa đơn. |
| `price_lists` | `start_time`, `end_time`, `unit_price`, `table_type` | Đơn giá chơi bàn theo loại bàn và khung giờ, được `InvoiceServiceImpl` sử dụng. |

### 3.1 Enum nghiệp vụ

| Nhóm | Giá trị trong backend | Ý nghĩa |
| --- | --- | --- |
| Trạng thái hóa đơn `PaymentStatus` | `UNPAID`, `PAID` | Hóa đơn đang mở hoặc đã thanh toán. |
| Phương thức thanh toán `PaymentMethod` | `CASH`, `CREDIT_CARD` | Giá trị backend hiện chấp nhận khi chốt hóa đơn. |
| Loại voucher `VoucherType` | `CASH`, `PERCENTAGE` | Giảm số tiền cố định hoặc giảm theo phần trăm. |
| Trạng thái voucher `VoucherStatus` | `ACTIVE`, `INACTIVE`, `EXPIRED` | Trạng thái sử dụng của mã giảm giá. |
| Nguồn voucher `VoucherSource` | `MANUAL`, `AI` | Voucher tạo thủ công hoặc định hướng tạo từ chức năng AI. |

### 3.2 Quan hệ dữ liệu

| Quan hệ | Kiểu quan hệ | Vai trò |
| --- | --- | --- |
| `invoices.voucher_id -> vouchers.id` | Nhiều hóa đơn - một voucher | Ghi nhận voucher được áp dụng khi thanh toán. |
| `order_details.invoice_id -> invoices.id` | Một hóa đơn - nhiều chi tiết | Tổng hợp sản phẩm/dịch vụ để tính tiền. |
| `invoices.billiard_table_id -> billiard_tables.id` | Nhiều hóa đơn - một bàn | Xác định bàn và loại bàn để tính tiền giờ. |
| `invoices.employee_id -> employees.id` | Nhiều hóa đơn - một nhân viên | Ghi nhận nhân viên thực hiện phiên/hóa đơn. |

## 4. Module quản lý tài khoản ngân hàng

### 4.1 Mục tiêu nghiệp vụ

Module ngân hàng cho phép quản lý lưu nhiều tài khoản nhận tiền, nhưng chỉ chọn một tài khoản đang hoạt động để phục vụ thanh toán QR. Điều này giúp thay đổi tài khoản nhận tiền mà không phải sửa luồng thanh toán.

### 4.2 Chức năng đã triển khai

| Chức năng | Xử lý backend | Biểu hiện trên mobile |
| --- | --- | --- |
| Thêm tài khoản | Tạo bản ghi `Bank`; service luôn đặt `bankStatus = false` lúc tạo. | `AddBankBottomSheet` nhập ngân hàng, số tài khoản, chủ tài khoản. |
| Danh sách tài khoản | Chỉ lấy các bản ghi `deleted = false`. | `BankFragment` hiển thị danh sách bằng `BankAdapter`. |
| Chọn tài khoản mặc định | `PUT` với `bankStatus = true`; service tắt trạng thái active của các tài khoản còn lại. | Nút chọn mặc định tạo `UpdateBankParam(bankStatus = true)`. |
| Xóa tài khoản | Xóa mềm: đặt `deleted = true` và `bankStatus = false`. | Hiển thị dialog xác nhận trước khi xóa. |
| Lấy tài khoản active | Trả về tài khoản chưa xóa có `bankStatus = true`. | Trang thanh toán gọi để kiểm tra tài khoản nhận tiền hiện có. |
| Sinh VietQR | Lấy hóa đơn theo ID, lấy tài khoản active, gọi VietQR và upload ảnh QR lên Cloudinary. | `InvoicePaymentFragment` tải ảnh QR để khách quét. |

### 4.3 API backend theo triển khai hiện tại

| Method | Endpoint | Dữ liệu chính | Kết quả |
| --- | --- | --- | --- |
| `POST` | `/api/v1/banks` | `bankBin`, `bankAccountNo`, `bankAccountName`, `bankName`, `bankShortName`, `bankLogo` | Tạo tài khoản chưa active. |
| `PUT` | `/api/v1/banks` | `id`, thông tin tài khoản, `bankStatus` | Sửa thông tin và/hoặc đặt tài khoản active. |
| `GET` | `/api/v1/banks` | Không có | Danh sách tài khoản chưa xóa. |
| `GET` | `/api/v1/banks/active` | Không có | Tài khoản đang nhận thanh toán. |
| `DELETE` | `/api/v1/banks/{bankId}` | ID tài khoản | Xóa mềm tài khoản. |
| `GET` | `/api/v1/banks/vietqr/{invoiceId}` | ID hóa đơn | `qrCode`, `qrImageUrl` phục vụ thanh toán. |

`BankController` còn khai báo `GET /api/v1/banks/{bankId}`, nhưng phương thức Java đang bind ID bằng `@RequestParam` thay vì `@PathVariable`. API này cần được thống nhất trước khi sử dụng trong báo cáo demo.

### 4.4 Luồng tạo mã QR

```text
InvoicePaymentFragment
  -> GET /api/v1/banks/vietqr/{invoiceId}
  -> VietQRService kiểm tra invoice tồn tại
  -> BankRepository lấy bank có bankStatus = true
  -> POST https://api.vietqr.io/v2/generate
       accountNo = bank.bankAccountNo
       accountName = bank.bankAccountName
       acqId = bank.bankBin
       amount = invoice.totalAmount làm tròn 0 chữ số
       addInfo = "Payment for invoice #{invoiceId}"
  -> Upload QR data URL lên Cloudinary
  -> Mobile hiển thị qrImageUrl
```

### 4.5 Giá trị của module trong bài toán

- Tách dữ liệu tài khoản ngân hàng khỏi logic hóa đơn, cho phép đổi tài khoản nhận tiền theo cấu hình.
- Áp dụng nguyên tắc một tài khoản active để giảm nhầm lẫn khi phát sinh giao dịch.
- Tạo QR có sẵn số tiền và nội dung hóa đơn, giảm thao tác nhập tay của khách hàng.

## 5. Module quản lý voucher

### 5.1 Mục tiêu nghiệp vụ

Voucher hỗ trợ chính sách khuyến mại của câu lạc bộ và là đầu vào trực tiếp làm giảm tổng tiền hóa đơn. Quản lý có thể cấu hình loại giảm, giá trị, thời gian sử dụng, số lượng và giá trị đơn tối thiểu.

### 5.2 Dữ liệu và quy tắc trong backend

| Thuộc tính | Quy tắc thể hiện trong mã nguồn |
| --- | --- |
| `voucherType` | Chấp nhận `CASH` hoặc `PERCENTAGE`. |
| `value` | Khi tạo phải lớn hơn `0`. |
| `source` | Chấp nhận `MANUAL` hoặc `AI`. |
| `voucherCode` | Service tự sinh: tiền tố nguồn (`M`/`A`) + loại (`C`/`P`) + giá trị + 3 ký tự ngẫu nhiên. |
| `status` | Lưu theo `ACTIVE`, `INACTIVE`, `EXPIRED`. |
| `minimumAmount` | Được dùng khi gọi API lọc voucher theo giá trị hóa đơn. |
| `maximumValue` | Được `InvoiceServiceImpl` dùng làm mức giảm tối đa cho voucher phần trăm. |

### 5.3 Chức năng và API backend

| Method | Endpoint | Mục đích | Quy tắc xử lý hiện tại |
| --- | --- | --- | --- |
| `POST` | `/api/v1/vouchers` | Tạo voucher | Kiểm tra nguồn, loại, giá trị và tự sinh code. |
| `GET` | `/api/v1/vouchers` | Danh sách voucher active | Lấy voucher có `status = ACTIVE` và `endDate` sau thời điểm hiện tại. |
| `GET` | `/api/v1/vouchers/{voucherId}` | Xem chi tiết | Tìm voucher theo ID. |
| `PATCH` | `/api/v1/vouchers/{voucherId}` | Chỉnh sửa | Cho sửa trạng thái, ngày bắt đầu/kết thúc và số lượng. |
| `GET` | `/api/v1/vouchers/validate_vouchers?totalBillAmount=...` | Lọc voucher khả dụng theo tiền hóa đơn | Loại voucher có `minimumAmount` lớn hơn giá trị truyền vào. |
| `DELETE` | `/api/v1/vouchers/{voucherId}` | Xóa voucher | Đặt cờ `deleted = true`. |

### 5.4 Giao diện mobile liên quan

| Màn hình/lớp | Trách nhiệm |
| --- | --- |
| `VoucherFragment` | Hiển thị danh sách, tìm kiếm theo mã, lọc trạng thái và thao tác xóa. |
| `CreateVoucherFragment` | Form tạo hoặc cập nhật voucher: loại giảm, giá trị, thời hạn, số lượng, giá trị đơn tối thiểu. |
| `VoucherViewModel` | Gọi các use case CRUD và use case kiểm tra voucher. |
| `VoucherBottomSheet` | Cho nhân viên chọn voucher tại bước thanh toán. |

### 5.5 Cách voucher tác động tới hóa đơn

Phép giảm giá thực sự khi chốt hóa đơn nằm trong `InvoiceServiceImpl`, không phải do mobile quyết định:

| Loại voucher | Công thức backend khi thanh toán |
| --- | --- |
| `PERCENTAGE` | `discount = totalBeforeDiscount * value / 100`, sau đó giới hạn bởi `maximumValue` nếu có. |
| `CASH` | `discount = value`. Tổng cuối cùng được chặn không nhỏ hơn `0`. |

## 6. Module thanh toán hóa đơn

### 6.1 Mục tiêu nghiệp vụ

Module thanh toán chuyển một phiên sử dụng bàn đang mở thành hóa đơn đã trả tiền. Nó kết nối dữ liệu bàn, khung giá, sản phẩm/dịch vụ, voucher và tài khoản ngân hàng active để đưa ra số tiền cuối cùng và QR thanh toán.

### 6.2 Vòng đời hóa đơn

| Giai đoạn | Trạng thái dữ liệu | Xử lý chính |
| --- | --- | --- |
| Mở bàn/tạo hóa đơn | `status = UNPAID`, `startTime = now`, `paymentMethod = null` | Gắn nhân viên, bàn; chuyển bàn sang `RESERVED`. |
| Trong phiên | Hóa đơn chưa trả tiền | Các `order_details` được thêm hoặc cập nhật theo sản phẩm/dịch vụ sử dụng. |
| Xem trước thanh toán | Hóa đơn vẫn được truy vấn theo ID | Backend đặt `endTime = now` và tính lại các khoản để trả về màn hình thanh toán. |
| Chọn voucher/QR | Mobile chọn voucher; QR được yêu cầu theo ID hóa đơn | VietQR dùng tổng tiền hiện lưu trong hóa đơn và ngân hàng active. |
| Chốt thanh toán | `PUT /api/v1/invoices` | Backend đặt `endTime = now`, `status = PAID`, gắn voucher/phương thức thanh toán, tính tổng tiền và đưa bàn về `AVAILABLE`. |

### 6.3 API backend liên quan thanh toán

| Method | Endpoint | Vai trò |
| --- | --- | --- |
| `POST` | `/api/v1/invoices` | Mở hóa đơn cho một bàn và nhân viên. |
| `GET` | `/api/v1/invoices/{invoiceId}` | Lấy chi tiết/tính số tiền hiển thị khi chuẩn bị thanh toán. |
| `PUT` | `/api/v1/invoices` | Chốt hóa đơn; nhận `id`, `paymentMethod`, `voucherId`, `employeeId`, `billiardTableId`. |
| `DELETE` | `/api/v1/invoices/{invoiceId}` | Xóa mềm hóa đơn và giải phóng bàn. |
| `GET` | `/api/v1/invoices/status/{status}` | Tra cứu theo `PAID` hoặc `UNPAID`. |
| `GET` | `/api/v1/invoices/employee/{employeeId}` | Tra cứu theo nhân viên. |
| `GET` | `/api/v1/invoices/range?startDate=...&endDate=...` | Tra cứu trong tối đa 30 ngày. |
| `POST` | `/api/v1/invoices/{invoiceId}` | Xác nhận trạng thái `PAID` theo implementation hiện tại. |

### 6.4 Công thức tính tiền trong backend

Backend sử dụng hằng số `TAX_RATE = 0.10`.

```text
productAmount =
    tổng (đơn giá * số lượng) cho sản phẩm RETAIL
    + tổng tiền thuê phụ kiện RENTAL theo số giờ làm tròn lên

serviceAmount =
    tổng tiền chơi bàn theo loại bàn, thời gian chơi và các khung PriceList

subTotal = productAmount + serviceAmount
taxAmount = round(subTotal * 10%, 2)
totalBeforeDiscount = subTotal + taxAmount
totalAmount = max(totalBeforeDiscount - discountAmount, 0)
```

Lưu ý khi trình bày báo cáo: trong mã nguồn hiện tại, khoản thuê phụ kiện `RENTAL` được cộng vào biến `productAmount`, còn `serviceAmount` đại diện cho tiền bàn.

### 6.5 Luồng giao diện thanh toán trên mobile

```text
PaymentFragment
  -> tải Invoice theo invoiceId
  -> tải danh sách voucher active
  -> tải tài khoản bank active
  -> hiển thị chi tiết và tính số tiền trên giao diện
  -> nhân viên chọn voucher
  -> chuyển sang InvoicePaymentFragment

InvoicePaymentFragment
  -> tải VietQR bằng currentInvoice.id
  -> hiển thị ảnh QR cho khách quét
  -> nhân viên nhấn hoàn tất
  -> PUT /api/v1/invoices với voucherId và paymentMethod = CREDIT_CARD
  -> backend tính lại tổng tiền và đóng bàn
```

Mobile truyền thêm `FINAL_TOTAL` để hiển thị ở màn QR. Tuy nhiên, `UpdateInvoiceReq` phía backend không nhận các trường tiền do mobile tính; backend tự tính lại tổng tiền từ entity hóa đơn, bảng giá và voucher.

## 7. Luồng tích hợp tiêu biểu của ba module

### 7.1 Kịch bản thanh toán qua QR có voucher

| Bước | Tác nhân | Hoạt động | Module chịu trách nhiệm |
| --- | --- | --- | --- |
| 1 | Quản lý | Tạo tài khoản ngân hàng và đặt làm tài khoản active. | Ngân hàng |
| 2 | Quản lý | Tạo voucher `PERCENTAGE` hoặc `CASH` đang hoạt động. | Voucher |
| 3 | Nhân viên | Mở hóa đơn cho bàn; phát sinh sản phẩm/dịch vụ trong phiên. | Hóa đơn và dữ liệu phụ thuộc |
| 4 | Nhân viên | Mở màn thanh toán, xem tiền bàn, tiền dịch vụ và thuế. | Thanh toán hóa đơn |
| 5 | Nhân viên | Chọn voucher thỏa điều kiện. | Voucher + thanh toán |
| 6 | Nhân viên/khách | Hiển thị QR từ tài khoản ngân hàng active để khách chuyển khoản. | Ngân hàng + thanh toán |
| 7 | Nhân viên | Xác nhận hoàn tất; backend lưu hóa đơn `PAID`, voucher và giải phóng bàn. | Thanh toán hóa đơn |

### 7.2 Dữ liệu đầu vào và đầu ra của nghiệp vụ

| Nghiệp vụ | Đầu vào quan trọng | Đầu ra quan trọng |
| --- | --- | --- |
| Đặt bank active | `bank.id`, `bankStatus = true` | Chỉ một tài khoản dùng để tạo QR. |
| Tạo voucher | Loại, giá trị, thời hạn, mức đơn tối thiểu, mức giảm tối đa | Voucher code và cấu hình giảm giá. |
| Xem trước hóa đơn | `invoiceId`, order detail, price list | `serviceAmount`, `productAmount`, `taxAmount`, `totalAmount`. |
| Tạo QR | `invoiceId`, bank active, `invoice.totalAmount` | Chuỗi QR và URL ảnh QR. |
| Chốt hóa đơn | `invoiceId`, `voucherId`, `paymentMethod` | Hóa đơn `PAID`, tổng tiền đã lưu, bàn khả dụng. |

## 8. Đánh giá hiện trạng và hướng hoàn thiện

Các nội dung dưới đây phản ánh mã nguồn hiện tại, nên được trình bày trong phần hạn chế/hướng phát triển thay vì mô tả như chức năng đã vận hành hoàn chỉnh.

| Mức độ | Hiện trạng phát hiện | Ảnh hưởng nghiệp vụ | Hướng hoàn thiện đề xuất |
| --- | --- | --- | --- |
| Cao | `VoucherResponse` backend không có trường `id`, trong khi `VoucherDto` mobile cần `id` để chọn, sửa và xóa voucher. | Mobile ánh xạ ID mặc định thành `0`; voucher được chọn có thể không được gắn vào hóa đơn và thao tác quản trị sai bản ghi. | Thêm `id` vào response backend và kiểm thử CRUD/chọn voucher end-to-end. |
| Cao | Form mobile gửi loại giảm cố định là `AMOUNT`, backend chỉ nhận `CASH`. | Không thể tạo voucher giảm tiền cố định từ giao diện hiện tại. | Chuẩn hóa enum contract thành `CASH` và dùng chung constants/model. |
| Cao | Backend khai báo `GET /vouchers/validate_vouchers?totalBillAmount=...`, Retrofit khai báo `POST` với body; trang thanh toán lại chỉ tải danh sách active. | Kiểm tra điều kiện voucher theo hóa đơn không được thực hiện thống nhất từ mobile. | Đồng nhất endpoint, sau đó gọi validate theo tổng tiền tại `PaymentViewModel`. |
| Cao | Màn QR gọi VietQR trước khi `PUT` hóa đơn gắn voucher; VietQR đọc `invoice.totalAmount` đang lưu. | Số tiền trên QR có thể khác tổng cuối cùng sau khi áp voucher. | Tính/chốt số tiền và voucher trước, hoặc cung cấp API tạo QR từ bản tính hợp lệ đã khóa. |
| Cao | `InvoiceServiceImpl.updateInvoice` tìm voucher theo ID rồi áp giảm mà không kiểm tra trạng thái, thời hạn, số lượng hay `minimumAmount`. | Voucher hết hạn/không đủ điều kiện vẫn có thể giảm tiền nếu gửi ID trực tiếp. | Validate voucher trong transaction thanh toán và giảm số lượng sử dụng. |
| Trung bình | Mobile tính giảm giá từ `subTotal`, còn backend tính giảm trên `subTotal + tax`; mobile cũng chưa áp `maximumValue` phần trăm. | Số tiền hiển thị trước khi chốt có thể lệch số tiền backend lưu. | Dùng kết quả tính tiền từ backend làm nguồn duy nhất cho màn hình và QR. |
| Trung bình | `VoucherServiceImpl.updateVoucher` không thể hiện lệnh `save` hoặc transaction ghi dữ liệu; các hàm danh sách/validate chưa lọc đồng bộ `deleted`, thời gian bắt đầu và số lượng. | Trạng thái sửa/xóa/khả dụng voucher có nguy cơ không phản ánh đúng dữ liệu thực tế. | Bổ sung transaction/save và một hàm kiểm tra eligibility dùng chung. |
| Trung bình | `GET /invoices/{id}` đặt `endTime` và tính lại tiền trong một phương thức truy vấn; `POST /invoices/{id}` chỉ đặt `PAID` mà không tính tiền/giải phóng bàn. | API đọc có tác dụng phụ, còn endpoint xác nhận có thể tạo hóa đơn trả tiền thiếu dữ liệu. | Tách API preview khỏi cập nhật; chỉ duy trì một luồng chốt hóa đơn nguyên tử. |
| Trung bình | Entity/schema đặt unique cho `bank_bin`, trong khi BIN là mã ngân hàng chứ không phải số tài khoản. | Không thể lưu hai tài khoản nhận tiền thuộc cùng một ngân hàng. | Đổi ràng buộc duy nhất sang số tài khoản hoặc cặp phù hợp với quy tắc nghiệp vụ. |
| Thấp | API lấy bank theo ID khai báo path nhưng tham số controller là `@RequestParam`; tên tham số QR trong một số code/comment gây hiểu nhầm là bank ID. | Khó tích hợp và khó mô tả endpoint khi demo. | Sửa binding thành `@PathVariable` và đặt tên `invoiceId` xuyên suốt. |
| Thấp | Chưa thấy unit/integration test chuyên biệt cho bank, voucher và invoice payment; chỉ có test mẫu khởi tạo. | Chưa có bằng chứng kiểm thử tự động cho các quy tắc tiền và contract API. | Bổ sung test service, controller và kiểm thử Retrofit/API cho các kịch bản trọng yếu. |

## 9. Ca kiểm thử và tiêu chí nghiệm thu đề xuất

Phần này có thể sử dụng trực tiếp trong chương kiểm thử của báo cáo. Đây là danh sách ca cần chạy sau khi thống nhất các contract nêu ở mục 8.

| Mã TC | Module | Kịch bản | Kết quả mong đợi |
| --- | --- | --- | --- |
| BANK-01 | Ngân hàng | Tạo tài khoản mới | Tài khoản được lưu với `bankStatus = false` và xuất hiện trong danh sách. |
| BANK-02 | Ngân hàng | Kích hoạt tài khoản B khi tài khoản A đang active | B active, A tự chuyển inactive; `/banks/active` trả về B. |
| BANK-03 | Ngân hàng | Xóa tài khoản active | Tài khoản bị xóa mềm, không còn active; hệ thống báo chưa có bank khi tạo QR. |
| BANK-04 | Ngân hàng/Thanh toán | Tạo QR cho hóa đơn có tổng tiền đã chốt | QR chứa đúng tài khoản active, nội dung hóa đơn và số tiền phải thu. |
| VOU-01 | Voucher | Tạo voucher `CASH` hợp lệ | Backend sinh code duy nhất và trả đủ ID để mobile thao tác tiếp. |
| VOU-02 | Voucher | Tạo voucher `PERCENTAGE` có `maximumValue` | Số giảm tại thanh toán không vượt mức tối đa. |
| VOU-03 | Voucher | Chọn voucher chưa đến hạn, hết hạn, inactive hoặc hết số lượng | Chỉ voucher đủ điều kiện được áp dụng. |
| VOU-04 | Voucher | Xóa mềm voucher active | Voucher không xuất hiện trong danh sách lựa chọn thanh toán. |
| INV-01 | Thanh toán | Mở hóa đơn cho bàn khả dụng | Hóa đơn `UNPAID`, thời gian bắt đầu được lưu, bàn chuyển `RESERVED`. |
| INV-02 | Thanh toán | Chốt hóa đơn không voucher | Tiền sản phẩm, tiền bàn, VAT 10% và tổng tiền được tính đúng; bàn `AVAILABLE`. |
| INV-03 | Thanh toán/Voucher | Chốt hóa đơn với voucher đủ điều kiện | Voucher gắn vào invoice, tổng tiền backend và số tiền QR trùng nhau. |
| INV-04 | Thanh toán | Cố chốt lại hóa đơn đã `PAID` | Backend từ chối cập nhật lần hai. |
| INV-05 | Thanh toán | Tra cứu hóa đơn theo khoảng ngày trên 30 ngày | Backend trả lỗi validation đúng quy tắc. |

## 10. Minh chứng mã nguồn dùng cho báo cáo

### 10.1 Backend

| Nội dung cần trích dẫn | File nguồn |
| --- | --- |
| REST API ngân hàng và VietQR | `billiard-management/src/main/java/com/backend/billiards_management/controllers/BankController.java` |
| Nghiệp vụ tài khoản active và xóa mềm | `billiard-management/src/main/java/com/backend/billiards_management/services/bank/BankServiceImpl.java` |
| Gọi VietQR, lấy số tiền hóa đơn và upload QR | `billiard-management/src/main/java/com/backend/billiards_management/services/bank/VietQRService.java` |
| REST API voucher | `billiard-management/src/main/java/com/backend/billiards_management/controllers/VoucherController.java` |
| Sinh mã, lọc và tính voucher | `billiard-management/src/main/java/com/backend/billiards_management/services/voucher/VoucherServiceImpl.java` |
| REST API hóa đơn | `billiard-management/src/main/java/com/backend/billiards_management/controllers/InvoiceController.java` |
| Vòng đời hóa đơn và công thức thanh toán | `billiard-management/src/main/java/com/backend/billiards_management/services/invoice/InvoiceServiceImpl.java` |
| Entity dữ liệu | `entities/bank/Bank.java`, `entities/voucher/Voucher.java`, `entities/invoice/Invoice.java`, `entities/order_detail/OrderDetail.java` |
| Schema và quan hệ khóa ngoại | `billiard-management/billiard_db.sql` |

### 10.2 Mobile

| Nội dung cần trích dẫn | File nguồn |
| --- | --- |
| Quản trị tài khoản ngân hàng | `presentation/administrator/bank/BankManagementFragment.kt`, `BankViewModel.kt`, `AddBankBottomSheet.kt` |
| Quản trị voucher | `presentation/administrator/voucher/VoucherFragment.kt`, `createvoucher/CreateVoucherFragment.kt`, `VoucherViewModel.kt` |
| Chọn voucher và xem trước thanh toán | `presentation/home/payment/PaymentFragment.kt`, `PayMentViewModel.kt`, `VoucherBottomSheet.kt` |
| QR và hoàn tất giao dịch | `presentation/home/payment/invoice/InvoicePaymentFragment.kt`, `InVoicePaymentViewModel.kt` |
| Contract gọi API | `data/remote/api/BankApiService.kt`, `VoucherApiService.kt`, `InvoiceApiService.kt` |

Các đường dẫn mobile trong bảng trên được tính từ `mobile-app/app/src/main/java/com/example/billiard/`.

## 11. Gợi ý bố cục đưa vào báo cáo

| Phần báo cáo | Nội dung lấy từ tài liệu này |
| --- | --- |
| Phân tích yêu cầu | Mục 1, mục 2 và mục tiêu nghiệp vụ tại mục 4-6. |
| Thiết kế hệ thống | Kiến trúc tại mục 2, mô hình dữ liệu tại mục 3, API của từng module. |
| Cài đặt chức năng phụ trách | Luồng ngân hàng/VietQR, quy tắc voucher, công thức và luồng thanh toán tại mục 4-7. |
| Kiểm thử | Bảng ca kiểm thử tại mục 9. |
| Đánh giá và hướng phát triển | Các sai lệch tích hợp và đề xuất tại mục 8. |
| Phụ lục minh chứng | Danh sách file tại mục 10 và ảnh chụp giao diện/API khi chạy thực nghiệm. |
