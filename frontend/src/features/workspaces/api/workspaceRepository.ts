import {
  apiRequest,
  ApiError,
  getWorkspaceId,
  clearWorkspaceId,
  setWorkspaceId,
} from '../../../shared/api/http';

export interface Workspace {
  id: string;
  name: string;
  createdAt: string;
}

export const workspaceRepository = {
  async list() {
    return apiRequest<Workspace[]>('/api/v1/workspaces');
  },

  async get(workspaceId: string) {
    return apiRequest<Workspace>(`/api/v1/workspaces/${workspaceId}`);
  },

  async create(name: string) {
    const workspace = await apiRequest<Workspace>('/api/v1/workspaces', {
      method: 'POST',
      body: JSON.stringify({ name }),
    });

    setWorkspaceId(workspace.id);
    return workspace;
  },

  async ensureCurrent(name: string) {
    const currentId = getWorkspaceId();
    if (currentId) {
      try {
        return await this.get(currentId);
      } catch (error) {
        if (!(error instanceof ApiError) || error.status !== 404) {
          throw error;
        }
        clearWorkspaceId();
      }
    }

    const workspaces = await this.list();
    if (workspaces.length > 0) {
      setWorkspaceId(workspaces[0].id);
      return workspaces[0];
    }

    return this.create(name);
  },

  currentId() {
    return getWorkspaceId();
  },

  select(workspaceId: string) {
    setWorkspaceId(workspaceId);
  },
};
