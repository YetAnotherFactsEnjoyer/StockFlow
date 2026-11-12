CREATE TABLE workspace_memberships (
  id UUID PRIMARY KEY,
  workspace_id UUID NOT NULL,
  user_id UUID NOT NULL,
  role VARCHAR(16) NOT NULL,
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

  CONSTRAINT fk_workspace_memberships_workspace
    FOREIGN KEY (workspace_id) REFERENCES workspaces(id),
  CONSTRAINT fk_workspace_memberships_user
    FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT uq_workspace_memberships_workspace_user
    UNIQUE (workspace_id, user_id),
  CONSTRAINT ck_workspace_memberships_role
    CHECK (role IN ('OWNER', 'ADMIN', 'MEMBER', 'VIEWER'))
);

CREATE INDEX idx_workspace_memberships_user_id
  ON workspace_memberships(user_id);

CREATE UNIQUE INDEX uq_workspace_memberships_one_owner
  ON workspace_memberships(workspace_id)
  WHERE role = 'OWNER';
INSERT INTO workspace_memberships (id, workspace_id, user_id, role, created_at)
SELECT gen_random_uuid(), w.id, w.owner_id, 'OWNER', w.created_at
FROM workspaces w
ON CONFLICT (workspace_id, user_id) DO NOTHING;
