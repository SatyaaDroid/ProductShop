import type { Product } from "../src/domain/product";
import type { EmailMessage, EmailSender } from "../src/email/EmailSender";
import type { ProductProvider } from "../src/providers/ProductProvider";
import { matchesQuery } from "../src/domain/catalog";

export function product(overrides: Partial<Product> & { id: number }): Product {
  return {
    title: `Product ${overrides.id}`,
    description: "A product",
    price: 10,
    category: "electronics",
    imageUrl: `https://img.test/${overrides.id}.png`,
    rating: { rate: 3, count: 10 },
    ...overrides,
  };
}

export const sampleProducts: Product[] = [
  product({ id: 1, title: "Backpack", category: "men's clothing", rating: { rate: 3.9, count: 120 } }),
  product({ id: 2, title: "Slim Fit T-Shirt", category: "men's clothing", rating: { rate: 4.1, count: 259 } }),
  product({ id: 3, title: "Cotton Jacket", category: "men's clothing", rating: { rate: 4.7, count: 500 } }),
  product({ id: 4, title: "Casual Slim Fit", category: "men's clothing", rating: { rate: 2.1, count: 430 } }),
  product({ id: 5, title: "Gold Bracelet", category: "jewelery", description: "Dragon inspired", rating: { rate: 4.6, count: 400 } }),
  product({ id: 11, title: "Silicon Power SSD", category: "electronics", rating: { rate: 4.8, count: 319 } }),
];

/** In-memory ProductProvider used by route tests — no network. */
export class InMemoryProductProvider implements ProductProvider {
  constructor(private readonly products: Product[] = sampleProducts) {}
  failWith: Error | null = null;

  private async all(): Promise<Product[]> {
    if (this.failWith) throw this.failWith;
    return this.products;
  }
  async getProducts() {
    return this.all();
  }
  async getProduct(id: number) {
    return (await this.all()).find((p) => p.id === id) ?? null;
  }
  async getCategories() {
    return [...new Set((await this.all()).map((p) => p.category))].sort();
  }
  async getProductsByCategory(category: string) {
    const found = (await this.all()).filter((p) => p.category === category);
    return found.length ? found : null;
  }
  async searchProducts(query: string) {
    return (await this.all()).filter((p) => matchesQuery(p, query));
  }
}

/** Records emails instead of sending them. */
export class RecordingEmailSender implements EmailSender {
  sent: EmailMessage[] = [];
  failWith: Error | null = null;
  async send(message: EmailMessage) {
    if (this.failWith) throw this.failWith;
    this.sent.push(message);
  }
}
