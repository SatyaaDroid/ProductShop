import type { Product } from "../domain/product";
import { matchesQuery } from "../domain/catalog";
import { type ProductProvider, ProductSourceUnavailableError } from "./ProductProvider";

interface FakeStoreProductDto {
  id: number;
  title: string;
  price: number;
  description: string;
  category: string;
  image: string;
  rating?: { rate: number; count: number };
}

type FetchFn = typeof fetch;

export interface FakeStoreOptions {
  baseUrl: string;
  cacheTtlMs: number;
  timeoutMs?: number;
  fetchFn?: FetchFn;
  now?: () => number;
}

/**
 * Fake Store has ~20 products, so we fetch the full list once and derive
 * everything (by id, categories, search) from a short-lived in-memory cache.
 * This keeps us to one upstream call per TTL and avoids Fake Store quirks
 * (e.g. GET /products/999 returns 200 with an empty body).
 *
 * If a refresh fails but we have stale data, we serve the stale data rather
 * than failing the request.
 */
export class FakeStoreProductProvider implements ProductProvider {
  private cache: { products: Product[]; fetchedAt: number } | null = null;
  private inFlight: Promise<Product[]> | null = null;
  private readonly fetchFn: FetchFn;
  private readonly now: () => number;
  private readonly timeoutMs: number;

  constructor(private readonly options: FakeStoreOptions) {
    this.fetchFn = options.fetchFn ?? fetch;
    this.now = options.now ?? Date.now;
    this.timeoutMs = options.timeoutMs ?? 5000;
  }

  async getProducts(): Promise<Product[]> {
    if (this.cache && this.now() - this.cache.fetchedAt < this.options.cacheTtlMs) {
      return this.cache.products;
    }
    // De-duplicate concurrent refreshes.
    this.inFlight ??= this.refresh().finally(() => {
      this.inFlight = null;
    });
    return this.inFlight;
  }

  async getProduct(id: number): Promise<Product | null> {
    return (await this.getProducts()).find((p) => p.id === id) ?? null;
  }

  async getCategories(): Promise<string[]> {
    const categories = new Set((await this.getProducts()).map((p) => p.category));
    return [...categories].sort();
  }

  async getProductsByCategory(category: string): Promise<Product[] | null> {
    const wanted = category.toLowerCase();
    const matches = (await this.getProducts()).filter((p) => p.category.toLowerCase() === wanted);
    return matches.length > 0 ? matches : null;
  }

  async searchProducts(query: string): Promise<Product[]> {
    return (await this.getProducts()).filter((p) => matchesQuery(p, query));
  }

  private async refresh(): Promise<Product[]> {
    try {
      const response = await this.fetchFn(`${this.options.baseUrl}/products`, {
        signal: AbortSignal.timeout(this.timeoutMs),
        headers: { Accept: "application/json" },
      });
      if (!response.ok) {
        throw new Error(`Fake Store responded with HTTP ${response.status}`);
      }
      const body: unknown = await response.json();
      if (!Array.isArray(body)) {
        throw new Error("Fake Store returned an unexpected payload");
      }
      const products = body.filter(isProductDto).map(toProduct);
      this.cache = { products, fetchedAt: this.now() };
      return products;
    } catch (error) {
      if (this.cache) {
        console.warn("[FakeStore] refresh failed, serving stale cache:", (error as Error).message);
        return this.cache.products;
      }
      throw new ProductSourceUnavailableError("Product source is unavailable", { cause: error });
    }
  }
}

function isProductDto(value: unknown): value is FakeStoreProductDto {
  const v = value as FakeStoreProductDto;
  return (
    typeof v === "object" &&
    v !== null &&
    typeof v.id === "number" &&
    typeof v.title === "string" &&
    typeof v.price === "number" &&
    typeof v.category === "string"
  );
}

export function toProduct(dto: FakeStoreProductDto): Product {
  return {
    id: dto.id,
    title: dto.title.trim(),
    description: (dto.description ?? "").trim(),
    price: dto.price,
    category: dto.category,
    imageUrl: dto.image ?? "",
    rating: {
      rate: dto.rating?.rate ?? 0,
      count: dto.rating?.count ?? 0,
    },
  };
}
