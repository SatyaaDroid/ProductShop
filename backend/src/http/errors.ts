import type { ErrorRequestHandler, RequestHandler } from "express";
import { ZodError } from "zod";
import { ProductSourceUnavailableError } from "../providers/ProductProvider";

export interface ErrorBody {
  error: { code: string; message: string; details?: unknown };
}

/** An error that is safe to show to API clients. */
export class HttpError extends Error {
  constructor(
    readonly status: number,
    readonly code: string,
    message: string,
    readonly details?: unknown,
  ) {
    super(message);
    this.name = "HttpError";
  }
}

export const notFoundHandler: RequestHandler = (_req, _res, next) => {
  next(new HttpError(404, "NOT_FOUND", "Route not found"));
};

/**
 * Single place that turns errors into JSON. Unknown errors are logged and
 * returned as a generic 500 — no stack traces or upstream bodies leak out.
 */
export const errorHandler: ErrorRequestHandler = (err, _req, res, _next) => {
  let status = 500;
  let body: ErrorBody = { error: { code: "INTERNAL_ERROR", message: "Something went wrong" } };

  if (err instanceof HttpError) {
    status = err.status;
    body = { error: { code: err.code, message: err.message, details: err.details } };
  } else if (err instanceof ZodError) {
    status = 400;
    body = {
      error: {
        code: "VALIDATION_ERROR",
        message: "Request validation failed",
        details: err.issues.map((issue) => ({ field: issue.path.join("."), message: issue.message })),
      },
    };
  } else if (err instanceof ProductSourceUnavailableError) {
    status = 503;
    body = { error: { code: "PRODUCT_SOURCE_UNAVAILABLE", message: "Products are temporarily unavailable" } };
    console.error("[products]", err.message, (err.cause as Error | undefined)?.message ?? "");
  } else if (isBodyParserError(err)) {
    status = err.status;
    body = { error: { code: "INVALID_BODY", message: "Request body is invalid or too large" } };
  } else {
    console.error("[unhandled]", err);
  }

  res.status(status).json(body);
};

function isBodyParserError(err: unknown): err is { status: number; type: string } {
  const e = err as { status?: unknown; type?: unknown };
  return typeof e?.status === "number" && e.status >= 400 && e.status < 500 && typeof e.type === "string";
}
