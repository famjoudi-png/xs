/**
 * Firebase Admin SDK Initialization
 * Uses Service Account credentials for server-side operations.
 * Falls back to GOOGLE_APPLICATION_CREDENTIALS for GCP-deployed environments.
 */
import { initializeApp, cert, getApps } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getAuth } from 'firebase-admin/auth';
import { getStorage } from 'firebase-admin/storage';
import { env } from './env.js';
import { logger } from './logger.js';
let app;
let db;
let auth;
export function initFirebase() {
    if (getApps().length > 0) {
        app = getApps()[0];
        db = getFirestore(app);
        auth = getAuth(app);
        return;
    }
    try {
        // Option 1: Explicit credentials from env vars
        if (env.FIREBASE_CLIENT_EMAIL && env.FIREBASE_PRIVATE_KEY) {
            app = initializeApp({
                credential: cert({
                    projectId: env.FIREBASE_PROJECT_ID,
                    clientEmail: env.FIREBASE_CLIENT_EMAIL,
                    // Replace escaped newlines in private key
                    privateKey: env.FIREBASE_PRIVATE_KEY.replace(/\\n/g, '\n'),
                }),
                storageBucket: env.FIREBASE_STORAGE_BUCKET || undefined,
            });
            logger.info('🔥 Firebase Admin initialized with service account credentials');
        }
        // Option 2: GOOGLE_APPLICATION_CREDENTIALS file path (GCP auto-detected)
        else if (env.GOOGLE_APPLICATION_CREDENTIALS) {
            app = initializeApp({
                projectId: env.FIREBASE_PROJECT_ID,
                storageBucket: env.FIREBASE_STORAGE_BUCKET || undefined,
            });
            logger.info('🔥 Firebase Admin initialized with GOOGLE_APPLICATION_CREDENTIALS');
        }
        // Option 3: Project ID only (for emulator or minimal setup)
        else {
            app = initializeApp({
                projectId: env.FIREBASE_PROJECT_ID,
                storageBucket: env.FIREBASE_STORAGE_BUCKET || undefined,
            });
            logger.warn('⚠️ Firebase Admin initialized with projectId only — limited functionality');
        }
        db = getFirestore(app);
        auth = getAuth(app);
        // Firestore settings
        db.settings({
            ignoreUndefinedProperties: true,
        });
        logger.info(`📦 Firestore connected to project: ${env.FIREBASE_PROJECT_ID}`);
    }
    catch (error) {
        logger.error('❌ Firebase Admin initialization failed:', error);
        throw error;
    }
}
export function getDb() {
    if (!db) {
        throw new Error('Firestore not initialized. Call initFirebase() first.');
    }
    return db;
}
export const getAdminDb = getDb;
export const initFirebaseAdmin = initFirebase;
export function getAdminAuth() {
    if (!auth) {
        throw new Error('Firebase Auth not initialized. Call initFirebase() first.');
    }
    return auth;
}
export function getFirebaseStorage() {
    if (!app) {
        throw new Error('Firebase App not initialized. Call initFirebase() first.');
    }
    return getStorage(app);
}
//# sourceMappingURL=firebase.js.map