CREATE TABLE suppliers (
  id UUID PRIMARY KEY,
  workspace_id UUID NOT NULL REFERENCES workspaces(id),
  name VARCHAR(255) NOT NULL,
  contact_name VARCHAR(255),
  email VARCHAR(255),
  phone VARCHAR(64),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT ck_suppliers_name_nonblank CHECK (length(btrim(name)) > 0)
);
CREATE INDEX idx_suppliers_workspace_active_name ON suppliers(workspace_id, active, name);

CREATE TABLE customers (
  id UUID PRIMARY KEY,
  workspace_id UUID NOT NULL REFERENCES workspaces(id),
  name VARCHAR(255) NOT NULL,
  customer_type VARCHAR(16) NOT NULL,
  contact_name VARCHAR(255),
  email VARCHAR(255),
  phone VARCHAR(64),
  active BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT ck_customers_name_nonblank CHECK (length(btrim(name)) > 0),
  CONSTRAINT ck_customers_type CHECK (customer_type IN ('BUSINESS', 'INDIVIDUAL'))
);
CREATE INDEX idx_customers_workspace_active_name ON customers(workspace_id, active, name);
