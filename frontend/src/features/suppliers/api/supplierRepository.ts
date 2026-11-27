import type {
  Supplier,
} from '../types/supplier';

export interface SupplierRepository {
  listActive(): Promise<Supplier[]>;

  create(request: SupplierInput): Promise<Supplier>;

  update(supplierId: string, request: SupplierInput): Promise<Supplier>;
}

export interface SupplierInput {
  name: string;
  contactName: string;
  email: string;
  phone: string;
  active: boolean;
}
