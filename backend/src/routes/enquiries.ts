import { Router } from "express";
import { z } from "zod";
import type { Product } from "../domain/product";
import type { EmailSender } from "../email/EmailSender";
import type { ProductProvider } from "../providers/ProductProvider";
import { HttpError } from "../http/errors";

// Strip control characters so user input can't break the email layout.
const singleLine = (max: number) =>
  z
    .string()
    .trim()
    .max(max)
    .transform((value) => value.replace(/[\r\n\t]+/g, " "));

export const enquirySchema = z.object({
  productId: z.number().int().positive(),
  name: singleLine(100).pipe(z.string().min(1, "Name is required")),
  email: z.string().trim().max(254).pipe(z.email("Enter a valid email address")),
  phone: z
    .string()
    .trim()
    .max(30)
    .regex(/^[+()\d\s-]*$/, "Phone can only contain digits, spaces, +, - and brackets")
    .optional(),
  message: z.string().trim().max(1000).optional(),
});

export type Enquiry = z.infer<typeof enquirySchema>;

export function enquiriesRouter(deps: { products: ProductProvider; email: EmailSender; salesEmail: string }): Router {
  const router = Router();

  router.post("/", async (req, res) => {
    const enquiry = enquirySchema.parse(req.body);

    const product = await deps.products.getProduct(enquiry.productId);
    if (!product) {
      throw new HttpError(404, "PRODUCT_NOT_FOUND", "Product not found");
    }

    try {
      await deps.email.send({
        to: deps.salesEmail,
        replyTo: enquiry.email,
        subject: `New enquiry: ${product.title}`,
        text: formatEnquiryEmail(enquiry, product),
      });
    } catch (error) {
      console.error("[enquiries] email delivery failed:", (error as Error).message);
      throw new HttpError(502, "EMAIL_DELIVERY_FAILED", "We couldn't send your enquiry. Please try again.");
    }

    res.status(201).json({ message: "Thank you! Our sales team will be in touch soon." });
  });

  return router;
}

export function formatEnquiryEmail(enquiry: Enquiry, product: Product): string {
  return [
    "A customer has sent a product enquiry.",
    "",
    `Product:  ${product.title} (id ${product.id})`,
    `Price:    $${product.price.toFixed(2)}`,
    `Category: ${product.category}`,
    "",
    `Name:     ${enquiry.name}`,
    `Email:    ${enquiry.email}`,
    `Phone:    ${enquiry.phone || "-"}`,
    "",
    "Message:",
    enquiry.message || "(no message)",
  ].join("\n");
}
