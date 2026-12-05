import { config as loadDotenv } from "dotenv";
import { createApp } from "./app";
import { loadConfig } from "./config";
import { ConsoleEmailSender } from "./email/ConsoleEmailSender";
import type { EmailSender } from "./email/EmailSender";
import { SmtpEmailSender } from "./email/SmtpEmailSender";
import { FakeStoreProductProvider } from "./providers/FakeStoreProductProvider";

// The only place concrete implementations are chosen. Swap data source or
// email provider here without touching routes.
loadDotenv({ quiet: true });
const config = loadConfig();

const products = new FakeStoreProductProvider({
  baseUrl: config.FAKE_STORE_BASE_URL,
  cacheTtlMs: config.PRODUCT_CACHE_TTL_SECONDS * 1000,
});

const email: EmailSender =
  config.EMAIL_TRANSPORT === "console"
    ? new ConsoleEmailSender()
    : new SmtpEmailSender({
        host: config.SMTP_HOST,
        port: config.SMTP_PORT,
        secure: config.SMTP_SECURE,
        user: config.SMTP_USER,
        pass: config.SMTP_PASS,
        from: config.FROM_EMAIL,
      });

const app = createApp({
  products,
  email,
  featuredIds: config.FEATURED_PRODUCT_IDS,
  topRatedPerCategory: config.TOP_RATED_PER_CATEGORY,
  salesEmail: config.SALES_EMAIL,
});

app.listen(config.PORT, () => {
  console.log(`ProductShop API listening on http://localhost:${config.PORT} (email: ${config.EMAIL_TRANSPORT})`);
});
