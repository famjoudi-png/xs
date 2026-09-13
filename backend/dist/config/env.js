/**
 * Environment Configuration — Zod-validated
 * هر متغیر محیطی اینجا تعریف و اعتبارسنجی می‌شود.
 * اگر چیزی کم باشد، سرور با پیغام واضح فارسی بالا نمی‌آید.
 */
import 'dotenv/config';
import { z } from 'zod';
const envSchema = z.object({
    // Server
    PORT: z.coerce.number().default(5000),
    NODE_ENV: z.enum(['development', 'production', 'test']).default('development'),
    // CORS
    CORS_ORIGINS: z.string().default('http://localhost:3000,http://localhost:3001,http://localhost:5000'),
    // Firebase Admin
    FIREBASE_PROJECT_ID: z.string().min(1, 'FIREBASE_PROJECT_ID الزامی است'),
    FIREBASE_CLIENT_EMAIL: z.string().email('FIREBASE_CLIENT_EMAIL باید ایمیل معتبر باشد').optional(),
    FIREBASE_PRIVATE_KEY: z.string().optional(),
    GOOGLE_APPLICATION_CREDENTIALS: z.string().optional(),
    // Firebase Storage
    FIREBASE_STORAGE_BUCKET: z.string().default(''),
    // JWT (for API tokens — separate from Firebase Auth)
    JWT_SECRET: z.string().min(16, 'JWT_SECRET باید حداقل ۱۶ کاراکتر باشد').default('xstudio-dev-secret-change-me'),
    // Rate Limiting
    RATE_LIMIT_WINDOW_MS: z.coerce.number().default(60_000),
    RATE_LIMIT_MAX: z.coerce.number().default(100),
    // Logging
    LOG_LEVEL: z.enum(['error', 'warn', 'info', 'http', 'debug']).default('info'),
});
function loadEnv() {
    const result = envSchema.safeParse(process.env);
    if (!result.success) {
        console.error('\n❌ خطای پیکربندی محیطی (Environment Configuration Error):');
        for (const issue of result.error.issues) {
            console.error(`   → ${issue.path.join('.')}: ${issue.message}`);
        }
        console.error('\nفایل .env را بررسی کنید.\n');
        process.exit(1);
    }
    return result.data;
}
export const env = loadEnv();
//# sourceMappingURL=env.js.map