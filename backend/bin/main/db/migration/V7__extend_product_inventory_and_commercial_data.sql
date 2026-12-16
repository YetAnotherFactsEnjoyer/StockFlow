ALTER TABLE products
  ADD COLUMN reorder_level NUMERIC(19, 4),
  ADD COLUMN barcode VARCHAR(128),
  ADD COLUMN availability VARCHAR(32) NOT NULL DEFAULT 'INTERNAL',
  ADD COLUMN default_selling_price NUMERIC(19, 4),
  ADD CONSTRAINT ck_products_availability CHECK (
    availability IN ('INTERNAL', 'ALL_CUSTOMERS', 'SELECTED_CUSTOMERS')
  ),
  ADD CONSTRAINT ck_products_reorder_level CHECK (reorder_level IS NULL OR reorder_level >= 0),
  ADD CONSTRAINT ck_products_selling_price CHECK (
    default_selling_price IS NULL OR default_selling_price >= 0
  );

CREATE TABLE product_suppliers (
  id UUID PRIMARY KEY,
  product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  supplier_id UUID NOT NULL REFERENCES suppliers(id),
  supplier_sku VARCHAR(100),
  purchase_price NUMERIC(19, 4),
  minimum_order_quantity NUMERIC(19, 4),
  lead_time_days INTEGER,
  preferred BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT uq_product_suppliers_product_supplier UNIQUE (product_id, supplier_id),
  CONSTRAINT ck_product_suppliers_purchase_price CHECK (
    purchase_price IS NULL OR purchase_price >= 0
  ),
  CONSTRAINT ck_product_suppliers_minimum_quantity CHECK (
    minimum_order_quantity IS NULL OR minimum_order_quantity >= 0
  ),
  CONSTRAINT ck_product_suppliers_lead_time CHECK (lead_time_days IS NULL OR lead_time_days >= 0)
);
CREATE INDEX idx_product_suppliers_supplier_id ON product_suppliers(supplier_id);

CREATE TABLE product_customers (
  id UUID PRIMARY KEY,
  product_id UUID NOT NULL REFERENCES products(id) ON DELETE CASCADE,
  customer_id UUID NOT NULL REFERENCES customers(id),
  customer_sku VARCHAR(100),
  selling_price NUMERIC(19, 4),
  minimum_order_quantity NUMERIC(19, 4),
  CONSTRAINT uq_product_customers_product_customer UNIQUE (product_id, customer_id),
  CONSTRAINT ck_product_customers_selling_price CHECK (
    selling_price IS NULL OR selling_price >= 0
  ),
  CONSTRAINT ck_product_customers_minimum_quantity CHECK (
    minimum_order_quantity IS NULL OR minimum_order_quantity >= 0
  )
);
CREATE INDEX idx_product_customers_customer_id ON product_customers(customer_id);
