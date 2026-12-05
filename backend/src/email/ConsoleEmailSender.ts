import type { EmailMessage, EmailSender } from "./EmailSender";

/**
 * Logs emails instead of sending them. Useful when Docker/Mailpit isn't
 * available (set EMAIL_TRANSPORT=console). Not for production.
 */
export class ConsoleEmailSender implements EmailSender {
  async send(message: EmailMessage): Promise<void> {
    console.log(
      ["--- Email (console transport) ---", `To: ${message.to}`, `Reply-To: ${message.replyTo ?? "-"}`, `Subject: ${message.subject}`, "", message.text, "---------------------------------"].join("\n"),
    );
  }
}
