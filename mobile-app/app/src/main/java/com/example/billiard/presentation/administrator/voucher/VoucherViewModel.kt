package com.example.billiard.presentation.administrator.voucher

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.billiard.core.network.Resource
import com.example.billiard.domain.model.CreateVoucherParam
import com.example.billiard.domain.model.UpdateVoucherParam
import com.example.billiard.domain.model.Voucher
import com.example.billiard.domain.usecase.voucher.CreateVoucherUseCase
import com.example.billiard.domain.usecase.voucher.DeleteVoucherUseCase
import com.example.billiard.domain.usecase.voucher.GetActiveVouchersUseCase
import com.example.billiard.domain.usecase.voucher.GetVoucherByIdUseCase
import com.example.billiard.domain.usecase.voucher.UpdateVoucherUseCase
import com.example.billiard.domain.usecase.voucher.ValidateVouchersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Điều phối trạng thái CRUD voucher và danh sách voucher dành cho bước thanh toán. */
@HiltViewModel
class VoucherViewModel @Inject constructor(
    private val getActiveVouchersUseCase: GetActiveVouchersUseCase,
    private val getVoucherByIdUseCase: GetVoucherByIdUseCase,
    private val createVoucherUseCase: CreateVoucherUseCase,
    private val updateVoucherUseCase: UpdateVoucherUseCase,
    private val validateVouchersUseCase: ValidateVouchersUseCase,
    private val deleteVoucherUseCase: DeleteVoucherUseCase
) : ViewModel() {

    // Danh sách voucher đang hiển thị hoặc kết quả lọc theo tổng hóa đơn.
    private val _vouchersState = MutableStateFlow<Resource<List<Voucher>>?>(null)
    val vouchersState: StateFlow<Resource<List<Voucher>>?> = _vouchersState.asStateFlow()

    // Chi tiết voucher phục vụ form chỉnh sửa.
    private val _voucherDetailState = MutableStateFlow<Resource<Voucher>?>(null)
    val voucherDetailState: StateFlow<Resource<Voucher>?> = _voucherDetailState.asStateFlow()

    // Trạng thái thao tác tạo, sửa hoặc xóa để giao diện thông báo kết quả.
    private val _actionState = MutableStateFlow<Resource<Any>?>(null)
    val actionState: StateFlow<Resource<Any>?> = _actionState.asStateFlow()

    init {
        loadActiveVouchers()
    }

    /** Tải voucher active còn khả dụng từ backend. */
    fun loadActiveVouchers() {
        viewModelScope.launch {
            getActiveVouchersUseCase().collect { result ->
                _vouchersState.value = result
            }
        }
    }

    /** Tải chi tiết một voucher cho màn chỉnh sửa. */
    fun getVoucherById(id: Long) {
        viewModelScope.launch {
            getVoucherByIdUseCase(id).collect { result ->
                _voucherDetailState.value = result
            }
        }
    }

    /** Tạo voucher và làm mới danh sách khi thành công. */
    fun createVoucher(param: CreateVoucherParam) {
        viewModelScope.launch {
            createVoucherUseCase(param).collect { result ->
                _actionState.value = result
                if (result is Resource.Success) {
                    loadActiveVouchers()
                }
            }
        }
    }

    /** Cập nhật voucher và làm mới danh sách khi thành công. */
    fun updateVoucher(param: UpdateVoucherParam) {
        viewModelScope.launch {
            updateVoucherUseCase(param).collect { result ->
                _actionState.value = result
                if (result is Resource.Success) {
                    loadActiveVouchers()
                }
            }
        }
    }

    /** Xóa mềm voucher và làm mới danh sách khi thành công. */
    fun deleteVoucher(id: Long) {
        viewModelScope.launch {
            deleteVoucherUseCase(id).collect { result ->
                _actionState.value = result
                if (result is Resource.Success) {
                    loadActiveVouchers()
                }
            }
        }
    }

    /** Lọc voucher theo tổng hóa đơn khi contract API validate đã được đồng nhất. */
    fun validateVouchers(totalBillAmount: Double) {
        viewModelScope.launch {
            validateVouchersUseCase(totalBillAmount).collect { result ->
                _vouchersState.value = result
            }
        }
    }

    /** Xóa trạng thái action đã xử lý khỏi luồng quan sát của UI. */
    fun resetActionState() {
        _actionState.value = null
    }
}
