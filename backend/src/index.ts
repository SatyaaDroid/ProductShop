import express from "express";
import cors from "cors";
import dotenv from "dotenv";

import productsRouter from "./routes/products";
import enquiriesRouter from "./routes/enquiries";

dotenv.config();

const app = express();
app.use(cors());
app.use(express.json());

app.get("/api/health", (_req, res) => {
  res.status(200).json({
    success: true,
    message: "Product Catalogue API is running"
  });
});

app.use("/api/products", productsRouter);
app.use("/api/categories", productsRouter); // Since categories endpoint is part of products logic
app.use("/api/enquiries", enquiriesRouter);

const PORT = process.env.PORT || 3000;
app.listen(PORT, () => {
  console.log(`Server running on port ${PORT}`);
});
