/**
 * X Studio — Firebase ID Token verification (T-038 auth unification)
 *
 * Bridges the two auth worlds of the platform:
 *   - Next.js frontend signs in with Firebase Auth (Google / email-password)
 *   - Express API authorizes with its own JWT (authMiddleware.requireAuth)
 *
 * `POST /api/auth/firebase` exchanges a Firebase ID token for an Express JWT.
 *
 * firebase-admin can verify ID tokens using only the project id: the public
 * certificates are fetched from Google on first use, so no service-account
 * secret is required (and none is stored in the repo). If the Admin SDK or
 * the network is unavailable, verification degrades to `null` and the route
 * answers 503 — the frontend then keeps working in local-fallback mode.
 */

const PROJECT_ID =
  process.env.FIREBASE_PROJECT_ID ||
  process.env.NEXT_PUBLIC_FIREBASE_PROJECT_ID ||
  null;

let adminAuth = null;
let initError = null;

function getAdminAuth() {
  if (adminAuth || initError) return adminAuth;
  if (!PROJECT_ID) {
    initError = new Error('FIREBASE_PROJECT_ID is not configured');
    return null;
  }
  try {
    const admin = require('firebase-admin');
    if (admin.apps.length === 0) {
      admin.initializeApp({ projectId: PROJECT_ID });
    }
    adminAuth = admin.auth();
    return adminAuth;
  } catch (err) {
    initError = err;
    return null;
  }
}

/**
 * Verify a Firebase ID token.
 * @returns {Promise<{uid:string,email?:string,name?:string,picture?:string}>}
 * @throws when verification fails or the verifier is unavailable.
 */
async function verifyFirebaseIdToken(idToken) {
  const auth = getAdminAuth();
  if (!auth) {
    const err = new Error(
      'Firebase verifier unavailable: ' + (initError ? initError.message : 'not initialized')
    );
    err.code = 'FIREBASE_VERIFIER_UNAVAILABLE';
    throw err;
  }
  const decoded = await auth.verifyIdToken(idToken);
  return {
    uid: decoded.uid,
    email: decoded.email || undefined,
    name: decoded.name || undefined,
    picture: decoded.picture || undefined,
  };
}

module.exports = { verifyFirebaseIdToken, getAdminAuth };
