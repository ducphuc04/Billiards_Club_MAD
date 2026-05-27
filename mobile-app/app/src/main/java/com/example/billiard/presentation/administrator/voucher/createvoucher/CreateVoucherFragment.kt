package com.example.billiard.presentation.administrator.voucher.createvoucher

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.billiard.core.base.BaseFragment
import com.example.billiard.core.ext.showToast
import com.example.billiard.core.network.Resource
import com.example.billiard.core.utils.LoadingUtils
import com.example.billiard.databinding.FragmentCreateVoucherBinding
import com.example.billiard.domain.model.CreateVoucherParam
import com.example.billiard.domain.model.UpdateVoucherParam
import com.example.billiard.presentation.administrator.voucher.VoucherViewModel
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Form tạo hoặc chỉnh sửa voucher.
 *
 * Backend tự sinh code khi tạo và chỉ cho phép sửa trạng thái, thời hạn, số lượng
 * trong request cập nhật hiện tại.
 */
@AndroidEntryPoint
class CreateVoucherFragment : BaseFragment<FragmentCreateVoucherBinding>(FragmentCreateVoucherBinding::inflate) {

    private val viewModel: VoucherViewModel by viewModels()

    // Nếu không có id, màn hình hoạt động ở chế độ tạo mới.
    private val voucherId: Long by lazy {
        arguments?.getLong("VOUCHER_ID", -1L) ?: -1L
    }

    // Chuỗi LocalDateTime gửi lên backend theo định dạng JSON hiện có.
    private var startTimeIso: String = ""
    private var endTimeIso: String = ""

    // Format API dạng "2026-04-13T20:00:00"; format UI chỉ hiển thị ngày.
    private val sdfIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    private val sdfUi = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    /** Chuẩn bị form tạo mới hoặc tải voucher cần chỉnh sửa. */
    override fun setupViews() {
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        setupDropdown()
        setupDatePickers()

        if (voucherId == -1L) {
            setupUIForCreate()
        } else {
            viewModel.getVoucherById(voucherId)
        }
    }

    /** Quan sát chi tiết voucher và kết quả lưu/xóa. */
    override fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.voucherDetailState.collect { state ->
                        if (state is Resource.Success) {
                            val voucher = state.data
                            setupUIForEdit(voucher)
                        } else if (state is Resource.Error) {
                            Toast.makeText(requireContext(), "Lỗi tải voucher: ${state.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                launch {
                    viewModel.actionState.collect { state ->
                        when (state) {
                            is Resource.Loading -> {
                                LoadingUtils.show(requireContext())
                            }
                            is Resource.Success -> {
                                LoadingUtils.hide()
                                Toast.makeText(requireContext(), "Thao tác thành công!", Toast.LENGTH_SHORT).show()
                                viewModel.resetActionState()
                                findNavController().popBackStack()
                            }
                            is Resource.Error -> {
                                Toast.makeText(requireContext(), "Lỗi: ${state.message}", Toast.LENGTH_SHORT).show()
                                viewModel.resetActionState()
                            }
                            null -> {}
                        }
                    }
                }
            }
        }
    }

    /** Hiển thị các loại giảm giá cho form nhập. */
    private fun setupDropdown() {
        // Backend dùng CASH cho giảm cố định và PERCENTAGE cho giảm phần trăm.
        val discountTypes = arrayOf("Giảm cố định (VNĐ)", "Giảm theo phần trăm (%)")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, discountTypes)
        binding.actDiscountType.setAdapter(adapter)
        binding.actDiscountType.setText(discountTypes[0], false)
    }

    /** Thu thập ngày áp dụng và ngày hết hạn theo định dạng LocalDateTime của backend. */
    private fun setupDatePickers() {
        binding.edtStartTime.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Chọn ngày bắt đầu")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                binding.edtStartTime.setText(sdfUi.format(Date(selection)))

                // Voucher có hiệu lực từ đầu ngày được chọn.
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(selection))
                startTimeIso = "${dateStr}T00:00:00"
            }
            datePicker.show(childFragmentManager, "VoucherStartDatePicker")
        }

        binding.edtExpiry.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Chọn ngày hết hạn")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                binding.edtExpiry.setText(sdfUi.format(Date(selection)))

                // Voucher hết hạn ở cuối ngày được chọn.
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(selection))
                endTimeIso = "${dateStr}T23:59:59"
            }
            datePicker.show(childFragmentManager, "VoucherEndDatePicker")
        }
    }

    /** Thiết lập form tạo và gửi request tạo voucher khi dữ liệu hợp lệ. */
    private fun setupUIForCreate() {
        binding.tvHeaderTitle.text = "Tạo voucher mới"
        binding.btnPrimaryAction.text = "Tạo voucher"
        binding.btnDelete.visibility = View.GONE

        binding.edtCode.setText("")
        binding.edtValue.setText("")
        binding.edtMinOrder.setText("")
        binding.edtStartTime.setText("")
        binding.edtExpiry.setText("")
        binding.edtLimit.setText("")
        
        binding.switchActive.isChecked = true

        binding.btnPrimaryAction.setOnClickListener {
            val code = binding.edtCode.text.toString().trim()
            val valueStr = binding.edtValue.text.toString().trim()
            val minOrderStr = binding.edtMinOrder.text.toString().trim()
            val limitStr = binding.edtLimit.text.toString().trim()

            if (code.isEmpty() || valueStr.isEmpty() || minOrderStr.isEmpty() || limitStr.isEmpty() || startTimeIso.isEmpty() || endTimeIso.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng nhập đủ các thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // TODO: Giá trị giảm cố định hiện gửi AMOUNT, trong khi backend chỉ chấp nhận CASH.
            val type = if (binding.actDiscountType.text.toString().contains("%")) "PERCENTAGE" else "AMOUNT"

            val param = CreateVoucherParam(
                voucherType = type,
                value = valueStr.toDouble(),
                source = "MANUAL",
                status = if (binding.switchActive.isChecked) "ACTIVE" else "INACTIVE",
                startTime = startTimeIso,
                endTime = endTimeIso,
                quantity = limitStr.toInt(),
                minimumAmount = minOrderStr.toDouble(),
                maximumValue = null
            )

            viewModel.createVoucher(param)
        }
    }

    /** Điền dữ liệu hiện có và chỉ gửi các trường backend cho phép cập nhật. */
    private fun setupUIForEdit(voucher: com.example.billiard.domain.model.Voucher) {
        binding.tvHeaderTitle.text = "Chỉnh sửa voucher"
        binding.btnPrimaryAction.text = "Lưu thay đổi"
        binding.btnDelete.visibility = View.VISIBLE

        binding.edtCode.setText(voucher.code)
        binding.edtCode.isEnabled = false

        binding.edtValue.setText(voucher.value.toInt().toString())
        binding.edtValue.isEnabled = false

        binding.edtMinOrder.setText(voucher.minimumAmount.toInt().toString())
        binding.edtMinOrder.isEnabled = false

        binding.edtLimit.setText(voucher.quantity.toString())

        try {
            val dateStart = sdfIso.parse(voucher.startTime)
            if (dateStart != null) binding.edtStartTime.setText(sdfUi.format(dateStart))
            
            val dateEnd = sdfIso.parse(voucher.endTime)
            if (dateEnd != null) binding.edtExpiry.setText(sdfUi.format(dateEnd))
        } catch (e: Exception) {
            // Giữ phần ngày để form vẫn đọc được response không đúng định dạng mong đợi.
            binding.edtStartTime.setText(voucher.startTime.take(10)) 
            binding.edtExpiry.setText(voucher.endTime.take(10))
        }
        
        startTimeIso = voucher.startTime
        endTimeIso = voucher.endTime

        val typeText = if (voucher.voucherType == "PERCENTAGE") "Giảm theo phần trăm (%)" else "Giảm cố định (VNĐ)"
        binding.actDiscountType.setText(typeText, false)
        binding.tilDiscountType.isEnabled = false

        binding.switchActive.isChecked = voucher.status.equals("ACTIVE", ignoreCase = true)

        binding.btnPrimaryAction.setOnClickListener {
            // UpdateVoucherRequest chỉ gửi trạng thái, thời gian và số lượng.
            val newQuantityStr = binding.edtLimit.text.toString().trim()
            if (newQuantityStr.isEmpty()) return@setOnClickListener

            val param = UpdateVoucherParam(
                id = voucher.id,
                status = if (binding.switchActive.isChecked) "ACTIVE" else "INACTIVE",
                startTime = startTimeIso,
                endTime = endTimeIso,
                quantity = newQuantityStr.toInt()
            )
            viewModel.updateVoucher(param)
        }

        binding.btnDelete.setOnClickListener {
            viewModel.deleteVoucher(voucher.id)
        }
    }
}
