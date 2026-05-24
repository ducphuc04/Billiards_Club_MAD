-- ============================================================================
-- BILLIARDS MANAGEMENT SYSTEM - DATA IMPORT SCRIPT
-- Author: Data Expert
-- Description: Import sample data into empty tables
-- ============================================================================

-- Set proper sequence values for auto-increment columns
-- These will be adjusted based on existing data

-- ============================================================================
-- 1. EMPLOYEES TABLE - Insert additional employees
-- ============================================================================
INSERT INTO public.employees
  (created_at, deleted, updated_at, email, first_name, is_active, keycloak_id, last_name, phone_number, role, image_id)
VALUES
  -- Manager 1 (existing: id=1)
  -- Additional employees:
  (NOW(), false, NOW(), 'nam.tran@billiards.com', 'Trần Việt', true, 'b1f9a7c8-4e2f-4b1e-9d3a-5f6e8c2a1b4d', 'Nam', '0967123456', 'EMPLOYEE', NULL),
  (NOW(), false, NOW(), 'huong.nguyen@billiards.com', 'Nguyễn Thị', true, 'c3a2b8d7-5f6g-5c2f-0e4b-6g7f9d3b2c5e', 'Hương', '0912345678', 'EMPLOYEE', NULL),
  (NOW(), false, NOW(), 'duc.hoang@billiards.com', 'Hoàng Minh', true, 'd4b3c9e8-6g7h-6d3g-1f5c-7h8g0e4c3d6f', 'Đức', '0989654321', 'EMPLOYEE', NULL),
  (NOW(), false, NOW(), 'linh.pham@billiards.com', 'Phạm Tuyết', true, 'e5c4d0f9-7h8i-7e4h-2g6d-8i9h1f5d4e7g', 'Linh', '0901234567', 'MANAGER', NULL),
  (NOW(), false, NOW(), 'khanh.vo@billiards.com', 'Võ Tiến', true, 'f6d5e1g0-8i9j-8f5i-3h7e-9j0i2g6e5f8h', 'Khánh', '0975123456', 'EMPLOYEE', NULL);

-- ============================================================================
-- 2. PRICE LIST TABLE - Insert pricing for different table types and time slots
-- ============================================================================
INSERT INTO public.price_lists
  (created_at, deleted, updated_at, end_time, start_time, table_type, unit_price)
VALUES
  -- POOL table pricing
  (NOW(), false, NOW(), '12:00:00', '06:00:00', 'POOL', '50000.00'),
  -- Morning rate
  (NOW(), false, NOW(), '17:00:00', '12:00:01', 'POOL', '60000.00'),
  -- Afternoon rate
  (NOW(), false, NOW(), '23:59:59', '17:00:01', 'POOL', '80000.00'),
  -- Evening rate

  -- SNOOKER table pricing
  (NOW(), false, NOW(), '12:00:00', '06:00:00', 'SNOOKER', '70000.00'),
  (NOW(), false, NOW(), '17:00:00', '12:00:01', 'SNOOKER', '80000.00'),
  (NOW(), false, NOW(), '23:59:59', '17:00:01', 'SNOOKER', '100000.00'),

  -- CAROM table pricing
  (NOW(), false, NOW(), '12:00:00', '06:00:00', 'CAROM', '60000.00'),
  (NOW(), false, NOW(), '17:00:00', '12:00:01', 'CAROM', '75000.00'),
  (NOW(), false, NOW(), '23:59:59', '17:00:01', 'CAROM', '90000.00');

-- ============================================================================
-- 3. VOUCHERS TABLE - Insert promotional vouchers
-- ============================================================================
INSERT INTO public.vouchers
  (created_at, deleted, updated_at, end_date, maximum_amount, minimum_amount, quantity, source, start_date, status, type, value, voucher_code)
VALUES
  -- Cash discount vouchers
  (NOW(), false, NOW(), NOW() + INTERVAL
'90 days', 100000.00, 50000.00, 50, 'MANUAL', NOW
() - INTERVAL '7 days', 'ACTIVE', 'CASH', 50000.00, 'SUMMER50K'),
(NOW
(), false, NOW
(), NOW
() + INTERVAL '60 days', 150000.00, 100000.00, 30, 'MANUAL', NOW
() - INTERVAL '5 days', 'ACTIVE', 'CASH', 100000.00, 'HOLIDAY100K'),
(NOW
(), false, NOW
(), NOW
() + INTERVAL '30 days', 50000.00, 30000.00, 100, 'AI', NOW
() - INTERVAL '1 day', 'ACTIVE', 'CASH', 25000.00, 'WELCOME25K'),

-- Percentage discount vouchers
(NOW
(), false, NOW
(), NOW
() + INTERVAL '45 days', 200000.00, 100000.00, 25, 'MANUAL', NOW
() - INTERVAL '10 days', 'ACTIVE', 'PERCENTAGE', 15.00, 'LUCKY15PCT'),
(NOW
(), false, NOW
(), NOW
() + INTERVAL '20 days', 100000.00, 50000.00, 15, 'AI', NOW
() - INTERVAL '2 days', 'ACTIVE', 'PERCENTAGE', 10.00, 'FLASH10PCT'),
(NOW
(), false, NOW
(), NOW
() - INTERVAL '1 day', 250000.00, 150000.00, 5, 'MANUAL', NOW
() - INTERVAL '30 days', 'EXPIRED', 'PERCENTAGE', 20.00, 'SPRING20PCT'),
(NOW
(), false, NOW
(), NOW
() + INTERVAL '90 days', 300000.00, 200000.00, 40, 'MANUAL', NOW
() + INTERVAL '7 days', 'INACTIVE', 'PERCENTAGE', 12.00, 'NEWYEAR12PCT');

-- ============================================================================
-- 4. PURCHASE INVOICES TABLE - Insert purchase orders
-- ============================================================================
INSERT INTO public.purchase_invoices
  (created_at, deleted, updated_at, import_date, total_amount, employee_id)
VALUES
  (NOW(), false, NOW(), NOW() - INTERVAL
'10 days', 100000000.00, 1),
(NOW
(), false, NOW
(), NOW
() - INTERVAL '5 days', 75000000.00, 4),
(NOW
(), false, NOW
(), NOW
() - INTERVAL '2 days', 125000000.00, 1),
(NOW
(), false, NOW
(), NOW
() - INTERVAL '1 day', 50000000.00, 2),
(NOW
(), false, NOW
(), NOW
(), 200000000.00, 4);

-- ============================================================================
-- 5. PURCHASE DETAILS TABLE - Insert items for purchase invoices
-- ============================================================================
INSERT INTO public.purchase_details
  (created_at, deleted, updated_at, import_price, quantity, product_id, purchase_invoice_id)
VALUES
  -- Purchase Invoice 1 details
  (NOW(), false, NOW(), 1000000.00, 10, 1, 1),
  (NOW(), false, NOW(), 500000.00, 20, 2, 1),
  (NOW(), false, NOW(), 10000.00, 1000, 5, 1),

  -- Purchase Invoice 2 details
  (NOW(), false, NOW(), 10000.00, 500, 6, 2),
  (NOW(), false, NOW(), 500000.00, 10, 4, 2),
  (NOW(), false, NOW(), 500000.00, 15, 12, 2),

  -- Purchase Invoice 3 details
  (NOW(), false, NOW(), 2000000.00, 20, 3, 3),
  (NOW(), false, NOW(), 10000.00, 800, 7, 3),
  (NOW(), false, NOW(), 10000.00, 600, 8, 3),

  -- Purchase Invoice 4 details
  (NOW(), false, NOW(), 10000.00, 300, 9, 4),
  (NOW(), false, NOW(), 10000.00, 250, 10, 4),

  -- Purchase Invoice 5 details
  (NOW(), false, NOW(), 10000.00, 400, 11, 5),
  (NOW(), false, NOW(), 300000.00, 25, 13, 5);

-- ============================================================================
-- 6. INVOICES TABLE - Insert service/sales invoices
-- ============================================================================
INSERT INTO public.invoices
  (created_at, deleted, updated_at, end_time, payment_method, product_amount, service_amount, start_time, status, tax_amount, total_amount, billiard_table_id, employee_id, voucher_id)
VALUES
  -- Invoice 1: April 10, 2026 - Table 1 (POOL)
  (NOW(), false, NOW(), '2026-04-10 13:30:00', 'CASH', 75000.00, 200000.00, '2026-04-10 11:30:00', 'PAID', 27500.00, 302500.00, 1, 1, 1),

  -- Invoice 2: April 11, 2026 - Table 2 (POOL)
  (NOW(), false, NOW(), '2026-04-11 19:00:00', 'CREDIT_CARD', 150000.00, 320000.00, '2026-04-11 15:30:00', 'PAID', 47000.00, 517000.00, 2, 2, 4),

  -- Invoice 3: April 12, 2026 - Table 4 (SNOOKER)
  (NOW(), false, NOW(), '2026-04-12 16:45:00', 'CASH', 120000.00, 240000.00, '2026-04-12 14:00:00', 'PAID', 36000.00, 396000.00, 4, 1, 2),

  -- Invoice 4: April 13, 2026 - Table 8 (CAROM)
  (NOW(), false, NOW(), '2026-04-13 22:15:00', 'CASH', 95000.00, 360000.00, '2026-04-13 18:00:00', 'UNPAID', 45500.00, 500500.00, 8, 3, NULL),

  -- Invoice 5: April 14, 2026 - Table 5 (SNOOKER)
  (NOW(), false, NOW(), '2026-04-14 17:30:00', 'CREDIT_CARD', 200000.00, 280000.00, '2026-04-14 14:30:00', 'PAID', 48000.00, 528000.00, 5, 2, 5),

  -- Invoice 6: April 15, 2026 - Table 3 (POOL)
  (NOW(), false, NOW(), '2026-04-15 20:00:00', 'CASH', 85000.00, 240000.00, '2026-04-15 17:00:00', 'PAID', 32500.00, 357500.00, 3, 1, 3),

  -- Invoice 7: April 15, 2026 - Table 6 (SNOOKER)
  (NOW(), false, NOW(), '2026-04-15 21:30:00', 'CASH', 110000.00, 300000.00, '2026-04-15 19:00:00', 'UNPAID', 41000.00, 451000.00, 6, 5, NULL);

-- ============================================================================
-- 7. ORDER DETAILS TABLE - Insert product details for each invoice
-- ============================================================================
INSERT INTO public.order_details
  (created_at, deleted, updated_at, end_time, note, price, quantity, start_time, invoice_id, product_id)
VALUES
  -- Invoice 1 order details
  (NOW(), false, NOW(), '2026-04-10 13:30:00', 'Coca Cola 2 chai', 20000.00, 2, '2026-04-10 13:00:00', 1, 9),
  (NOW(), false, NOW(), '2026-04-10 13:30:00', 'Snack Oishi', 15000.00, 3, '2026-04-10 13:00:00', 1, 5),
  (NOW(), false, NOW(), '2026-04-10 13:30:00', 'Gậy rental - 2 giờ', 30000.00, 1, '2026-04-10 11:30:00', 1, 1),

  -- Invoice 2 order details
  (NOW(), false, NOW(), '2026-04-11 19:00:00', 'Pepsi', 20000.00, 3, '2026-04-11 18:30:00', 2, 10),
  (NOW(), false, NOW(), '2026-04-11 19:00:00', 'Sting Đỏ', 20000.00, 3, '2026-04-11 18:30:00', 2, 11),
  (NOW(), false, NOW(), '2026-04-11 19:00:00', 'Gậy WAY CUE', 30000.00, 2, '2026-04-11 15:30:00', 2, 2),

  -- Invoice 3 order details
  (NOW(), false, NOW(), '2026-04-12 16:45:00', 'Coca Cola và Sting', 40000.00, 2, '2026-04-12 16:30:00', 3, 9),
  (NOW(), false, NOW(), '2026-04-12 16:45:00', 'Gậy CUE TECH', 40000.00, 2, '2026-04-12 14:00:00', 3, 3),

  -- Invoice 4 order details
  (NOW(), false, NOW(), '2026-04-13 22:15:00', 'Snacks combo', 45000.00, 2, '2026-04-13 21:45:00', 4, 6),
  (NOW(), false, NOW(), '2026-04-13 22:15:00', 'Nước uống combo', 50000.00, 1, '2026-04-13 21:45:00', 4, 10),

  -- Invoice 5 order details
  (NOW(), false, NOW(), '2026-04-14 17:30:00', 'Công bộ', 100000.00, 2, '2026-04-14 14:30:00', 5, 1),
  (NOW(), false, NOW(), '2026-04-14 17:30:00', 'Nước', 100000.00, 5, '2026-04-14 17:00:00', 5, 9),

  -- Invoice 6 order details
  (NOW(), false, NOW(), '2026-04-15 20:00:00', 'Coca Cola', 20000.00, 2, '2026-04-15 19:45:00', 6, 9),
  (NOW(), false, NOW(), '2026-04-15 20:00:00', 'Oishi snacks', 15000.00, 3, '2026-04-15 19:45:00', 6, 7),

  -- Invoice 7 order details
  (NOW(), false, NOW(), '2026-04-15 21:30:00', 'Gậy PERI', 80000.00, 1, '2026-04-15 19:00:00', 7, 1),
  (NOW(), false, NOW(), '2026-04-15 21:30:00', 'Pepsi', 20000.00, 2, '2026-04-15 21:00:00', 7, 10);

-- ============================================================================
-- VERIFICATION QUERIES - Run these to verify data was inserted correctly
-- ============================================================================

-- Check employee count
-- SELECT COUNT(*) as employee_count FROM public.employees WHERE deleted = false;

-- Check price lists
-- SELECT * FROM public.price_lists ORDER BY table_type, start_time;

-- Check vouchers
-- SELECT voucher_code, type, value, status FROM public.vouchers ORDER BY id;

-- Check purchase invoices with details
-- SELECT pi.id, pi.import_date, pi.total_amount, e.first_name, COUNT(pd.id) as item_count
-- FROM public.purchase_invoices pi
-- LEFT JOIN public.employees e ON pi.employee_id = e.id
-- LEFT JOIN public.purchase_details pd ON pi.id = pd.purchase_invoice_id
-- GROUP BY pi.id, pi.import_date, pi.total_amount, e.first_name;

-- Check invoices with details
-- SELECT i.id, i.start_time, i.total_amount, e.first_name, bt.name, i.status
-- FROM public.invoices i
-- LEFT JOIN public.employees e ON i.employee_id = e.id
-- LEFT JOIN public.billiard_tables bt ON i.billiard_table_id = bt.id
-- ORDER BY i.start_time DESC;

-- ============================================================================
-- Update sequences to proper values
-- ============================================================================
SELECT setval('public.employees_id_seq', (SELECT MAX(id)
  FROM public.employees) + 1);
SELECT setval('public.price_lists_id_seq', (SELECT MAX(id)
  FROM public.price_lists) + 1);
SELECT setval('public.vouchers_id_seq', (SELECT MAX(id)
  FROM public.vouchers) + 1);
SELECT setval('public.purchase_invoices_id_seq', (SELECT MAX(id)
  FROM public.purchase_invoices) + 1);
SELECT setval('public.purchase_details_id_seq', (SELECT MAX(id)
  FROM public.purchase_details) + 1);
SELECT setval('public.invoices_id_seq', (SELECT MAX(id)
  FROM public.invoices) + 1);
SELECT setval('public.order_details_id_seq', (SELECT MAX(id)
  FROM public.order_details) + 1);
