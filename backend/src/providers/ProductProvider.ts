import type { Product } from "../domain/product";

/**
 * Boundary to wherever product data lives. Routes depend only on this
 * interface; swapping Fake Store for a database means a new implementation
 * wired in server.ts — no route changes.
 *
 * Search lives here (not in the route) so a real data source can use its own
 * search engine instead of filtering in memory.
 */
export interface ProductProvider {
  getProducts(): Promise<Product[]>;
  getProduct(id: number): Promise<Product | null>;
  getCategories(): Promise<string[]>;
  /** Returns null when the category does not exist. */
  getProductsByCategory(category: string): Promise<Product[] | null>;
  searchProducts(query: string): Promise<Product[]>;
}

/** Thrown by providers when the upstream source is unreachable or returns garbage. */
export class ProductSourceUnavailableError extends Error {
  constructor(message: string, options?: { cause?: unknown }) {
    super(message, options);
    this.name = "ProductSourceUnavailableError";
  }
}
