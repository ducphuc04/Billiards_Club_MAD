package com.example.billiard.presentation.administrator.voucher

import android.os.Bundle
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.billiard.R
import com.example.billiard.core.base.BaseFragment
import com.example.billiard.core.ext.showConfirmDialog
import com.example.billiard.core.network.Resource
import com.example.billiard.core.utils.LoadingUtils
import com.example.billiard.databinding.FragmentVoucherBinding
import com.example.billiard.domain.model.TableCategoryUIModel
import com.example.billiard.domain.model.Voucher
import com.example.billiard.presentation.adapter.TableCategoryAdapter
import com.example.billiard.presentation.adapter.VoucherAdapter
import com.example.billiard.presentation.adapter.VoucherDeleteAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/** Màn quản trị danh sách voucher, tìm kiếm và thao tác xóa mềm. */
@AndroidEntryPoint
class VoucherFragment : BaseFragment<FragmentVoucherBinding>(FragmentVoucherBinding::inflate) {

    private val viewModel: VoucherViewModel by viewModels()

    private lateinit var categoryAdapter: TableCategoryAdapter
    private lateinit var voucherAdapter: VoucherDeleteAdapter

    private var allVouchers = listOf<Voucher>()

    // Trạng thái lọc cục bộ trên danh sách voucher backend đã trả về.
    private var currentFilterId = "ALL"
    private var currentSearchQuery = ""

    /** Khởi tạo bộ lọc, điều hướng tạo voucher và tải danh sách active. */
    override fun setupViews() {
        binding.btnBack.setOnClickListener { findNavController().popBackStack() }

        binding.fabAddVoucher.setOnClickListener {
            findNavController().navigate(R.id.action_voucherFragment_to_createVoucherFragment)
        }

        binding.edtSearch.doOnTextChanged { text, _, _, _ ->
            searchVouchers(text.toString())
        }

        setupRecyclerViews()
        
        viewModel.loadActiveVouchers()
    }

    /** Quan sát danh sách voucher từ ViewModel và áp dụng bộ lọc giao diện. */
    override fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.vouchersState.collect { state ->
                        when (state) {
                            is Resource.Loading -> {
                                LoadingUtils.show(requireContext())
                            }
                            is Resource.Success -> {
                                LoadingUtils.hide()
                                allVouchers = state.data
                                updateCategories()
                                applyFilters()
                            }
                            is Resource.Error -> {
                                LoadingUtils.hide()
                                Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                            }
                            null -> {}
                        }
                    }
                }
            }
        }
    }

    /** Cấu hình danh mục lọc và adapter thao tác voucher. */
    private fun setupRecyclerViews() {
        categoryAdapter = TableCategoryAdapter { selectedCategory ->
            filterByCategory(selectedCategory.id)
        }
        binding.rvCategories.apply {
            adapter = categoryAdapter
            itemAnimator = null
        }

        voucherAdapter = VoucherDeleteAdapter(
            onVoucherClick = { selectedVoucher ->
                // Danh sách quản trị hiện chưa điều hướng chi tiết khi nhấn vào item.
            },
            onDeleteClick = { voucherToDelete ->
                showConfirmDialog(
                    title = "Xác nhận xóa",
                    message = "Bạn có chắc chắn muốn xóa Voucher này?",

                    onConfirm = {
                        viewModel.deleteVoucher(voucherToDelete.id)
                    }
                )
            }
        )
        binding.rvVouchers.apply {
            adapter = voucherAdapter
        }
    }

    /** Cập nhật số lượng voucher theo trạng thái để hiển thị trên tab lọc. */
    private fun updateCategories() {
        // Status ACTIVE coi như Đang hoạt động, khác ACTIVE coi như Bị khóa hoặc Hết hạn
        val activeCount = allVouchers.count { it.status.equals("ACTIVE", ignoreCase = true) }
        val expiredCount = allVouchers.count { !it.status.equals("ACTIVE", ignoreCase = true) }

        val categories = listOf(
            TableCategoryUIModel(id = "ALL", name = "Tất cả (${allVouchers.size})"),
            TableCategoryUIModel(id = "ACTIVE", name = "Đang hoạt động ($activeCount)"),
            TableCategoryUIModel(id = "EXPIRED", name = "Hết hạn ($expiredCount)")
        )
        categoryAdapter.submitList(categories)
    }

    /** Lưu tab đang chọn và lọc lại danh sách tại client. */
    private fun filterByCategory(categoryId: String) {
        currentFilterId = categoryId
        applyFilters()
    }

    /** Lưu từ khóa tìm kiếm code và lọc lại danh sách tại client. */
    private fun searchVouchers(query: String) {
        currentSearchQuery = query.trim()
        applyFilters()
    }

    /** Kết hợp bộ lọc trạng thái và từ khóa code trước khi submit adapter. */
    private fun applyFilters() {
        var filteredList = allVouchers

        if (currentFilterId != "ALL") {
            val isActiveTab = currentFilterId == "ACTIVE"
            filteredList = filteredList.filter { 
                val isItemActive = it.status.equals("ACTIVE", ignoreCase = true)
                isItemActive == isActiveTab
            }
        }

        if (currentSearchQuery.isNotEmpty()) {
            filteredList = filteredList.filter { voucher ->
                voucher.code.contains(currentSearchQuery, ignoreCase = true)
            }
        }

        voucherAdapter.submitList(filteredList)
    }
}
