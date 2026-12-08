-- (a) PENDING transfers older than 1 hour, with customer and recipient names.
SELECT t.id, c.name AS customer, r.name AS recipient, t.amount, t.created_at
FROM transfers t
JOIN customers c ON c.id = t.customer_id
JOIN recipients r ON r.id = t.recipient_id
WHERE t.status = 'PENDING'
  AND t.created_at < now() - interval '1 hour'
ORDER BY t.created_at;

-- (b) Total amount and total fees per customer for this month, highest first.
-- Assumption: "this month" = current calendar month; only PENDING and PAID count
-- (FAILED and CANCELLED transfers moved no money).
SELECT c.id, c.name,
       SUM(t.amount) AS total_amount,
       SUM(t.fee)    AS total_fees
FROM customers c
JOIN transfers t ON t.customer_id = c.id
WHERE t.status IN ('PENDING', 'PAID')
  AND t.created_at >= date_trunc('month', now())                      -- range on the raw column stays index-friendly
  AND t.created_at <  date_trunc('month', now()) + interval '1 month'
GROUP BY c.id, c.name
ORDER BY total_amount DESC;

-- (c) Customers who have never sent a transfer.
-- NOT EXISTS is safe with NULLs, unlike NOT IN.
SELECT c.id, c.name
FROM customers c
WHERE NOT EXISTS (SELECT 1 FROM transfers t WHERE t.customer_id = c.id);