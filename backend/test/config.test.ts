import { describe, expect, it } from "vitest";
import { loadConfig } from "../src/config";

describe("loadConfig", () => {
  it("applies safe defaults", () => {
    const config = loadConfig({});
    expect(config.PORT).toBe(3000);
    expect(config.FEATURED_PRODUCT_IDS).toEqual([11, 12, 3, 18, 5]);
    expect(config.EMAIL_TRANSPORT).toBe("smtp");
    expect(config.SMTP_PORT).toBe(1025);
  });

  it("parses featured ids and treats empty values as unset", () => {
    const config = loadConfig({ FEATURED_PRODUCT_IDS: "1, 2 ,3", SMTP_USER: "" });
    expect(config.FEATURED_PRODUCT_IDS).toEqual([1, 2, 3]);
    expect(config.SMTP_USER).toBeUndefined();
  });

  it("fails fast with a readable message on invalid config", () => {
    expect(() => loadConfig({ FEATURED_PRODUCT_IDS: "1,abc", SALES_EMAIL: "nope" })).toThrow(
      /FEATURED_PRODUCT_IDS[\s\S]*SALES_EMAIL/,
    );
  });
});
