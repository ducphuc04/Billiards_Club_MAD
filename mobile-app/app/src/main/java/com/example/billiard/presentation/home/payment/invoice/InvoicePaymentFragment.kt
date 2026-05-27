package com.example.billiard.presentation.home.payment.invoice

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.billiard.R
import com.example.billiard.core.base.BaseFragment
import com.example.billiard.core.ext.showConfirmDialog
import com.example.billiard.core.network.Resource
import com.example.billiard.core.utils.LoadingUtils
import com.example.billiard.databinding.FragmentInvoicePaymentBinding
import com.example.billiard.domain.model.Invoice
import com.example.billiard.domain.model.UpdateInvoiceParam
import com.google.gson.Gson
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Màn hiển thị QR chuyển khoản và xác nhận hoàn tất thanh toán.
 *
 * QR hiện được yêu cầu trước khi gọi API chốt hóa đơn; do đó cần lưu ý số tiền
 * QR có thể chưa phản ánh voucher vừa chọn cho tới khi quy trình backend được đồng nhất.
 */
@AndroidEntryPoint
class InvoicePaymentFragment : BaseFragment<FragmentInvoicePaymentBinding>(FragmentInvoicePaymentBinding::inflate) {

    private val viewModel: InVoicePaymentViewModel by viewModels()

    private var currentInvoice: Invoice? = null
    private var finalTotal: Float = 0.0F
    private var appliedVoucherId: Long = -1L
    private var bankId: Int = -1

    /** Đọc dữ liệu xem trước, hiển thị số tiền và tải QR theo id hóa đơn. */
    override fun setupViews() {
        val invoiceJson = arguments?.getString("INVOICE_JSON")
        finalTotal = arguments?.getFloat("FINAL_TOTAL") ?: 0.0F
        appliedVoucherId = arguments?.getLong("VOUCHER_ID") ?: -1L
        bankId = arguments?.getInt("BANK_ID") ?: -1

        if (!invoiceJson.isNullOrEmpty()) {
            currentInvoice = Gson().fromJson(invoiceJson, Invoice::class.java)

            bindRealData()

            // bankId chỉ kiểm tra rằng đã có cấu hình active; API QR nhận invoice.id.
            if (bankId != -1) {
                viewModel.loadQrCode(currentInvoice!!.id)
            } else {
                Toast.makeText(requireContext(), "Lỗi: Không tìm thấy ID Ngân hàng", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "Lỗi tải dữ liệu hóa đơn", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }

        setupClickListeners()
    }

    /** Yêu cầu xác nhận khi người dùng thoát trước khi đánh dấu hóa đơn đã trả tiền. */
    private fun confirmExitPayment() {
        showConfirmDialog(
            title = "Hủy thanh toán?",
            message = "Giao dịch chưa hoàn tất, bạn có chắc chắn muốn quay lại không?",
            confirmButtonText = "Thoát",
            cancelButtonText = "Ở lại"
        ) {
            findNavController().popBackStack()
        }
    }

    /** Gửi request chốt hóa đơn khi nhân viên xác nhận khách đã thanh toán. */
    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
           confirmExitPayment()
        }


        binding.btnConfirmFinish.setOnClickListener {
            currentInvoice?.let { invoice ->
                val vId: Int? = if (appliedVoucherId != -1L) appliedVoucherId.toInt() else null

                // Backend sử dụng id/voucher/paymentMethod và tự tính lại tiền khi chốt.
                val param = UpdateInvoiceParam(
                    id = invoice.id,
                    startTime = parseIsoDate(invoice.startTime),
                    endTime = Date(),
                    status = "PAID",
                    paymentMethod = "CREDIT_CARD",
                    serviceAmount = invoice.serviceAmount ?: 0.0,
                    productAmount = invoice.productAmount ?: 0.0,
                    taxAmount = invoice.taxAmount,
                    totalAmount = finalTotal.toDouble(),
                    voucherId = vId,
                    employeeId = invoice.employeeId,
                    billiardTableId = invoice.billiardTableId
                )

                viewModel.completePayment(param)
            }
        }
    }

    /** Gắn dữ liệu hóa đơn xem trước vào phần thông tin chuyển khoản. */
    private fun bindRealData() {
        currentInvoice?.let { invoice ->
            binding.tvInvoiceId.text = "#INV-${invoice.id}"

            binding.tvTotalAmount.text = "%,d VND".format(finalTotal.toLong()).replace(',', '.')

            val currentTime = SimpleDateFormat("HH:mm dd/MM/yyyy", Locale.getDefault()).format(Date())
            binding.tvTimestamp.text = "Thời gian lập: $currentTime"
        }
    }

    /** Quan sát kết quả tải QR và thao tác chốt hóa đơn. */
    override fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {

                launch {
                    viewModel.qrState.collect { state ->
                        when (state) {
                            is Resource.Loading -> {
                                Log.d("InvoicePayment", "Đang tải mã QR...")
                                LoadingUtils.show(requireContext())
                            }
                            is Resource.Success -> {
                                LoadingUtils.hide()
                                val vietQrData = state.data

                                // Glide tải URL ảnh do Cloudinary trả về thông qua backend.
                                Glide.with(requireContext())
                                    .load(vietQrData.qrImageUrl)
                                    .placeholder(R.drawable.ic_launcher_background)
                                    .error(R.drawable.ic_launcher_foreground)
                                    .into(binding.imgQR)

                                Log.d("InvoicePayment", "Load QR thành công: ${vietQrData.qrImageUrl}")
                            }
                            is Resource.Error -> {
                                LoadingUtils.hide()
                                Toast.makeText(requireContext(), "Không tải được mã QR: ${state.message}", Toast.LENGTH_SHORT).show()
                            }
                            null -> {}
                        }
                    }
                }

                launch {
                    viewModel.paymentState.collect { state ->
                        when (state) {
                            is Resource.Loading -> {
                                Log.d("InvoicePayment", "Đang xử lý thanh toán...")
                            }
                            is Resource.Success -> {
                                Toast.makeText(requireContext(), "Giao dịch thành công. Đã đóng bàn!", Toast.LENGTH_SHORT).show()
                                navigateToHomeAndClearStack()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), "Lỗi đóng bàn: ${state.message}", Toast.LENGTH_LONG).show()
                            }
                            null -> {}
                        }
                    }
                }
            }
        }
    }
    /** Quay về trang chủ và loại bỏ các màn thanh toán khỏi back stack. */
    private fun navigateToHomeAndClearStack() {
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.homeFragment, true)
            .build()

        findNavController().navigate(R.id.homeFragment, null, navOptions)
    }

    /** Chuyển chuỗi thời gian response thành kiểu Date của request mobile. */
    private fun parseIsoDate(dateString: String?): Date? {
        if (dateString.isNullOrEmpty()) return null
        return try {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            format.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }
}
