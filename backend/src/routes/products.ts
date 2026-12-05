import { Router } from "express";
import {
  fetchAllProducts,
  fetchProductById,
  fetchAllCategories,
  fetchProductsByCategory,
} from "../services/fakeStore";

const router = Router();

// We'll hardcode 5 IDs to act as "featured" for the PoC
const FEATURED_PRODUCT_IDS = [1, 2, 3, 4, 5];

router.get("/featured", async (req, res) => {
  try {
    const products = await fetchAllProducts();
    const featured = products.filter((p) => FEATURED_PRODUCT_IDS.includes(p.id));
    res.json(featured);
  } catch (error) {
    res.status(500).json({ error: "Failed to fetch featured products" });
  }
});

// Since we mapped /api/categories to this router in index.ts, this matches /api/categories
router.get("/", async (req, res) => {
    // If the original URL was /api/categories, return categories
    if (req.originalUrl === '/api/categories') {
        try {
            const categories = await fetchAllCategories();
            res.json(categories);
        } catch (error) {
            res.status(500).json({ error: "Failed to fetch categories" });
        }
    } else {
        // Otherwise it's /api/products, return all
        try {
            const products = await fetchAllProducts();
            res.json(products);
        } catch (error) {
            res.status(500).json({ error: "Failed to fetch products" });
        }
    }
});

router.get("/:category/products", async (req, res) => {
  // Check if it's meant to be a category route based on originalUrl
  if (req.originalUrl.startsWith('/api/categories')) {
      try {
        const category = req.params.category;
        const products = await fetchProductsByCategory(category);

        // Sort by rating descending (top-rated first)
        const sorted = products.sort((a, b) => b.rating.rate - a.rating.rate);
        res.json(sorted);
      } catch (error) {
        res.status(500).json({ error: "Failed to fetch category products" });
      }
  } else {
      // Fallback if someone hits /api/products/:category/products which shouldn't happen based on our setup
      res.status(404).json({error: "Not found"});
  }
});


router.get("/search", async (req, res) => {
    try {
        const query = (req.query.q as string)?.toLowerCase() || "";
        if (!query) {
            return res.json([]);
        }
        const products = await fetchAllProducts();
        const results = products.filter(
            (p) =>
                p.title.toLowerCase().includes(query) ||
                p.description.toLowerCase().includes(query)
        );
        res.json(results);
    } catch (error) {
        res.status(500).json({ error: "Failed to search products" });
    }
});

// Important: Put /search before /:id so Express routes it correctly
router.get("/:id", async (req, res) => {
    // Avoid conflicting with /api/categories routing
    if (req.originalUrl.startsWith('/api/categories')) {
        return res.status(404).json({error: "Not found"});
    }

    try {
        const id = parseInt(req.params.id);
        if (isNaN(id)) {
             // Handle cases like /api/products/search if it somehow falls through (it shouldn't due to order)
             return res.status(400).json({ error: "Invalid product ID" });
        }
        const product = await fetchProductById(id);
        if (product) {
            res.json(product);
        } else {
            res.status(404).json({ error: "Product not found" });
        }
    } catch (error) {
        res.status(500).json({ error: "Failed to fetch product" });
    }
});

export default router;
