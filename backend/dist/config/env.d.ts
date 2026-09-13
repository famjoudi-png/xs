/**
 * Environment Configuration — Zod-validated
 * هر متغیر محیطی اینجا تعریف و اعتبارسنجی می‌شود.
 * اگر چیزی کم باشد، سرور با پیغام واضح فارسی بالا نمی‌آید.
 */
import 'dotenv/config';
import { z } from 'zod';
declare const envSchema: z.ZodObject<{
    PORT: z.ZodDefault<z.ZodNumber>;
    NODE_ENV: z.ZodDefault<z.ZodEnum<["development", "production", "test"]>>;
    CORS_ORIGINS: z.ZodDefault<z.ZodString>;
    FIREBASE_PROJECT_ID: z.ZodString;
    FIREBASE_CLIENT_EMAIL: z.ZodOptional<z.ZodString>;
    FIREBASE_PRIVATE_KEY: z.ZodOptional<z.ZodString>;
    GOOGLE_APPLICATION_CREDENTIALS: z.ZodOptional<z.ZodString>;
    FIREBASE_STORAGE_BUCKET: z.ZodDefault<z.ZodString>;
    JWT_SECRET: z.ZodDefault<z.ZodString>;
    RATE_LIMIT_WINDOW_MS: z.ZodDefault<z.ZodNumber>;
    RATE_LIMIT_MAX: z.ZodDefault<z.ZodNumber>;
    LOG_LEVEL: z.ZodDefault<z.ZodEnum<["error", "warn", "info", "http", "debug"]>>;
}, "strip", z.ZodTypeAny, {
    PORT: number;
    NODE_ENV: "development" | "production" | "test";
    CORS_ORIGINS: string;
    FIREBASE_PROJECT_ID: string;
    FIREBASE_STORAGE_BUCKET: string;
    JWT_SECRET: string;
    RATE_LIMIT_WINDOW_MS: number;
    RATE_LIMIT_MAX: number;
    LOG_LEVEL: "error" | "warn" | "info" | "http" | "debug";
    FIREBASE_CLIENT_EMAIL?: string | undefined;
    FIREBASE_PRIVATE_KEY?: string | undefined;
    GOOGLE_APPLICATION_CREDENTIALS?: string | undefined;
}, {
    FIREBASE_PROJECT_ID: string;
    PORT?: number | undefined;
    NODE_ENV?: "development" | "production" | "test" | undefined;
    CORS_ORIGINS?: string | undefined;
    FIREBASE_CLIENT_EMAIL?: string | undefined;
    FIREBASE_PRIVATE_KEY?: string | undefined;
    GOOGLE_APPLICATION_CREDENTIALS?: string | undefined;
    FIREBASE_STORAGE_BUCKET?: string | undefined;
    JWT_SECRET?: string | undefined;
    RATE_LIMIT_WINDOW_MS?: number | undefined;
    RATE_LIMIT_MAX?: number | undefined;
    LOG_LEVEL?: "error" | "warn" | "info" | "http" | "debug" | undefined;
}>;
export declare const env: {
    PORT: number;
    NODE_ENV: "development" | "production" | "test";
    CORS_ORIGINS: string;
    FIREBASE_PROJECT_ID: string;
    FIREBASE_STORAGE_BUCKET: string;
    JWT_SECRET: string;
    RATE_LIMIT_WINDOW_MS: number;
    RATE_LIMIT_MAX: number;
    LOG_LEVEL: "error" | "warn" | "info" | "http" | "debug";
    FIREBASE_CLIENT_EMAIL?: string | undefined;
    FIREBASE_PRIVATE_KEY?: string | undefined;
    GOOGLE_APPLICATION_CREDENTIALS?: string | undefined;
};
export type Env = z.infer<typeof envSchema>;
export {};
//# sourceMappingURL=env.d.ts.map