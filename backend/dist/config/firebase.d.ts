/**
 * Firebase Admin SDK Initialization
 * Uses Service Account credentials for server-side operations.
 * Falls back to GOOGLE_APPLICATION_CREDENTIALS for GCP-deployed environments.
 */
import { type Firestore } from 'firebase-admin/firestore';
import { type Auth } from 'firebase-admin/auth';
export declare function initFirebase(): void;
export declare function getDb(): Firestore;
export declare const getAdminDb: typeof getDb;
export declare const initFirebaseAdmin: typeof initFirebase;
export declare function getAdminAuth(): Auth;
export declare function getFirebaseStorage(): import("firebase-admin/storage").Storage;
//# sourceMappingURL=firebase.d.ts.map