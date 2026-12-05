import { describe, expect, it, vi } from "vitest";
import { FakeStoreProductProvider } from "../src/providers/FakeStoreProductProvider";
import { ProductSourceUnavailableError } from "../src/providers/ProductProvider";

const upstream = [
  {
    id: 1,
    title: "  Backpack  ",
    price: 109.95,
    description: "Fits laptops",
    category: "men's clothing",
    image: "https://fakestoreapi.com/img/1.jpg",
    rating: { rate: 3.9, count: 120 },
  },
  { id: 2, title: "Ring", price: 9.99, description: "Shiny", category: "jewelery", image: "https://x/2.jpg", rating: { rate: 4.5, count: 3 } },
  { id: "bad", title: 42 }, // malformed entries are dropped
];

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
}

function setup(fetchImpl: () => Promise<Response>) {
  let now = 0;
  const fetchFn = vi.fn(fetchImpl);
  const provider = new FakeStoreProductProvider({
    baseUrl: "https://fake.test",
    cacheTtlMs: 1000,
    fetchFn: fetchFn as unknown as typeof fetch,
    now: () => now,
  });
  return { provider, fetchFn, advance: (ms: number) => (now += ms) };
}

describe("FakeStoreProductProvider", () => {
  it("maps upstream products to our Product model", async () => {
    const { provider } = setup(async () => jsonResponse(upstream));

    const products = await provider.getProducts();

    expect(products).toHaveLength(2);
    expect(products[0]).toEqual({
      id: 1,
      title: "Backpack",
      description: "Fits laptops",
      price: 109.95,
      category: "men's clothing",
      imageUrl: "https://fakestoreapi.com/img/1.jpg",
      rating: { rate: 3.9, count: 120 },
    });
  });

  it("derives product, categories, category products and search from one cached fetch", async () => {
    const { provider, fetchFn } = setup(async () => jsonResponse(upstream));

    expect((await provider.getProduct(2))?.title).toBe("Ring");
    expect(await provider.getProduct(999)).toBeNull();
    expect(await provider.getCategories()).toEqual(["jewelery", "men's clothing"]);
    expect((await provider.getProductsByCategory("MEN'S CLOTHING"))?.map((p) => p.id)).toEqual([1]);
    expect(await provider.getProductsByCategory("toys")).toBeNull();
    expect((await provider.searchProducts("laptop")).map((p) => p.id)).toEqual([1]);

    expect(fetchFn).toHaveBeenCalledTimes(1);
  });

  it("refetches after the TTL expires", async () => {
    const { provider, fetchFn, advance } = setup(async () => jsonResponse(upstream));

    await provider.getProducts();
    advance(1001);
    await provider.getProducts();

    expect(fetchFn).toHaveBeenCalledTimes(2);
  });

  it("serves stale data if a refresh fails", async () => {
    let fail = false;
    const { provider, advance } = setup(async () => (fail ? jsonResponse({}, 500) : jsonResponse(upstream)));
    vi.spyOn(console, "warn").mockImplementation(() => {});

    await provider.getProducts();
    fail = true;
    advance(5000);

    expect(await provider.getProducts()).toHaveLength(2);
  });

  it("throws ProductSourceUnavailableError when upstream fails and there is no cache", async () => {
    const { provider } = setup(async () => {
      throw new TypeError("fetch failed");
    });

    await expect(provider.getProducts()).rejects.toBeInstanceOf(ProductSourceUnavailableError);
  });

  it("treats a non-array payload as unavailable", async () => {
    const { provider } = setup(async () => jsonResponse({ message: "rate limited" }));
    await expect(provider.getProducts()).rejects.toBeInstanceOf(ProductSourceUnavailableError);
  });
});
