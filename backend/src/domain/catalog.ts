import type { CategoryProducts, Product } from "./product";

/** Highest rating first; ties broken by number of ratings, then id for stable output. */
export function byRatingDesc(a: Product, b: Product): number {
  return b.rating.rate - a.rating.rate || b.rating.count - a.rating.count || a.id - b.id;
}

/**
 * Category page rule: the top `topCount` products by rating are "top rated",
 * everything else in the category is listed after them (also by rating).
 */
export function splitByRating(category: string, products: Product[], topCount: number): CategoryProducts {
  const sorted = [...products].sort(byRatingDesc);
  return {
    category,
    topRated: sorted.slice(0, topCount),
    others: sorted.slice(topCount),
  };
}

/** Case-insensitive substring match on the text a shopper can see. */
export function matchesQuery(product: Product, query: string): boolean {
  const needle = query.trim().toLowerCase();
  if (!needle) return false;
  return [product.title, product.description, product.category].some((text) =>
    text.toLowerCase().includes(needle),
  );
}

/** Returns the products with the given ids, in the order the ids were configured. Unknown ids are skipped. */
export function pickByIds(products: Product[], ids: number[]): Product[] {
  const byId = new Map(products.map((p) => [p.id, p]));
  return ids.flatMap((id) => byId.get(id) ?? []);
}
