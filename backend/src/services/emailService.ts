import nodemailer from "nodemailer";
import dotenv from "dotenv";

dotenv.config();

const transporter = nodemailer.createTransport({
  host: process.env.SMTP_HOST || "127.0.0.1",
  port: parseInt(process.env.SMTP_PORT || "1025"),
  secure: false, // true for 465, false for other ports
  auth: process.env.SMTP_USER
    ? {
        user: process.env.SMTP_USER,
        pass: process.env.SMTP_PASS,
      }
    : undefined,
});

export const sendEnquiryEmail = async (contactName: string, contactEmail: string, productId: number, message: string) => {
  const from = process.env.FROM_EMAIL || "noreply@cartora.com";
  const to = process.env.SALES_EMAIL || "sales@cartora.com";

  const mailOptions = {
    from,
    to,
    subject: `New Product Enquiry: Product ID ${productId}`,
    text: `
      You have received a new enquiry.

      Contact Name: ${contactName}
      Contact Email: ${contactEmail}
      Product ID: ${productId}

      Message:
      ${message}
    `,
  };

  try {
    await transporter.sendMail(mailOptions);
    console.log(`Email sent successfully for product ${productId} from ${contactEmail}`);
    return true;
  } catch (error) {
    console.error("Error sending email:", error);
    return false;
  }
};
