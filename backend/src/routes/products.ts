import { Router } from "express";
import { z } from "zod";
import { pickByIds } from "../domain/catalog";
import type { ProductProvider } from "../providers/ProductProvider";
import { HttpError } from "../http/errors";

const searchQuerySchema = z.object({
  q: z.string().trim().min(1, "Enter a search term").max(100),
});

const idParamSchema = z.object({
  id: z.coerce.number().int().positive(),
});

export function productsRouter(deps: { products: ProductProvider; featuredIds: number[] }): Router {
  const router = Router();

  router.get("/featured", async (_req, res) => {
    const all = await deps.products.getProducts();
    res.json(pickByIds(all, deps.featuredIds));
  });

  // Must be registered before "/:id".
  router.get("/search", async (req, res) => {
    const { q } = searchQuerySchema.parse(req.query);
    res.json(await deps.products.searchProducts(q));
  });

  router.get("/:id", async (req, res) => {
    const parsed = idParamSchema.safeParse(req.params);
    if (!parsed.success) {
      throw new HttpError(400, "INVALID_PRODUCT_ID", "Product id must be a positive integer");
    }
    const product = await deps.products.getProduct(parsed.data.id);
    if (!product) {
      throw new HttpError(404, "PRODUCT_NOT_FOUND", "Product not found");
    }
    res.json(product);
  });

  return router;
}
