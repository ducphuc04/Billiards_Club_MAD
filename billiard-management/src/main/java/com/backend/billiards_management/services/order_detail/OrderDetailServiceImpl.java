package com.backend.billiards_management.services.order_detail;

import com.backend.billiards_management.dtos.request.order_detail.OrderDetailReq;
import com.backend.billiards_management.dtos.request.order_detail.UpdateOrderDetailReq;
import com.backend.billiards_management.dtos.response.order_detail.OrderDetailRes;
import com.backend.billiards_management.dtos.response.order_detail.TopProductRes;
import com.backend.billiards_management.entities.invoice.Invoice;
import com.backend.billiards_management.entities.order_detail.OrderDetail;
import com.backend.billiards_management.entities.product.Product;
import com.backend.billiards_management.entities.product_category.enums.ProductCategoryType;
import com.backend.billiards_management.exceptions.AppException;
import com.backend.billiards_management.exceptions.ErrorCode;
import com.backend.billiards_management.repositories.InvoiceRepository;
import com.backend.billiards_management.repositories.OrderDetailRepository;
import com.backend.billiards_management.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderDetailServiceImpl implements OrderDetailService {

    private final OrderDetailRepository orderDetailRepository;
    private final InvoiceRepository invoiceRepository;
    private final ProductRepository productRepository;

//    @Override
//    @Transactional
//    public OrderDetailRes addOrderDetail(OrderDetailReq req) {
//        // Validate invoice
//        Invoice invoice = invoiceRepository.findById(req.getInvoiceId())
//                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
//                        "Cannot find invoice with id: " + req.getInvoiceId()));
//        if (invoice.isDeleted()) {
//            throw new AppException(ErrorCode.NOT_FOUND,
//                    "Invoice with id " + req.getInvoiceId() + " has been deleted");
//        }
//
//        // Validate product
//        Product product = productRepository.findByIdAndDeletedFalse(req.getProductId())
//                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
//                        "Cannot find product with id: " + req.getProductId()));
//
//        int quantity = (req.getQuantity() == null || req.getQuantity() < 1) ? 1 : req.getQuantity();
//
//        // Determine price
//        BigDecimal price = product.getSellingPrice();
//        if (price == null) {
//            throw new AppException(ErrorCode.BAD_REQUEST, "Product price is not set");
//        }
//
//        // RENTAL vs RETAIL handling
//        ProductCategoryType type = product.getProductCategory() != null
//                ? product.getProductCategory().getType()
//                : ProductCategoryType.RETAIL;
//
//        LocalDateTime startTime = null;
//        if (type == ProductCategoryType.RENTAL) {
//            startTime = LocalDateTime.now();
//        } else {
//            // For RETAIL products, check and decrease stock
//            Integer currentStock = product.getStock();
//            if (currentStock == null) currentStock = 0;
//            if (currentStock < quantity) {
//                throw new AppException(ErrorCode.BAD_REQUEST,
//                        "Not enough stock for product id " + req.getProductId() + ". Available: " + currentStock);
//            }
//            product.setStock(currentStock - quantity);
//            productRepository.save(product);
//        }
//
//        OrderDetail detail = OrderDetail.builder()
//                .invoice(invoice)
//                .product(product)
//                .price(price)
//                .quantity(quantity)
//                .note(req.getNote())
//                .startTime(startTime)
//                .build();
//
//        OrderDetail saved = orderDetailRepository.save(detail);
//        return toRes(saved);
//    }
//
//    @Override
//    @Transactional
//    public OrderDetailRes updateOrderDetail(UpdateOrderDetailReq req) {
//        OrderDetail detail = orderDetailRepository.findById(req.getId())
//                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
//                        "Cannot find order detail with id: " + req.getId()));
//
//        if (detail.isDeleted()) {
//            throw new AppException(ErrorCode.NOT_FOUND,
//                    "Order detail with id " + req.getId() + " has been deleted");
//        }
//
//        Product product = detail.getProduct();
//        ProductCategoryType type = product.getProductCategory() != null
//                ? product.getProductCategory().getType()
//                : ProductCategoryType.RETAIL;
//
//        // Update quantity with stock adjustment for RETAIL
//        if (req.getQuantity() != null) {
//            if (req.getQuantity() < 1) {
//                throw new AppException(ErrorCode.BAD_REQUEST, "Quantity must be at least 1");
//            }
//
//            int oldQty = detail.getQuantity() == null ? 1 : detail.getQuantity();
//            int newQty = req.getQuantity();
//            int delta = newQty - oldQty;
//
//            if (type == ProductCategoryType.RETAIL && delta != 0) {
//                Integer currentStock = product.getStock();
//                if (currentStock == null) currentStock = 0;
//
//                if (delta > 0) {
//                    // Need more items -> decrease stock
//                    if (currentStock < delta) {
//                        throw new AppException(ErrorCode.BAD_REQUEST,
//                                "Not enough stock to increase quantity. Need: " + delta + ", available: " + currentStock);
//                    }
//                    product.setStock(currentStock - delta);
//                } else {
//                    // Returning items -> increase stock
//                    product.setStock(currentStock + Math.abs(delta));
//                }
//                productRepository.save(product);
//            }
//            detail.setQuantity(newQty);
//        }
//
//        if (req.getNote() != null) {
//            detail.setNote(req.getNote());
//        }
//
//        OrderDetail saved = orderDetailRepository.save(detail);
//        return toRes(saved);
//    }
    @Override
    @Transactional
    public OrderDetailRes addOrderDetail(OrderDetailReq req) {

        // 1. Validate invoice
        Invoice invoice = invoiceRepository.findById(req.getInvoiceId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find invoice with id: " + req.getInvoiceId()));

        if (invoice.isDeleted()) {
            throw new AppException(ErrorCode.NOT_FOUND,
                    "Invoice has been deleted");
        }

        // 2. Validate product
        Product product = productRepository.findByIdAndDeletedFalse(req.getProductId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find product with id: " + req.getProductId()));

        int quantity = (req.getQuantity() == null || req.getQuantity() < 1) ? 1 : req.getQuantity();

        BigDecimal price = product.getSellingPrice();
        if (price == null) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Product price is not set");
        }

        ProductCategoryType type = product.getProductCategory() != null
                ? product.getProductCategory().getType()
                : ProductCategoryType.RETAIL;

        // 3. Check existing
        Optional<OrderDetail> existingOpt =
                orderDetailRepository.findByInvoiceIdAndProductId(req.getInvoiceId(), req.getProductId());

        if (existingOpt.isPresent()) {
            OrderDetail existing = existingOpt.get();

            int oldQty = existing.getQuantity() == null ? 1 : existing.getQuantity();
            int newQty = oldQty + quantity;

            if (type == ProductCategoryType.RETAIL) {
                adjustStock(product, quantity); // chỉ trừ phần thêm
            }

            existing.setQuantity(newQty);

            return toRes(orderDetailRepository.save(existing));
        }

        // 4. Create mới
        LocalDateTime startTime = null;

        if (type == ProductCategoryType.RENTAL) {
            startTime = LocalDateTime.now();
        } else {
            adjustStock(product, quantity);
        }

        OrderDetail detail = OrderDetail.builder()
                .invoice(invoice)
                .product(product)
                .price(price)
                .quantity(quantity)
                .note(req.getNote())
                .startTime(startTime)
                .build();

        return toRes(orderDetailRepository.save(detail));
    }

    @Override
    @Transactional
    public OrderDetailRes updateOrderDetail(UpdateOrderDetailReq req) {

        OrderDetail detail = orderDetailRepository.findById(req.getId())
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find order detail with id: " + req.getId()));

        if (detail.isDeleted()) {
            throw new AppException(ErrorCode.NOT_FOUND,
                    "Order detail has been deleted");
        }

        Product product = detail.getProduct();

        ProductCategoryType type = product.getProductCategory() != null
                ? product.getProductCategory().getType()
                : ProductCategoryType.RETAIL;

        // 1. Update quantity
        if (req.getQuantity() != null) {

            if (req.getQuantity() < 1) {
                throw new AppException(ErrorCode.BAD_REQUEST, "Quantity must be at least 1");
            }

            int oldQty = detail.getQuantity() == null ? 1 : detail.getQuantity();
            int newQty = req.getQuantity();
            int delta = newQty - oldQty;

            if (type == ProductCategoryType.RETAIL && delta != 0) {
                adjustStock(product, delta);
            }

            detail.setQuantity(newQty);
        }

        // 2. Update note
        if (req.getNote() != null) {
            detail.setNote(req.getNote());
        }

        return toRes(orderDetailRepository.save(detail));
    }

    @Override
    @Transactional
    public void deleteOrderDetail(int id) {
        OrderDetail detail = orderDetailRepository.findById(id)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_FOUND,
                        "Cannot find order detail with id: " + id));

        if (detail.isDeleted()) {
            return; // already deleted, idempotent
        }

        Product product = detail.getProduct();
        ProductCategoryType type = product.getProductCategory() != null
                ? product.getProductCategory().getType()
                : ProductCategoryType.RETAIL;

        // Restore stock for RETAIL items
        if (type == ProductCategoryType.RETAIL) {
            Integer currentStock = product.getStock();
            if (currentStock == null) currentStock = 0;
            int qty = detail.getQuantity() == null ? 0 : detail.getQuantity();
            product.setStock(currentStock + qty);
            productRepository.save(product);
        }

        detail.setDeleted(true);
        orderDetailRepository.save(detail);
    }

    // Mapping helper
    private OrderDetailRes toRes(OrderDetail d) {
        ProductCategoryType type = d.getProduct() != null && d.getProduct().getProductCategory() != null
                ? d.getProduct().getProductCategory().getType()
                : null;

        return OrderDetailRes.builder()
                .id(d.getId())
                .invoiceId(d.getInvoice() != null ? d.getInvoice().getId() : null)
                .productId(d.getProduct() != null ? d.getProduct().getId() : null)
                .productName(d.getProduct() != null ? d.getProduct().getName() : null)
                .price(d.getPrice())
                .quantity(d.getQuantity())
                .note(d.getNote())
                .startTime(d.getStartTime())
                .endTime(d.getEndTime())
                .categoryType(type)
                .deleted(d.isDeleted())
                .build();
    }

    @Override
    public List<TopProductRes> getTopProductByRange(LocalDate startDate, LocalDate endDate) {

        if (startDate == null || endDate == null) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Start date and end date cannot be null");
        }

        if (startDate.isAfter(endDate)) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Start date cannot be after end date");
        }

        if (ChronoUnit.DAYS.between(startDate, endDate) > 30) {
            throw new AppException(ErrorCode.BAD_REQUEST, "Date range cannot exceed 30 days");
        }

        List<TopProductRes> topProductResList = orderDetailRepository.getOrderDetailsByRange(startDate, endDate.plusDays(1));

        if (topProductResList == null || topProductResList.isEmpty()) {
            return List.of();
        }

        BigDecimal totalRevenue = topProductResList.stream()
                .map(TopProductRes::getTotalRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        for (TopProductRes topProductRes : topProductResList) {
            BigDecimal percent = topProductRes.getTotalRevenue()
                    .divide(totalRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            topProductRes.setRevenuePercentage(percent);
        }

        return topProductResList;
    }

    private void adjustStock(Product product, int delta) {
        Integer currentStock = product.getStock();
        if (currentStock == null) currentStock = 0;

        if (delta > 0) {
            // cần thêm hàng → trừ stock
            if (currentStock < delta) {
                throw new AppException(ErrorCode.BAD_REQUEST,
                        "Not enough stock. Need: " + delta + ", available: " + currentStock);
            }
            product.setStock(currentStock - delta);
        } else if (delta < 0) {
            // trả hàng → cộng stock
            product.setStock(currentStock + Math.abs(delta));
        }

        productRepository.save(product);
    }
}
