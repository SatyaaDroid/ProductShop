import express, { type Express } from "express";
import type { EmailSender } from "./email/EmailSender";
import { errorHandler, notFoundHandler } from "./http/errors";
import type { ProductProvider } from "./providers/ProductProvider";
import { categoriesRouter } from "./routes/categories";
import { enquiriesRouter } from "./routes/enquiries";
import { productsRouter } from "./routes/products";

export interface AppDeps {
  products: ProductProvider;
  email: EmailSender;
  featuredIds: number[];
  topRatedPerCategory: number;
  salesEmail: string;
}

/**
 * Builds the Express app from its dependencies. No I/O happens here, which
 * lets tests pass in-memory fakes and server.ts pass real adapters.
 *
 * Express 5 forwards rejected promises from async handlers to errorHandler.
 */
export function createApp(deps: AppDeps): Express {
  const app = express();
  app.disable("x-powered-by");
  app.use(express.json({ limit: "10kb" }));

  app.get("/api/health", (_req, res) => {
    res.json({ status: "ok" });
  });

  app.use("/api/products", productsRouter(deps));
  app.use("/api/categories", categoriesRouter(deps));
  app.use("/api/enquiries", enquiriesRouter(deps));

  app.use(notFoundHandler);
  app.use(errorHandler);
  return app;
}
