export interface EmailMessage {
  to: string;
  replyTo?: string;
  subject: string;
  text: string;
}

/**
 * Boundary to whatever delivers email. SMTP (Mailpit locally) today;
 * SES / SendGrid / a queue later — just add an implementation and wire it in server.ts.
 */
export interface EmailSender {
  send(message: EmailMessage): Promise<void>;
}
