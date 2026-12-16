CREATE TABLE stock_balances (
  product_id UUID PRIMARY KEY REFERENCES products(id),
  quantity NUMERIC(19, 4) NOT NULL DEFAULT 0,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  version BIGINT NOT NULL DEFAULT 0,
  CONSTRAINT ck_stock_balances_quantity CHECK (quantity >= 0)
);

CREATE TABLE stock_movements (
  id UUID PRIMARY KEY,
  workspace_id UUID NOT NULL REFERENCES workspaces(id),
  product_id UUID NOT NULL REFERENCES products(id),
  actor_id UUID NOT NULL REFERENCES users(id),
  movement_type VARCHAR(16) NOT NULL,
  quantity_delta NUMERIC(19, 4) NOT NULL,
  reference VARCHAR(255),
  note VARCHAR(1000),
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT ck_stock_movements_type CHECK (movement_type IN ('RECEIPT', 'ISSUE', 'ADJUSTMENT')),
  CONSTRAINT ck_stock_movements_delta CHECK (
    (movement_type = 'RECEIPT' AND quantity_delta > 0)
    OR (movement_type = 'ISSUE' AND quantity_delta < 0)
    OR (movement_type = 'ADJUSTMENT' AND quantity_delta <> 0)
  )
);

CREATE INDEX idx_stock_movements_workspace_product_created
  ON stock_movements(workspace_id, product_id, created_at DESC, id DESC);
