import { describe, expect, it } from "vitest";
import { matchesQuery, pickByIds, splitByRating } from "../src/domain/catalog";
import { product, sampleProducts } from "./fakes";

describe("splitByRating", () => {
  it("puts the N highest-rated products in topRated and the rest in others, both sorted", () => {
    const mens = sampleProducts.filter((p) => p.category === "men's clothing");

    const result = splitByRating("men's clothing", mens, 2);

    expect(result.topRated.map((p) => p.id)).toEqual([3, 2]);
    expect(result.others.map((p) => p.id)).toEqual([1, 4]);
  });

  it("breaks rating ties by number of ratings", () => {
    const a = product({ id: 1, rating: { rate: 4, count: 5 } });
    const b = product({ id: 2, rating: { rate: 4, count: 50 } });

    expect(splitByRating("x", [a, b], 1).topRated[0].id).toBe(2);
  });

  it("returns everything as topRated when the category is smaller than N", () => {
    const result = splitByRating("x", [product({ id: 1 })], 3);
    expect(result.topRated).toHaveLength(1);
    expect(result.others).toEqual([]);
  });
});

describe("matchesQuery", () => {
  const p = product({ id: 1, title: "Cotton Jacket", description: "Great for winter", category: "men's clothing" });

  it.each(["jacket", "COTTON", "winter", "men's", "  jacket  "])("matches %j", (q) => {
    expect(matchesQuery(p, q)).toBe(true);
  });

  it.each(["laptop", "", "   "])("does not match %j", (q) => {
    expect(matchesQuery(p, q)).toBe(false);
  });
});

describe("pickByIds", () => {
  it("keeps configured order and skips unknown ids", () => {
    expect(pickByIds(sampleProducts, [11, 999, 3]).map((p) => p.id)).toEqual([11, 3]);
  });
});
