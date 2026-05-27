# TÀI LIỆU KỸ THUẬT MODULE NGÂN HÀNG, VOUCHER VÀ THANH TOÁN

Tài liệu mô tả phần chức năng được phân công cho ba module **quản lý ngân hàng**, **quản lý voucher** và **thanh toán hóa đơn** của hệ thống Billiards Club Mobile. Nội dung được đối chiếu với mã nguồn backend Spring Boot, ứng dụng Android Kotlin và script PostgreSQL trong workspace tại ngày **27/05/2026**.

Các nội dung ghi là **lưu ý hiện trạng** phản ánh giới hạn hoặc sai lệch contract trong code hiện có; đây không phải là chức năng đã hoàn thiện.

## 1. Danh sách chức năng được phân công

### 1.1. Phạm vi ba module

Mã nguồn không lưu thông tin gán từng chức năng cho từng thành viên. Vì vậy, bảng dưới đây xác định phạm vi chức năng của phần báo cáo/triển khai được phân công, thay vì suy diễn người thực hiện.

| Mã chức năng | Module | Chức năng phụ trách | Kết quả nghiệp vụ cần đạt |
| --- | --- | --- | --- |
| `BANK-01` | Quản lý ngân hàng | Thêm tài khoản nhận chuyển khoản | Lưu BIN ngân hàng, số tài khoản, tên chủ tài khoản, tên/logo ngân hàng; tài khoản mới mặc định chưa active. |
| `BANK-02` | Quản lý ngân hàng | Xem danh sách tài khoản | Hiển thị các tài khoản chưa bị xóa mềm trên màn quản trị. |
| `BANK-03` | Quản lý ngân hàng | Chọn tài khoản nhận tiền mặc định | Một tài khoản có `bankStatus = true`; khi chọn tài khoản mới, backend tắt active của tài khoản cũ. |
| `BANK-04` | Quản lý ngân hàng | Xóa tài khoản | Đánh dấu `deleted = true`, đồng thời tắt `bankStatus` của tài khoản bị xóa. |
| `BANK-05` | Quản lý ngân hàng / Thanh toán | Tạo VietQR cho hóa đơn | Dùng ngân hàng active và số tiền hóa đơn để sinh chuỗi QR, ảnh QR cho màn thanh toán. |
| `VOU-01` | Quản lý voucher | Tạo voucher | Nhập loại giảm, giá trị, thời hạn, số lượng, mức tối thiểu/tối đa; backend sinh mã voucher. |
| `VOU-02` | Quản lý voucher | Xem danh sách/chi tiết voucher | Hiển thị voucher active còn thời hạn và dữ liệu chi tiết phục vụ chỉnh sửa. |
| `VOU-03` | Quản lý voucher | Cập nhật voucher | Điều chỉnh trạng thái, ngày bắt đầu/kết thúc và số lượng. |
| `VOU-04` | Quản lý voucher | Xóa voucher | Xóa mềm voucher để bảo toàn lịch sử hóa đơn liên kết. |
| `VOU-05` | Voucher / Thanh toán | Lọc và chọn voucher cho hóa đơn | Lọc voucher theo mức đơn tối thiểu và truyền voucher được chọn vào bước chốt hóa đơn. |
| `PAY-01` | Thanh toán | Mở hóa đơn khi bắt đầu dùng bàn | Tạo invoice `UNPAID`, ghi thời điểm bắt đầu, nhân viên, bàn và chuyển bàn sang `RESERVED`. |
| `PAY-02` | Thanh toán | Xem trước hóa đơn | Tính tiền bàn, sản phẩm/dịch vụ, VAT và hiển thị cho nhân viên trước khi thanh toán. |
| `PAY-03` | Thanh toán | Thanh toán QR/chuyển khoản | Hiển thị VietQR lấy từ ngân hàng active để khách hàng quét. |
| `PAY-04` | Thanh toán | Chốt hóa đơn | Lưu phương thức thanh toán, voucher, tổng tiền cuối; chuyển invoice sang `PAID` và bàn về `AVAILABLE`. |
| `PAY-05` | Thanh toán | Tra cứu/xóa hóa đơn | Danh sách hóa đơn, lọc theo trạng thái/nhân viên/khoảng ngày và xóa mềm khi cần. |

### 1.2. Tác nhân và quyền sử dụng

| Tác nhân | Chức năng sử dụng trong phạm vi tài liệu |
| --- | --- |
| Quản lý/administrator | Cấu hình tài khoản ngân hàng, chọn bank active; tạo, sửa, xóa voucher. |
| Nhân viên thu ngân/phục vụ | Mở hóa đơn bàn, xem chi tiết tiền, chọn voucher, hiển thị QR và xác nhận hoàn tất thanh toán. |
| Khách hàng | Quét mã QR và thực hiện chuyển khoản ngoài ứng dụng. |
| Hệ thống backend | Kiểm soát dữ liệu, tính tiền, lưu trạng thái hóa đơn và tích hợp VietQR/Cloudinary. |

### 1.3. Luồng nghiệp vụ tích hợp tiêu biểu

| Bước | Thao tác | Module tham gia | Dữ liệu chính |
| --- | --- | --- | --- |
| 1 | Quản lý tạo tài khoản và đặt một tài khoản active. | Ngân hàng | `bank.bank_status = true` |
| 2 | Quản lý tạo voucher active có điều kiện sử dụng. | Voucher | `vouchers.type`, `value`, `minimum_amount`, `maximum_amount` |
| 3 | Nhân viên mở bàn. | Thanh toán | `invoices.status = UNPAID`, bàn `RESERVED` |
| 4 | Nhân viên thêm hàng hóa/dịch vụ trong phiên chơi. | Thanh toán phụ thuộc order detail | `order_details.invoice_id` |
| 5 | Nhân viên mở màn thanh toán và chọn voucher. | Thanh toán + Voucher | Tổng tiền xem trước, `voucherId` được chọn |
| 6 | Ứng dụng tải QR cho hóa đơn để khách quét. | Thanh toán + Ngân hàng | `invoiceId`, bank active, `totalAmount` |
| 7 | Nhân viên xác nhận giao dịch hoàn tất. | Thanh toán | Invoice `PAID`, bàn `AVAILABLE` |

## 2. Kiến trúc chi tiết hệ thống

### 2.1. Thành phần công nghệ

| Thành phần | Công nghệ trong dự án | Trách nhiệm trong ba module |
| --- | --- | --- |
| Ứng dụng mobile | Android Kotlin, XML ViewBinding, Hilt, Coroutines/Flow, Retrofit, Gson, Glide | Hiển thị màn quản trị/nghiệp vụ thanh toán, gọi REST API, tải ảnh QR. |
| Backend nghiệp vụ | Spring Boot, Spring MVC, Spring Data JPA, Spring Security OAuth2 Resource Server | Cung cấp REST API, xử lý quy tắc bank/voucher/invoice, tính tiền và tích hợp dịch vụ ngoài. |
| Cơ sở dữ liệu | PostgreSQL | Lưu bank, voucher, invoice, order detail, price list, bàn và nhân viên. |
| Xác thực | Keycloak JWT | Cấp token đăng nhập; các API bank, voucher và invoice yêu cầu request đã xác thực. |
| Sinh QR | VietQR Generate API | Tạo nội dung/ảnh QR theo tài khoản nhận tiền và số tiền hóa đơn. |
| Lưu ảnh QR | Cloudinary | Nhận data URL ảnh QR từ VietQR và trả URL HTTPS để Android hiển thị. |

### 2.2. Kiến trúc phân lớp và đường đi của request

```text
Android Application
  Fragment / BottomSheet
    -> ViewModel (StateFlow<Resource<...>>)
      -> UseCase
        -> Domain Repository interface
          -> RepositoryImpl
            -> Retrofit ApiService + AuthInterceptor (Bearer JWT)
              -> HTTP /api/v1/*

Spring Boot Backend
  REST Controller
    -> Service interface / ServiceImpl (@Transactional ở các thao tác chính)
      -> Spring Data JpaRepository
        -> PostgreSQL

Tích hợp thanh toán QR
  InvoicePaymentFragment
    -> GET /api/v1/banks/vietqr/{invoiceId}
      -> VietQRService
        -> InvoiceRepository + BankRepository
        -> POST https://api.vietqr.io/v2/generate
        -> Cloudinary uploader
      <- qrCode, qrImageUrl
    <- Glide hiển thị qrImageUrl
```

### 2.3. Kết nối chi tiết giữa các thành phần

#### a. Module quản lý ngân hàng

```text
BankManagementFragment / AddBankBottomSheet
  -> BankViewModel
    -> GetBanksUseCase | CreateBankUseCase | UpdateBankUseCase | DeleteBankUseCase
      -> BankRepositoryImpl
        -> BankApiService
          -> BankController
            -> BankServiceImpl
              -> BankRepository
                -> bảng bank
```

`BankServiceImpl.updateBank()` thực hiện quy tắc active duy nhất ở tầng backend: nếu tài khoản đang inactive được cập nhật thành active, service duyệt các tài khoản chưa xóa và tắt tài khoản active cũ trước khi lưu tài khoản mới.

#### b. Module quản lý voucher

```text
VoucherFragment / CreateVoucherFragment
  -> VoucherViewModel
    -> Voucher UseCases
      -> VoucherRepositoryImpl
        -> VoucherApiService
          -> VoucherController
            -> VoucherServiceImpl
              -> VoucherRepository
                -> bảng vouchers
```

`VoucherServiceImpl` sinh `voucherCode`, quản lý danh sách và lọc theo số tiền. Khi chốt hóa đơn, phép giảm thực tế hiện được tính lại tại `InvoiceServiceImpl`, không lấy kết quả tính từ mobile làm nguồn chính thức.

#### c. Module thanh toán

```text
PaymentFragment
  -> PaymentViewModel
    -> GetInvoiceByIdUseCase ------> Invoice API / InvoiceServiceImpl
    -> GetActiveVouchersUseCase ---> Voucher API / VoucherServiceImpl
    -> getActiveUseCase -----------> Bank API / BankServiceImpl

InvoicePaymentFragment
  -> InVoicePaymentViewModel
    -> GetVietQrUseCase -----------> VietQRService -> VietQR + Cloudinary
    -> UpdateInvoiceUseCase -------> InvoiceServiceImpl -> PostgreSQL
```

`InvoiceServiceImpl` là nơi hợp nhất dữ liệu: thời gian chơi và loại bàn để lấy bảng giá, order detail để tính sản phẩm/dịch vụ, voucher để giảm giá, sau đó cập nhật invoice và giải phóng bàn.

### 2.4. Quan hệ dữ liệu giữa ba module

```text
bank
  (không có khóa ngoại tới invoice; bank active được tra cứu lúc sinh QR)

vouchers 1 ---- n invoices n ---- 1 billiard_tables
                         |
                         +---- n order_details n ---- 1 products
                         |
                         +---- 1 employees

price_lists
  (được ghép nghiệp vụ với billiard_tables qua table_type khi tính tiền bàn)
```

| Kết nối | Cách triển khai | Ý nghĩa |
| --- | --- | --- |
| `invoices.voucher_id -> vouchers.id` | Quan hệ `@ManyToOne` trong `Invoice` | Một hóa đơn dùng tối đa một voucher; một voucher có thể được tham chiếu bởi nhiều hóa đơn. |
| `invoices.billiard_table_id -> billiard_tables.id` | Quan hệ `@ManyToOne` | Xác định bàn và loại bàn cần tính phí; bàn đổi trạng thái khi mở/chốt hóa đơn. |
| `invoices.employee_id -> employees.id` | Quan hệ `@ManyToOne` | Lưu nhân viên thao tác hóa đơn. |
| `order_details.invoice_id -> invoices.id` | Quan hệ `Invoice.orderDetails` | Cộng tiền hàng hóa hoặc tiền thuê phụ kiện/dịch vụ phát sinh. |
| `price_lists.table_type` với `billiard_tables.table_type` | Truy vấn `findByTableType()` | Lấy đơn giá theo khung giờ cho phí sử dụng bàn. |
| Bank active với invoice | Tra cứu runtime trong `VietQRService` | QR nhận tài khoản từ `bankStatus = true` và số tiền từ `invoice.totalAmount`. |

### 2.5. Công thức tính tiền và trạng thái thanh toán

Backend sử dụng `TAX_RATE = 0.10` trong `InvoiceServiceImpl`.

```text
productAmount =
    tổng(price * quantity) của order detail thuộc nhóm RETAIL
    + tổng(price * số giờ làm tròn lên) của order detail không thuộc RETAIL

serviceAmount =
    phí sử dụng bàn theo thời gian chơi, tableType và các khung price_lists

subTotal = productAmount + serviceAmount
taxAmount = round(subTotal * 10%, 2)
totalBeforeDiscount = subTotal + taxAmount

PERCENTAGE: discount = totalBeforeDiscount * value / 100,
            bị giới hạn bởi maximumValue nếu có
CASH:       discount = value

totalAmount = max(totalBeforeDiscount - discount, 0)
```

| Thời điểm | Trạng thái invoice/bàn | Xử lý |
| --- | --- | --- |
| Mở bàn bằng `POST /invoices` | Invoice `UNPAID`, bàn `RESERVED` | Ghi `startTime`, nhân viên và bàn. |
| Xem trước bằng `GET /invoices/{id}` | Invoice còn theo trạng thái hiện tại | Service đặt `endTime` tại lúc gọi và tính các khoản hiển thị. |
| Chốt bằng `PUT /invoices` | Invoice `PAID`, bàn `AVAILABLE` | Gắn voucher/phương thức, tính lại tổng cuối và lưu. |

## 3. Code đáp ứng chức năng

### 3.1. Backend module quản lý ngân hàng

#### Lớp và hàm chính

| Lớp/file | Hàm hoặc thành phần | Giải thích |
| --- | --- | --- |
| `entities/bank/Bank.java` | Entity `Bank` | Ánh xạ bảng `bank`; lưu BIN, số tài khoản, tên chủ tài khoản, thông tin hiển thị và cờ `bankStatus`. |
| `repositories/BankRepository.java` | `findByDeletedFalse()` | Lấy danh sách bank chưa xóa cho màn quản trị. |
|  | `findByBankStatusAndDeletedFalse(true)` | Lấy bank active hợp lệ cho API kiểm tra cấu hình. |
|  | `findByBankStatus(true)` | Hàm hiện được `VietQRService` sử dụng để tìm bank sinh QR. |
| `services/bank/BankServiceImpl.java` | `createBank()` | Tạo bank mới với `bankStatus = false` bất kể giá trị gửi từ client. |
|  | `updateBank()` / `deactivateAllBanks()` | Sửa dữ liệu và bảo đảm chỉ một bank active trong luồng cập nhật. |
|  | `getAllBanks()` / `getActiveBank()` | Trả danh sách quản trị hoặc tài khoản nhận tiền hiện hành. |
|  | `deleteBank()` | Xóa mềm và tắt active tài khoản. |
| `services/bank/VietQRService.java` | `generateVietQR(invoiceId)` | Tải invoice và bank active; tạo request gửi VietQR với số tiền hóa đơn. |
|  | `getShortVietQR(invoiceId)` | Upload data URL ảnh QR lên Cloudinary và trả `qrCode`, `qrImageUrl`. |
| `controllers/BankController.java` | Các handler REST | Công bố API CRUD, bank active và API VietQR. |
| `dtos/request/bank/*`, `dtos/response/bank/*` | Payload request/response | Contract JSON trao đổi với mobile; `ShortVietQRRes` chỉ gồm chuỗi QR và URL ảnh. |

#### API backend

| Method | Endpoint | Hàm xử lý | Mục đích |
| --- | --- | --- | --- |
| `POST` | `/api/v1/banks` | `createBank()` | Tạo tài khoản nhận tiền. |
| `PUT` | `/api/v1/banks` | `updateBank()` | Sửa tài khoản hoặc kích hoạt làm tài khoản mặc định. |
| `GET` | `/api/v1/banks` | `getAllBanks()` | Danh sách tài khoản chưa xóa. |
| `GET` | `/api/v1/banks/active` | `getActiveBank()` | Bank active dùng ở bước chuẩn bị thanh toán. |
| `DELETE` | `/api/v1/banks/{bankId}` | `deleteBank()` | Xóa mềm bank. |
| `GET` | `/api/v1/banks/vietqr/{id}` | `getVietQRDataObject()` | Tạo QR; `{id}` trong code là **invoiceId**, không phải bank ID. |
| `GET` | `/api/v1/banks/{bankId}` | `getBankById()` | Ý định lấy chi tiết bank; hiện cần sửa binding tham số như ghi tại mục 4.5. |

### 3.2. Backend module quản lý voucher

#### Lớp và hàm chính

| Lớp/file | Hàm hoặc thành phần | Giải thích |
| --- | --- | --- |
| `entities/voucher/Voucher.java` | Entity `Voucher` | Ánh xạ bảng `vouchers`; cấu hình loại giảm, giá trị, nguồn, trạng thái, thời hạn, số lượng và điều kiện tiền. |
| `entities/voucher/enums/*` | `VoucherType`, `VoucherStatus`, `VoucherSource` | Giá trị hợp lệ: `CASH`/`PERCENTAGE`, `ACTIVE`/`INACTIVE`/`EXPIRED`, `AI`/`MANUAL`. |
| `repositories/VoucherRepository.java` | `findAllByStatus()` | Tìm voucher theo trạng thái, được danh sách active và validate sử dụng. |
| `services/voucher/VoucherServiceImpl.java` | `createVoucher()` | Kiểm tra nguồn/loại/giá trị rồi sinh code và lưu voucher. |
|  | `getActiveVouchers()` | Trả voucher `ACTIVE` có `endDate` sau thời điểm gọi. |
|  | `updateVoucher()` | Nhận thay đổi thời hạn, trạng thái, số lượng; lưu ý việc persist hiện trạng tại mục 4.5. |
|  | `validateVouchers(totalBillAmount)` | Lọc voucher active có `minimumAmount` không vượt tổng tiền đầu vào. |
|  | `calculateDiscount()` | Hàm hỗ trợ tính giảm trong service voucher; luồng chốt invoice hiện dùng phép tính riêng trong `InvoiceServiceImpl`. |
|  | `deleteVoucher()` | Đặt `deleted = true` và lưu để giữ lịch sử liên kết. |
| `controllers/VoucherController.java` | Các handler REST | API danh sách, chi tiết, tạo, sửa, validate và xóa voucher. |
| `dtos/request/voucher/*`, `VoucherResponse.java` | Payload voucher | Mô tả dữ liệu API nhận/trả cho ứng dụng Android. |

#### Quy tắc sinh mã voucher

```text
voucherCode = sourcePrefix + typePrefix + value + randomSuffix

sourcePrefix: A = AI, M = MANUAL
typePrefix:   P = PERCENTAGE, C = CASH
randomSuffix: 3 ký tự ngẫu nhiên trong A-Z và 0-9
```

Ví dụ về cấu trúc mã: voucher thủ công giảm phần trăm bắt đầu bằng `MP`; voucher thủ công giảm tiền cố định bắt đầu bằng `MC`.

#### API backend

| Method | Endpoint | Hàm xử lý | Mục đích |
| --- | --- | --- | --- |
| `GET` | `/api/v1/vouchers` | `getActiveVouchers()` | Danh sách voucher active còn thời hạn theo service. |
| `GET` | `/api/v1/vouchers/{voucherId}` | `getVoucherById()` | Chi tiết voucher. |
| `POST` | `/api/v1/vouchers` | `createVoucher()` | Tạo voucher và sinh code. |
| `PATCH` | `/api/v1/vouchers/{voucherId}` | `updateVoucher()` | Cập nhật trạng thái/thời hạn/số lượng. |
| `GET` | `/api/v1/vouchers/validate_vouchers?totalBillAmount=...` | `validateVouchers()` | Lọc theo mức tiền tối thiểu. |
| `DELETE` | `/api/v1/vouchers/{voucherId}` | `deleteVoucher()` | Xóa mềm voucher. |

### 3.3. Backend module thanh toán hóa đơn

#### Lớp và hàm chính

| Lớp/file | Hàm hoặc thành phần | Giải thích |
| --- | --- | --- |
| `entities/invoice/Invoice.java` | Entity `Invoice` | Bản ghi trung tâm: trạng thái, phương thức, các khoản tiền, voucher, nhân viên, bàn và order details. |
| `entities/invoice/enums/*` | `PaymentStatus`, `PaymentMethod` | Trạng thái `UNPAID`/`PAID`; phương thức `CASH`/`CREDIT_CARD`. |
| `entities/order_detail/OrderDetail.java` | Entity chi tiết | Lưu sản phẩm/dịch vụ phát sinh để tính `productAmount`. |
| `entities/price_list/PriceList.java` | Entity bảng giá | Lưu đơn giá bàn theo loại bàn và khung giờ. |
| `repositories/InvoiceRepository.java` | Các hàm `findBy...` | Lấy danh sách chưa xóa, lọc trạng thái, nhân viên và khoảng thời gian. |
| `repositories/PricelistRepository.java` | `findByTableType()` | Truy vấn các khung giá cho loại bàn đang thanh toán. |
| `services/invoice/InvoiceServiceImpl.java` | `createInvoice()` | Mở invoice `UNPAID`, chuyển bàn sang `RESERVED`. |
|  | `getInvoiceById()` | Tính dữ liệu xem trước dựa trên thời điểm gọi. |
|  | `updateInvoice()` | Chốt thanh toán: gắn voucher/phương thức, tính tổng, đặt `PAID`, nhả bàn. |
|  | `calculateInvoiceAmounts()` | Cộng các khoản tiền, VAT và trừ voucher. |
|  | `calculateVoucherDiscount()` | Áp giảm `CASH` hoặc `PERCENTAGE`; giới hạn `maximumValue` cho phần trăm. |
|  | `calculateServiceAmountByPriceList()` | Chia khoảng chơi theo khung giá, kể cả khung qua nửa đêm. |
|  | `deleteInvoice()` | Xóa mềm invoice và order details, giải phóng bàn. |
|  | `confirmInvoice()` | Endpoint xác nhận rút gọn; hiện chỉ đổi status, không thay thế cho `updateInvoice()`. |
| `controllers/InvoiceController.java` | Các handler REST | API vòng đời hóa đơn và truy vấn báo cáo. |
| `dtos/request/invoice/*`, `InvoiceRes.java` | Payload hóa đơn | `UpdateInvoiceReq` backend nhận ID, payment method, voucher, employee, table; số tiền được backend tính. |

#### API backend

| Method | Endpoint | Hàm xử lý | Mục đích |
| --- | --- | --- | --- |
| `POST` | `/api/v1/invoices` | `createInvoice()` | Mở hóa đơn và giữ bàn. |
| `GET` | `/api/v1/invoices/{invoiceId}` | `getInvoiceById()` | Xem chi tiết và tính tiền tại thời điểm thanh toán. |
| `PUT` | `/api/v1/invoices` | `updateInvoice()` | Chốt hóa đơn đầy đủ với voucher/phương thức. |
| `GET` | `/api/v1/invoices` | `getAllInvoices()` | Danh sách hóa đơn chưa xóa mềm. |
| `DELETE` | `/api/v1/invoices/{invoiceId}` | `deleteInvoice()` | Xóa mềm hóa đơn và nhả bàn. |
| `GET` | `/api/v1/invoices/status/{status}` | `getInvoicesByStatus()` | Tra cứu `PAID` hoặc `UNPAID`. |
| `GET` | `/api/v1/invoices/employee/{employeeId}` | `getInvoicesByEmployeeId()` | Tra cứu hóa đơn theo nhân viên. |
| `GET` | `/api/v1/invoices/range?startDate=...&endDate=...` | `getInvoicesByRange()` | Tra cứu khoảng ngày tối đa 30 ngày. |
| `POST` | `/api/v1/invoices/{invoiceId}` | `confirmInvoice()` | Xác nhận rút gọn; không tính tiền và không giải phóng bàn theo code hiện tại. |

### 3.4. Code Android đáp ứng chức năng

#### Lớp dùng chung và kết nối

| File/lớp | Trách nhiệm |
| --- | --- |
| `di/NetworkModule.kt` | Tạo Retrofit, OkHttp, đăng ký `BankApiService`, `VoucherApiService`, `InvoiceApiService`; hiện đặt cứng base URL backend. |
| `core/network/AuthInterceptor.kt` | Đính kèm header `Authorization: Bearer <token>` sau đăng nhập. |
| `di/RepositoryModule.kt` | Bind interface domain với `BankRepositoryImpl`, `VoucherRepositoryImpl`, `InvoiceRepositoryImpl`. |
| `core/base/BaseRepository` và `Resource` | Chuẩn hóa kết quả thành công/lỗi/loading cho ViewModel và UI. |

#### Module ngân hàng trên Android

| Lớp/file | Hàm/luồng chính | Giải thích |
| --- | --- | --- |
| `data/remote/api/BankApiService.kt` | `getBanks`, `createBank`, `updateBank`, `deleteBank`, `getActive`, `getVietQr` | Retrofit contract tương ứng API backend bank/VietQR. |
| `data/repository/BankRepositoryImpl.kt` | Các hàm repository | Gọi API và ánh xạ DTO sang model domain. |
| `domain/usecase/bank/BankUseCases.kt` | CRUD và `GetVietQrUseCase` | Bọc thao tác repository thành Flow phát trạng thái tải/kết quả. |
| `presentation/administrator/bank/BankViewModel.kt` | `loadBanks`, `createBank`, `updateBank`, `deleteBank` | Điều phối dữ liệu màn quản lý bank và reload sau thao tác. |
| `BankManagementFragment.kt`, `AddBankBottomSheet.kt`, `BankAdapter.kt` | UI quản trị | Hiển thị danh sách, form thêm, chọn active và hộp xác nhận xóa. |

#### Module voucher trên Android

| Lớp/file | Hàm/luồng chính | Giải thích |
| --- | --- | --- |
| `data/remote/api/VoucherApiService.kt` | CRUD, `validateVouchers` | Retrofit contract voucher; validate hiện chưa khớp HTTP contract backend. |
| `data/repository/VoucherRepositoryImpl.kt` | Các hàm repository | Ánh xạ request/response voucher giữa UI và REST API. |
| `domain/usecase/voucher/VoucherUseCases.kt` | Get/Create/Update/Delete/Validate | Tách nghiệp vụ gọi dữ liệu khỏi ViewModel. |
| `presentation/administrator/voucher/VoucherViewModel.kt` | `loadActiveVouchers`, CRUD, validate | Điều phối danh sách và trạng thái thao tác quản trị. |
| `VoucherFragment.kt`, `createvoucher/CreateVoucherFragment.kt` | UI quản trị | Danh sách, tạo mới, sửa/xóa voucher. |
| `presentation/home/payment/VoucherBottomSheet.kt` | UI lựa chọn | Chọn voucher tại màn thanh toán. |

#### Module thanh toán trên Android

| Lớp/file | Hàm/luồng chính | Giải thích |
| --- | --- | --- |
| `data/remote/api/InvoiceApiService.kt` | `getInvoiceById`, `createInvoice`, `updateInvoice`, `deleteInvoice` | Retrofit API vòng đời hóa đơn. |
| `data/repository/InvoiceRepositoryImpl.kt` | Các hàm repository | Gọi invoice API và chuyển `InvoiceDto` thành domain model. |
| `domain/usecase/invoice/InvoiceUseCases.kt` | Các use case invoice | Kết nối ViewModel với repository. |
| `presentation/home/payment/PayMentViewModel.kt` | `loadInvoiceDetail`, `loadActiveVouchers`, `loadActiveBank` | Tập hợp dữ liệu cần trước khi thu tiền. |
| `presentation/home/payment/PaymentFragment.kt` | `applyVoucher`, `calculateFinalTotal` | Hiển thị hóa đơn và tổng tạm tính phía mobile, chuyển dữ liệu sang trang QR. |
| `presentation/home/payment/invoice/InVoicePaymentViewModel.kt` | `loadQrCode`, `completePayment` | Tải QR và gọi update invoice để chốt. |
| `presentation/home/payment/invoice/InvoicePaymentFragment.kt` | Bind QR, xác nhận hoàn tất | Tải ảnh bằng Glide, gửi `paymentMethod = CREDIT_CARD` và voucher đã chọn. |

### 3.5. Bảng cơ sở dữ liệu liên quan

Mọi entity kế thừa `BaseEntity`, do đó có các cột chung `id`, `created_at`, `updated_at`, `deleted` để hỗ trợ audit và xóa mềm.

| Bảng | Cột nghiệp vụ quan trọng | Vai trò trong chức năng |
| --- | --- | --- |
| `bank` | `bank_bin`, `bank_account_no`, `bank_account_name`, `bank_status`, `bank_name`, `bank_short_name`, `bank_logo` | Cấu hình tài khoản nhận chuyển khoản và thông tin gửi sang VietQR. |
| `vouchers` | `voucher_code`, `type`, `value`, `source`, `status`, `start_date`, `end_date`, `quantity`, `minimum_amount`, `maximum_amount` | Lưu điều kiện và giá trị giảm giá. `voucher_code` có unique constraint. |
| `invoices` | `start_time`, `end_time`, `status`, `payment_method`, `product_amount`, `service_amount`, `tax_amount`, `total_amount`, `voucher_id`, `employee_id`, `billiard_table_id` | Lưu phiên chơi và kết quả thanh toán cuối. |
| `order_details` | `price`, `quantity`, `start_time`, `end_time`, `invoice_id`, `product_id` | Đầu vào tính tiền hàng hóa/phụ kiện/dịch vụ. |
| `price_lists` | `start_time`, `end_time`, `table_type`, `unit_price` | Đầu vào tính tiền sử dụng bàn theo khung thời gian. |
| `billiard_tables` | `status`, `table_type` | Bàn được giữ khi mở invoice và giải phóng khi chốt/xóa invoice. |

| Khóa/ràng buộc trong `billiard_db.sql` | Tác dụng |
| --- | --- |
| `invoices.voucher_id` tham chiếu `vouchers.id` | Lưu voucher đã áp trên hóa đơn. |
| `invoices.billiard_table_id` tham chiếu `billiard_tables.id` | Liên kết phiên thanh toán với bàn. |
| `invoices.employee_id` tham chiếu `employees.id` | Liên kết nhân viên thực hiện. |
| `order_details.invoice_id` tham chiếu `invoices.id` | Tập hợp chi tiết phát sinh theo hóa đơn. |
| Check `invoices.status` và `payment_method` | Chỉ chấp nhận `PAID`/`UNPAID`, `CASH`/`CREDIT_CARD`. |
| Check enum trên `vouchers` | Chỉ chấp nhận source, status và type được khai báo. |
| Unique `bank.bank_bin` | Code hiện chỉ cho một bản ghi trên mỗi BIN; xem lưu ý triển khai. |

### 3.6. API/dịch vụ ngoài được gọi

| Dịch vụ | Code gọi | Dữ liệu gửi/nhận | Mục đích |
| --- | --- | --- | --- |
| Keycloak | Backend `KeycloakUserService`, Android `AuthInterceptor` | Đăng nhập/refresh token; request nghiệp vụ gửi Bearer JWT | Bảo vệ API bank, voucher và invoice theo `SecurityConfig`. |
| VietQR Generate API: `POST https://api.vietqr.io/v2/generate` | `VietQRService.generateVietQR()` | Gửi `accountNo`, `accountName`, `acqId` từ bank; `amount`, `addInfo` từ invoice; nhận QR/data URL | Sinh QR chuyển khoản. |
| Cloudinary upload | `VietQRService.getShortVietQR()` | Upload `qrDataURL`; nhận `secure_url` | Tạo URL ảnh QR để client tải ổn định. |
| Glide (thư viện client) | `InvoicePaymentFragment` | Tải `qrImageUrl` vào `ImageView` | Hiển thị QR trên ứng dụng Android. |

## 4. Hướng dẫn và các lưu ý khi cài đặt, triển khai

### 4.1. Điều kiện môi trường

| Hạng mục | Yêu cầu theo cấu hình hiện tại |
| --- | --- |
| Backend | Maven Wrapper trong `billiard-management/`; `pom.xml` đặt compiler `source/target = 23` và `--enable-preview`, do đó môi trường build hiện tại cần JDK 23 hoặc cần đồng nhất lại cấu hình Java trước khi build. |
| Cơ sở dữ liệu | PostgreSQL, database mặc định `billiard_db`, script tham khảo `billiard-management/billiard_db.sql`. |
| Xác thực | Keycloak chạy mặc định tại `http://localhost:8080`, realm `billiard-management`, client `mobile-client`. |
| QR và ảnh | Backend cần truy cập Internet tới VietQR và tài khoản Cloudinary hợp lệ. |
| Mobile | Android Studio/Android SDK 34, Android tối thiểu API 24; module app biên dịch Java/Kotlin target 17. |
| Kết nối mạng | Backend mặc định cổng `9090`; thiết bị Android phải truy cập được địa chỉ backend. |

### 4.2. Cài đặt và chạy backend

1. Tạo cơ sở dữ liệu PostgreSQL:

   ```powershell
   createdb -U postgres billiard_db
   psql -U postgres -d billiard_db -f .\billiard_db.sql
   ```

   Dự án đang đặt `spring.jpa.hibernate.ddl-auto=update`. Khi triển khai thật cần chọn một cơ chế migration có kiểm soát thay vì vừa import dump vừa để Hibernate tự cập nhật schema không được kiểm duyệt.

2. Cấu hình biến môi trường trước khi chạy backend:

   ```powershell
   $env:DB_URL = 'jdbc:postgresql://localhost:5432/billiard_db'
   $env:DB_USERNAME = 'postgres'
   $env:DB_PASSWORD = '<database-password>'
   $env:KEYCLOAK_REALM = 'billiard-management'
   $env:KEYCLOAK_CLIENT_ID = 'mobile-client'
   $env:KEYCLOAK_AUTH_SERVER_URL = 'http://localhost:8080'
   $env:CLOUDINARY_CLOUD_NAME = '<cloud-name>'
   $env:CLOUDINARY_API_KEY = '<api-key>'
   $env:CLOUDINARY_API_SECRET = '<api-secret>'
   ```

3. Cấu hình Keycloak:

   - Tạo realm `billiard-management` và client `mobile-client` phù hợp với luồng đăng nhập của ứng dụng.
   - Đảm bảo issuer token trùng `spring.security.oauth2.resourceserver.jwt.issuer-uri`.
   - API `/api/v1/auth/**` được mở; các API `/api/v1/banks/**`, `/api/v1/vouchers/**`, `/api/v1/invoices/**` cần JWT hợp lệ.

4. Chạy backend từ thư mục `billiard-management`:

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

5. Kiểm tra trước khi chạy mobile:

   - Đăng nhập lấy access token.
   - Gọi `GET /api/v1/banks/active` với Bearer token; nếu chưa có bank active thì tạo và kích hoạt một tài khoản.
   - Thử tạo QR chỉ sau khi Cloudinary đã cấu hình và hóa đơn có `totalAmount`.

### 4.3. Cài đặt và chạy ứng dụng Android

1. Mở thư mục `mobile-app/` bằng Android Studio hoặc build bằng wrapper:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

2. Cập nhật địa chỉ backend trong `mobile-app/app/src/main/java/com/example/billiard/di/NetworkModule.kt`:

   | Môi trường chạy app | Base URL thường dùng |
   | --- | --- |
   | Android Emulator và backend trên máy phát triển | `http://10.0.2.2:9090/` |
   | Thiết bị thật cùng mạng LAN | `http://<ip-may-chay-backend>:9090/` |
   | Triển khai production | URL HTTPS của API gateway/backend |

   Code hiện đặt cứng `http://26.4.107.54:9090/`; không nên đưa địa chỉ môi trường cá nhân vào bản phát hành.

3. Đăng nhập trên app trước khi mở các màn bank, voucher hoặc thanh toán. `AuthInterceptor` tự thêm access token vào request sau khi phiên đăng nhập đã được lưu.

4. Trình tự dữ liệu tối thiểu để thử thanh toán QR:

   - Có tài khoản ngân hàng active.
   - Có bàn và bảng giá (`price_lists`) tương ứng loại bàn.
   - Mở invoice cho bàn và thêm order detail nếu có.
   - Mở màn thanh toán, chọn voucher hợp lệ nếu cần, tải QR và xác nhận hoàn tất.

### 4.4. Lưu ý vận hành và bảo mật khi triển khai

| Nội dung | Yêu cầu triển khai |
| --- | --- |
| Bí mật truy cập | Không commit mật khẩu database, Cloudinary secret hoặc tài khoản quản trị Keycloak; cấp qua biến môi trường/secret manager. |
| Keycloak admin | `KeycloakConfig.java` hiện đặt cứng URL và credential quản trị `admin`; phải chuyển thành cấu hình bảo mật trước khi triển khai ngoài môi trường học tập. |
| HTTP cleartext | Manifest Android hiện bật `android:usesCleartextTraffic="true"` để gọi HTTP; production phải dùng HTTPS và vô hiệu hóa cleartext nếu không có yêu cầu đặc biệt. |
| Ghi log mạng | `HttpLoggingInterceptor.Level.BODY` có thể ghi token và payload thanh toán; chỉ bật chi tiết ở môi trường phát triển. |
| QR ngoài hệ thống | Server cần outbound HTTPS tới VietQR/Cloudinary; cần xử lý timeout, lỗi dịch vụ và không xác nhận `PAID` chỉ dựa vào việc QR đã hiển thị. |
| Tính nhất quán dữ liệu | Chốt hóa đơn và sử dụng voucher nên nằm trong transaction có kiểm tra đồng thời số lượng voucher để tránh áp mã vượt số lượng. |

### 4.5. Lưu ý hiện trạng cần xử lý trước khi nghiệm thu

| Mức độ | Vấn đề đối chiếu từ code hiện tại | Ảnh hưởng | Hướng xử lý đề nghị |
| --- | --- | --- | --- |
| Cao | `VoucherResponse` backend không có `id`, trong khi `VoucherDto`/UI Android cần `id` để sửa, xóa và gửi `voucherId` khi thanh toán. | Android ánh xạ ID thiếu thành `0`; thao tác voucher hoặc áp voucher vào invoice không xác định đúng bản ghi. | Thêm `id` vào DTO/mapper response backend và kiểm thử CRUD + thanh toán. |
| Cao | `CreateVoucherFragment` gửi loại giảm cố định là `AMOUNT`, nhưng backend chỉ chấp nhận `CASH`. | Không tạo được voucher giảm tiền cố định từ app. | Dùng thống nhất enum `CASH`/`PERCENTAGE` ở mobile và backend. |
| Cao | Backend khai báo validate là `GET` với query `totalBillAmount`; `VoucherApiService` khai báo `POST` với body và màn thanh toán chỉ tải danh sách active. | Việc lọc voucher theo số tiền không chạy đúng contract qua mobile. | Đổi Retrofit sang `@GET` + `@Query`, sau đó gọi validate khi đã có tổng hóa đơn. |
| Cao | `InvoicePaymentFragment` tải QR trước khi gửi `PUT /invoices`; `VietQRService` lấy `invoice.totalAmount` đang lưu, chưa nhận voucher vừa chọn ở UI. | QR có thể yêu cầu chuyển khoản số tiền khác tổng cuối sau voucher. | Tạo/chốt bản tính tiền có voucher trước khi sinh QR, hoặc cung cấp endpoint preview/payment intent nguyên tử. |
| Cao | `InvoiceServiceImpl.updateInvoice()` gắn voucher theo ID nhưng chưa kiểm tra `deleted`, `status`, thời gian hiệu lực, `quantity`, `minimumAmount` và chưa giảm số lượng. | Client có thể áp voucher không hợp lệ hoặc dùng quá số lượng. | Tạo hàm eligibility dùng trong transaction chốt hóa đơn và cập nhật quantity. |
| Trung bình | Mobile tính phần trăm trên `subTotal` và không áp `maximumValue`; backend tính trên `subTotal + taxAmount` và có trần phần trăm. | Tổng hiển thị trên app có thể lệch tổng backend. | Chỉ hiển thị số tiền do backend preview trả về, hoặc dùng chung quy tắc tính. |
| Trung bình | `VoucherServiceImpl.updateVoucher()` sửa entity nhưng không gọi `save()` và không khai báo transaction. | Thay đổi voucher có thể không được ghi xuống database. | Bổ sung `@Transactional` và lưu entity, kèm test cập nhật. |
| Trung bình | Danh sách/validate voucher chưa lọc đồng bộ `deleted`, `startDate`, `quantity`; validate cũng không kiểm tra hết hạn. | Voucher không còn khả dụng vẫn có thể xuất hiện hoặc được chọn. | Dùng một truy vấn/quy tắc eligibility chung cho cả hiển thị và chốt. |
| Trung bình | `VietQRService` tìm bank bằng `findByBankStatus(true)` thay vì hàm có điều kiện `deleted = false`. | Bank đã xóa mềm nhưng còn trạng thái không nhất quán có thể được dùng tạo QR. | Sử dụng `findByBankStatusAndDeletedFalse(true)` và ràng buộc duy nhất bank active. |
| Trung bình | Entity/schema đặt unique cho `bank_bin`, trong khi BIN nhận diện ngân hàng, không nhận diện số tài khoản. | Không lưu được hai tài khoản thuộc cùng một ngân hàng. | Chuyển unique sang số tài khoản hoặc cặp khóa theo quy tắc nghiệp vụ. |
| Trung bình | `POST /invoices/{id}` (`confirmInvoice`) chỉ đặt `PAID`, không tính tiền và không trả bàn về `AVAILABLE`. | Gọi nhầm endpoint có thể tạo hóa đơn đã trả nhưng dữ liệu vận hành sai. | Bỏ endpoint rút gọn hoặc ủy quyền toàn bộ xử lý sang luồng chốt duy nhất. |
| Thấp | `BankController` khai báo `GET /{bankId}` nhưng tham số hàm dùng `@RequestParam` thay cho `@PathVariable`. | API lấy chi tiết bank không bind đúng theo route. | Đổi sang `@PathVariable int bankId` và thêm controller test. |
| Thấp | QR/chuyển khoản trên app gửi `paymentMethod = CREDIT_CARD`. | Tên phương thức không thể hiện rõ chuyển khoản QR khi báo cáo hoặc thống kê. | Bổ sung enum `BANK_TRANSFER`/`VIETQR` hoặc chuẩn hóa tên hiển thị nghiệp vụ. |

### 4.6. Checklist kiểm tra sau cài đặt

| Mã kiểm tra | Kịch bản | Kết quả cần xác nhận |
| --- | --- | --- |
| `BANK-T01` | Tạo bank mới rồi kích hoạt | Tài khoản mới tạo inactive; khi kích hoạt, chỉ bank được chọn active. |
| `BANK-T02` | Xóa bank active rồi yêu cầu QR | Bank không còn hiển thị và hệ thống từ chối QR khi không còn tài khoản active hợp lệ. |
| `VOU-T01` | Tạo voucher `CASH` và `PERCENTAGE` | Response trả được ID; code sinh đúng loại; app hiển thị và thao tác lại được. |
| `VOU-T02` | Chọn voucher hết hạn/hết quantity/không đủ minimum amount | Backend từ chối áp mã khi chốt. |
| `PAY-T01` | Mở bàn và xem trước thanh toán | Invoice `UNPAID`, bàn `RESERVED`; tiền bàn, sản phẩm và VAT được tính. |
| `PAY-T02` | Thanh toán có voucher qua VietQR | Số tiền QR trùng `totalAmount` đã áp voucher; invoice thành `PAID`, bàn `AVAILABLE`. |
| `PAY-T03` | Thanh toán lại invoice đã `PAID` | Backend từ chối thao tác chốt lần hai. |
| `SEC-T01` | Gọi bank/voucher/invoice không có JWT | Backend trả lỗi xác thực; request sau login có Bearer token được xử lý. |

