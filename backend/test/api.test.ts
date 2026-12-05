import request from "supertest";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { createApp } from "../src/app";
import { ProductSourceUnavailableError } from "../src/providers/ProductProvider";
import { InMemoryProductProvider, RecordingEmailSender } from "./fakes";

let products: InMemoryProductProvider;
let email: RecordingEmailSender;

function app() {
  return createApp({
    products,
    email,
    featuredIds: [11, 3, 5, 2, 1],
    topRatedPerCategory: 2,
    salesEmail: "sales@test.local",
  });
}

beforeEach(() => {
  products = new InMemoryProductProvider();
  email = new RecordingEmailSender();
  vi.spyOn(console, "error").mockImplementation(() => {});
});

describe("GET /api/health", () => {
  it("returns ok", async () => {
    const res = await request(app()).get("/api/health");
    expect(res.status).toBe(200);
    expect(res.body).toEqual({ status: "ok" });
  });
});

describe("Home page — GET /api/products/featured", () => {
  it("returns exactly the 5 configured products in configured order", async () => {
    const res = await request(app()).get("/api/products/featured");

    expect(res.status).toBe(200);
    expect(res.body.map((p: { id: number }) => p.id)).toEqual([11, 3, 5, 2, 1]);
  });

  it("returns 503 with a safe message when the product source is down", async () => {
    products.failWith = new ProductSourceUnavailableError("boom", { cause: new Error("ECONNREFUSED secret-host") });

    const res = await request(app()).get("/api/products/featured");

    expect(res.status).toBe(503);
    expect(res.body.error.code).toBe("PRODUCT_SOURCE_UNAVAILABLE");
    expect(JSON.stringify(res.body)).not.toContain("secret-host");
  });

  it("hides unexpected errors behind a generic 500", async () => {
    products.failWith = new Error("database password is hunter2");

    const res = await request(app()).get("/api/products/featured");

    expect(res.status).toBe(500);
    expect(res.body).toEqual({ error: { code: "INTERNAL_ERROR", message: "Something went wrong" } });
  });
});

describe("Category page", () => {
  it("lists categories", async () => {
    const res = await request(app()).get("/api/categories");
    expect(res.body).toEqual(["electronics", "jewelery", "men's clothing"]);
  });

  it("returns top rated products first and the remaining products separately", async () => {
    const res = await request(app()).get(`/api/categories/${encodeURIComponent("men's clothing")}/products`);

    expect(res.status).toBe(200);
    expect(res.body.category).toBe("men's clothing");
    expect(res.body.topRated.map((p: { id: number }) => p.id)).toEqual([3, 2]);
    expect(res.body.others.map((p: { id: number }) => p.id)).toEqual([1, 4]);
  });

  it("returns 404 for an unknown category", async () => {
    const res = await request(app()).get("/api/categories/toys/products");
    expect(res.status).toBe(404);
    expect(res.body.error.code).toBe("CATEGORY_NOT_FOUND");
  });
});

describe("Search — GET /api/products/search", () => {
  it("returns only products matching the term", async () => {
    const res = await request(app()).get("/api/products/search").query({ q: "slim fit" });

    expect(res.status).toBe(200);
    expect(res.body.map((p: { id: number }) => p.id).sort()).toEqual([2, 4]);
  });

  it("matches description text case-insensitively", async () => {
    const res = await request(app()).get("/api/products/search").query({ q: "DRAGON" });
    expect(res.body.map((p: { id: number }) => p.id)).toEqual([5]);
  });

  it("returns an empty list when nothing matches", async () => {
    const res = await request(app()).get("/api/products/search").query({ q: "submarine" });
    expect(res.status).toBe(200);
    expect(res.body).toEqual([]);
  });

  it.each([{}, { q: "" }, { q: "   " }, { q: "x".repeat(101) }])("rejects invalid query %j with 400", async (query) => {
    const res = await request(app()).get("/api/products/search").query(query);
    expect(res.status).toBe(400);
    expect(res.body.error.code).toBe("VALIDATION_ERROR");
  });
});

describe("Product page — GET /api/products/:id", () => {
  it("returns the product", async () => {
    const res = await request(app()).get("/api/products/3");
    expect(res.status).toBe(200);
    expect(res.body).toMatchObject({ id: 3, title: "Cotton Jacket", imageUrl: expect.any(String) });
  });

  it("returns 404 for an unknown id", async () => {
    const res = await request(app()).get("/api/products/999");
    expect(res.status).toBe(404);
    expect(res.body.error.code).toBe("PRODUCT_NOT_FOUND");
  });

  it.each(["abc", "0", "-1", "1.5"])("returns 400 for invalid id %s", async (id) => {
    const res = await request(app()).get(`/api/products/${id}`);
    expect(res.status).toBe(400);
  });
});

describe("Enquiry — POST /api/enquiries", () => {
  const valid = {
    productId: 3,
    name: "Jane Doe",
    email: "jane@example.com",
    phone: "+44 7700 900123",
    message: "Do you have this in blue?",
  };

  it("emails the sales inbox and returns a thank-you message", async () => {
    const res = await request(app()).post("/api/enquiries").send(valid);

    expect(res.status).toBe(201);
    expect(res.body.message).toMatch(/thank you/i);
    expect(email.sent).toHaveLength(1);
    const sent = email.sent[0];
    expect(sent.to).toBe("sales@test.local");
    expect(sent.replyTo).toBe("jane@example.com");
    expect(sent.subject).toContain("Cotton Jacket");
    expect(sent.text).toContain("Jane Doe");
    expect(sent.text).toContain("Do you have this in blue?");
  });

  it("accepts an enquiry without the optional phone and message", async () => {
    const res = await request(app()).post("/api/enquiries").send({ productId: 3, name: "Jane", email: "jane@example.com" });
    expect(res.status).toBe(201);
  });

  it("returns field-level validation errors and sends nothing", async () => {
    const res = await request(app()).post("/api/enquiries").send({ productId: 3, name: " ", email: "not-an-email" });

    expect(res.status).toBe(400);
    const fields = res.body.error.details.map((d: { field: string }) => d.field);
    expect(fields).toEqual(expect.arrayContaining(["name", "email"]));
    expect(email.sent).toHaveLength(0);
  });

  it("flattens newlines in the name so it can't break the email layout", async () => {
    await request(app()).post("/api/enquiries").send({ ...valid, name: "Jane\r\nBcc: evil@x.com" });
    expect(email.sent[0].text).toContain("Name:     Jane Bcc: evil@x.com");
  });

  it("returns 404 when the product does not exist", async () => {
    const res = await request(app()).post("/api/enquiries").send({ ...valid, productId: 999 });
    expect(res.status).toBe(404);
    expect(email.sent).toHaveLength(0);
  });

  it("returns 502 when the email provider fails", async () => {
    email.failWith = new Error("SMTP connection refused");

    const res = await request(app()).post("/api/enquiries").send(valid);

    expect(res.status).toBe(502);
    expect(res.body.error.code).toBe("EMAIL_DELIVERY_FAILED");
    expect(JSON.stringify(res.body)).not.toContain("SMTP");
  });

  it("rejects malformed JSON with 400", async () => {
    const res = await request(app()).post("/api/enquiries").set("Content-Type", "application/json").send("{bad json");
    expect(res.status).toBe(400);
    expect(res.body.error.code).toBe("INVALID_BODY");
  });

  it("rejects oversized bodies", async () => {
    const res = await request(app()).post("/api/enquiries").send({ ...valid, message: "x".repeat(20_000) });
    expect(res.status).toBe(413);
  });
});

describe("Unknown routes", () => {
  it("return JSON 404", async () => {
    const res = await request(app()).get("/api/nope");
    expect(res.status).toBe(404);
    expect(res.body.error.code).toBe("NOT_FOUND");
  });
});
