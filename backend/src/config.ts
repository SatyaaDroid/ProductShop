import { z } from "zod";

const idList = z
  .string()
  .transform((value) => value.split(",").map((part) => part.trim()).filter(Boolean).map(Number))
  .refine((ids) => ids.length > 0 && ids.every((id) => Number.isInteger(id) && id > 0), {
    message: "must be a comma-separated list of positive integers",
  });

const booleanString = z.enum(["true", "false"]).transform((value) => value === "true");

const envSchema = z.object({
  PORT: z.coerce.number().int().positive().default(3000),
  FAKE_STORE_BASE_URL: z.url().default("https://fakestoreapi.com"),
  PRODUCT_CACHE_TTL_SECONDS: z.coerce.number().int().nonnegative().default(300),
  // The 5 products the business has "chosen" as top rated for the home page.
  // Default = the 5 highest-rated Fake Store products (one or more per category).
  FEATURED_PRODUCT_IDS: idList.default([11, 12, 3, 18, 5]),
  TOP_RATED_PER_CATEGORY: z.coerce.number().int().positive().default(3),

  EMAIL_TRANSPORT: z.enum(["smtp", "console"]).default("smtp"),
  SMTP_HOST: z.string().min(1).default("localhost"),
  SMTP_PORT: z.coerce.number().int().positive().default(1025),
  SMTP_SECURE: booleanString.default(false),
  SMTP_USER: z.string().optional(),
  SMTP_PASS: z.string().optional(),
  FROM_EMAIL: z.email().default("noreply@productshop.local"),
  SALES_EMAIL: z.email().default("sales@productshop.local"),
});

export type Config = z.infer<typeof envSchema>;

/** Reads and validates configuration. Fails fast at startup with a readable message. */
export function loadConfig(env: NodeJS.ProcessEnv = process.env): Config {
  // Treat empty strings (e.g. `SMTP_USER=` in .env) as "not set".
  const cleaned = Object.fromEntries(Object.entries(env).filter(([, value]) => value !== ""));
  const result = envSchema.safeParse(cleaned);
  if (!result.success) {
    const problems = result.error.issues.map((issue) => `  - ${issue.path.join(".")}: ${issue.message}`).join("\n");
    throw new Error(`Invalid configuration:\n${problems}`);
  }
  return result.data;
}
