import { apiRequest, requireWorkspaceId } from '../../../shared/api/http';
import type { CreateProductRequest, Product, UpdateProductRequest } from '../types/product';
import type { ProductRepository } from './productRepository';

interface ProductPage {
  content: Product[];
  totalPages: number;
}

function collectionPath(workspaceId: string) {
  return `/api/v1/workspaces/${workspaceId}/products`;
}

export const apiProductRepository: ProductRepository = {
  async list() {
    const workspaceId = requireWorkspaceId();
    const path = collectionPath(workspaceId);
    const firstPage = await apiRequest<ProductPage>(`${path}?page=0&size=100`);
    const pages = [firstPage];

    for (let page = 1; page < firstPage.totalPages; page += 1) {
      pages.push(await apiRequest<ProductPage>(`${path}?page=${page}&size=100`));
    }

    return pages.flatMap((page) => page.content);
  },

  async create(request: CreateProductRequest) {
    const workspaceId = requireWorkspaceId();
    return apiRequest<Product>(collectionPath(workspaceId), {
      method: 'POST',
      body: JSON.stringify(request),
    });
  },

  async updateProduct(productId: string, request: UpdateProductRequest) {
    const workspaceId = requireWorkspaceId();
    return apiRequest<Product>(`${collectionPath(workspaceId)}/${productId}`, {
      method: 'PUT',
      body: JSON.stringify(request),
    });
  },

  async deleteProduct(productId: string) {
    const workspaceId = requireWorkspaceId();
    await apiRequest<void>(`${collectionPath(workspaceId)}/${productId}`, {
      method: 'DELETE',
    });
  },
};
