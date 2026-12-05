// @ts-ignore
import { Router } from "express";
import { sendEnquiryEmail } from "../services/emailService";
import { fetchProductById } from "../services/fakeStore";

const router = Router();

router.post("/", async (req, res) => {
  try {
    const { contactName, contactEmail, productId, message } = req.body;

    if (!contactName || !contactEmail || !productId) {
      return res.status(400).json({ error: "Missing required fields" });
    }

    // Validate product exists
    const product = await fetchProductById(productId);
    if (!product) {
      return res.status(404).json({ error: "Product not found" });
    }

    const success = await sendEnquiryEmail(contactName, contactEmail, productId, message || "");

    if (success) {
      res.json({ success: true, message: "Enquiry sent successfully" });
    } else {
      res.status(500).json({ error: "Failed to send email" });
    }
  } catch (error) {
    res.status(500).json({ error: "Internal server error processing enquiry" });
  }
});

export default router;
