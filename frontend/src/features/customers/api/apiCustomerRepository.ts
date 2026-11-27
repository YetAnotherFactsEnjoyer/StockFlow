import { apiRequest, requireWorkspaceId } from '../../../shared/api/http';
import type { Customer } from '../types/customer';
import type { CustomerRepository } from './customerRepository';

export const apiCustomerRepository: CustomerRepository = {
  async listActive() {
    const workspaceId = requireWorkspaceId();
    return apiRequest<Customer[]>(`/api/v1/workspaces/${workspaceId}/customers`);
  },
};
