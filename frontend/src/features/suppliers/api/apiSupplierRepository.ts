import { apiRequest, requireWorkspaceId } from '../../../shared/api/http';
import type { Supplier } from '../types/supplier';
import type { SupplierInput, SupplierRepository } from './supplierRepository';

export const apiSupplierRepository: SupplierRepository = {
  async listActive() {
    const workspaceId = requireWorkspaceId();
    return apiRequest<Supplier[]>(`/api/v1/workspaces/${workspaceId}/suppliers`);
  },

  async create(request: SupplierInput) {
    const workspaceId = requireWorkspaceId();
    return apiRequest<Supplier>(`/api/v1/workspaces/${workspaceId}/suppliers`, {
      method: 'POST',
      body: JSON.stringify(request),
    });
  },

  async update(supplierId: string, request: SupplierInput) {
    const workspaceId = requireWorkspaceId();
    return apiRequest<Supplier>(
      `/api/v1/workspaces/${workspaceId}/suppliers/${supplierId}`,
      { method: 'PUT', body: JSON.stringify(request) },
    );
  },
};
