import { Router } from "express";
import { z } from "zod";
import { splitByRating } from "../domain/catalog";
import type { ProductProvider } from "../providers/ProductProvider";
import { HttpError } from "../http/errors";

const categoryParamSchema = z.object({
  category: z.string().trim().min(1).max(100),
});

export function categoriesRouter(deps: { products: ProductProvider; topRatedPerCategory: number }): Router {
  const router = Router();

  router.get("/", async (_req, res) => {
    res.json(await deps.products.getCategories());
  });

  // Express decodes the path param, so "men's%20clothing" arrives as "men's clothing".
  router.get("/:category/products", async (req, res) => {
    const { category } = categoryParamSchema.parse(req.params);
    const products = await deps.products.getProductsByCategory(category);
    if (!products) {
      throw new HttpError(404, "CATEGORY_NOT_FOUND", "Category not found");
    }
    res.json(splitByRating(products[0].category, products, deps.topRatedPerCategory));
  });

  return router;
}
