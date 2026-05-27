package com.example.billiard.presentation.home.payment.invoice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.Invoice
import com.example.billiard.domain.model.UpdateInvoiceParam
import com.example.billiard.domain.model.VietQr
import com.example.billiard.domain.usecase.bank.GetVietQrUseCase
import com.example.billiard.domain.usecase.invoice.UpdateInvoiceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Điều phối bước hiển thị QR và gửi yêu cầu chốt hóa đơn sau khi khách thanh toán.
 */
@HiltViewModel
class InVoicePaymentViewModel @Inject constructor(
    private val updateInvoiceStatusUseCase: UpdateInvoiceUseCase,
    private val getVietQrUseCase: GetVietQrUseCase
) : ViewModel() {

    // Trạng thái ảnh QR gồm chuỗi QR và URL ảnh Cloudinary trả về từ backend.
    private val _qrState = MutableStateFlow<Resource<VietQr>?>(null)
    val qrState: StateFlow<Resource<VietQr>?> = _qrState.asStateFlow()

    // Trạng thái chốt hóa đơn, dùng để điều hướng khi bàn được đóng thành công.
    private val _paymentState = MutableStateFlow<Resource<Invoice>?>(null)
    val paymentState: StateFlow<Resource<Invoice>?> = _paymentState.asStateFlow()

    /**
     * Tải QR theo hóa đơn. Endpoint backend nhận invoiceId và tự chọn bank active.
     */
    fun loadQrCode(invoiceId: Int) {
        viewModelScope.launch {
            _qrState.value = Resource.Loading
            getVietQrUseCase(invoiceId).collect { result ->
                _qrState.value = result
            }
        }
    }

    /** Gửi lựa chọn voucher/phương thức thanh toán để backend chốt hóa đơn. */
    fun completePayment(param: UpdateInvoiceParam) {
        viewModelScope.launch {
            _paymentState.value = Resource.Loading
            updateInvoiceStatusUseCase(param).collect { result ->
                _paymentState.value = result
            }
        }
    }
}
