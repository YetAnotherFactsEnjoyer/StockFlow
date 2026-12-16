CREATE TABLE workspaces (
  id UUID PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  owner_id UUID NOT NULL REFERENCES users(id),
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL,
  CONSTRAINT ck_workspaces_name_nonblank CHECK (length(btrim(name)) > 0)
);

CREATE INDEX idx_workspaces_owner_id ON workspaces(owner_id);
