CREATE TABLE products (
  id UUID PRIMARY KEY,
  workspace_id UUID NOT NULL REFERENCES workspaces(id),
  name VARCHAR(255) NOT NULL,
  sku VARCHAR(100),
  description VARCHAR(2000),
  product_type VARCHAR(32) NOT NULL,
  stock_unit VARCHAR(32) NOT NULL,
  custom_stock_unit VARCHAR(80),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL,
  CONSTRAINT ck_products_name_nonblank CHECK (length(btrim(name)) > 0),
  CONSTRAINT ck_products_custom_unit CHECK (
    (stock_unit = 'CUSTOM' AND custom_stock_unit IS NOT NULL
      AND length(btrim(custom_stock_unit)) > 0)
    OR (stock_unit <> 'CUSTOM' AND custom_stock_unit IS NULL)
  ),
  CONSTRAINT ck_products_type CHECK (product_type IN (
    'FINISHED_GOOD', 'RAW_MATERIAL', 'COMPONENT',
    'CONSUMABLE', 'PACKAGING', 'OTHER'
  )),
  CONSTRAINT ck_products_stock_unit CHECK (stock_unit IN (
    'UNIT', 'KILOGRAM', 'GRAM', 'LITER', 'METER',
    'BOX', 'PALLET', 'CUSTOM'
  ))
);

CREATE INDEX idx_products_workspace_id ON products(workspace_id);
CREATE UNIQUE INDEX uq_products_workspace_sku
  ON products(workspace_id, lower(sku))
  WHERE sku IS NOT NULL;
