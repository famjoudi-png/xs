/**
 * X Studio Universal — Auth API Routes
 * POST /api/auth/login   → JWT issue (passkey or username/password)
 * POST /api/auth/register → create user (SuperAdmin only)
 * GET  /api/auth/me      → current user profile
 * GET  /api/auth/roles   → role/permission matrix
 */

const express = require('express');
const bcrypt = require('bcryptjs');
const router = express.Router();
const db = require('../db');
const config = require('../config');
const { ROLES, issueToken, verifyToken, extractToken, requireAuth, requireRole } = require('../middleware/authMiddleware');

// Seed default users once (bcrypt-hashed)
function ensureUsersSeeded() {
  if (!Array.isArray(db.data.users)) db.data.users = [];
  if (db.data.users.length === 0) {
    // Seed passwords are dev-only defaults; override via XSTUDIO_SEED_PASSWORD.
    // Never commit real credentials here (P2-1).
    const seedPassword = process.env.XSTUDIO_SEED_PASSWORD || 'dev-password';
    const seed = [
      { id: 'usr-1', username: 'peyman', displayName: 'پیمان جودی', role: 'SuperAdmin', password: seedPassword },
      { id: 'usr-2', username: 'admin', displayName: 'مدیر سامانه', role: 'Admin', password: seedPassword },
      { id: 'usr-3', username: 'pm', displayName: 'مدیر پروژه', role: 'PM', password: seedPassword }
    ];
    db.data.users = seed.map(({ password, ...rest }) => ({
      ...rest,
      passwordHash: bcrypt.hashSync(password, config.security.bcryptRounds),
      createdAt: new Date().toISOString()
    }));
    db.save();
    console.log('[XStudio Auth] Default users seeded (peyman/admin/pm — passwords via XSTUDIO_SEED_PASSWORD or dev default).');
  }
}
ensureUsersSeeded();

// ── Login (username+password OR legacy passkey) ──────────────
router.post('/login', (req, res) => {
  const { username, password, passkey } = req.body || {};

  // Legacy passkey path (backward compatible with CMS gate)
  if (!username && passkey) {
    if (passkey === db.data.settings.defaultPasskey) {
      const token = issueToken({ id: 'legacy-passkey', username: 'passkey-admin', role: 'Admin', displayName: 'Passkey Admin' });
      db.logAudit('AUTH_LOGIN', 'Passkey Admin', 'ورود موفق با Passkey سازمانی');
      return res.json({ success: true, token, role: 'Admin', user: { username: 'passkey-admin', role: 'Admin', displayName: 'Passkey Admin' } });
    }
    return res.status(401).json({ success: false, error: 'رمز عبور یا Passkey نامعتبر است.' });
  }

  if (!username || !password) {
    return res.status(400).json({ error: 'نام کاربری و رمز عبور الزامی است.' });
  }

  const user = db.data.users.find(u => u.username === String(username).toLowerCase());
  if (!user || !bcrypt.compareSync(password, user.passwordHash)) {
    db.logAudit('AUTH_LOGIN_FAILED', username, 'تلاش ناموفق ورود');
    return res.status(401).json({ error: 'نام کاربری یا رمز عبور اشتباه است.' });
  }

  const token = issueToken(user);
  db.logAudit('AUTH_LOGIN', user.displayName, `ورود موفق با نقش ${user.role}`);
  res.json({
    success: true,
    token,
    role: user.role,
    user: { id: user.id, username: user.username, role: user.role, displayName: user.displayName }
  });
});

// ── Register (SuperAdmin only) ───────────────────────────────
router.post('/register', requireAuth, requireRole('SuperAdmin'), (req, res) => {
  const { username, password, displayName, role } = req.body || {};
  if (!username || !password) return res.status(400).json({ error: 'نام کاربری و رمز عبور الزامی است.' });
  if (!ROLES[role] || role === 'SuperAdmin') return res.status(400).json({ error: 'نقش نامعتبر است. نقش‌های مجاز: ' + Object.keys(ROLES).filter(r => r !== 'SuperAdmin').join(', ') });

  if (db.data.users.some(u => u.username === String(username).toLowerCase())) {
    return res.status(409).json({ error: 'این نام کاربری قبلاً ثبت شده است.' });
  }

  const newUser = {
    id: `usr-${Date.now()}`,
    username: String(username).toLowerCase(),
    displayName: displayName || username,
    role,
    passwordHash: bcrypt.hashSync(password, config.security.bcryptRounds),
    createdAt: new Date().toISOString()
  };
  db.data.users.push(newUser);
  db.logAudit('AUTH_USER_CREATED', req.user.username, `کاربر ${newUser.username} با نقش ${role} ایجاد شد`);
  db.save();
  res.status(201).json({ success: true, user: { id: newUser.id, username: newUser.username, role: newUser.role, displayName: newUser.displayName } });
});

// ── Firebase → Express token exchange (T-038) ────────────────
// The Next.js frontend authenticates with Firebase; this endpoint trades a
// verified Firebase ID token for an Express JWT so requireAuth-protected
// writes (PUT /me, PUT /os/settings, …) work end-to-end.
// New Firebase users are created with the least-privilege Viewer role —
// an admin can promote them later via /register or direct role edit.
router.post('/firebase', async (req, res) => {
  const { idToken } = req.body || {};
  if (!idToken || typeof idToken !== 'string') {
    return res.status(400).json({ error: 'idToken الزامی است.' });
  }

  let profile;
  try {
    const { verifyFirebaseIdToken } = require('../services/firebaseAuth');
    profile = await verifyFirebaseIdToken(idToken);
  } catch (err) {
    if (err.code === 'FIREBASE_VERIFIER_UNAVAILABLE') {
      return res.status(503).json({ error: 'سرویس verify در دسترس نیست.', detail: err.message });
    }
    return res.status(401).json({ error: 'توکن Firebase نامعتبر یا منقضی است.' });
  }

  const username = (profile.email || profile.uid).toLowerCase();
  let user = db.data.users.find(u => u.username === username || u.firebaseUid === profile.uid);
  if (!user) {
    user = {
      id: `usr-fb-${profile.uid.slice(0, 12)}`,
      username,
      firebaseUid: profile.uid,
      displayName: profile.name || username.split('@')[0],
      email: profile.email,
      photoURL: profile.picture,
      role: 'Viewer',
      authProvider: 'firebase',
      createdAt: new Date().toISOString()
    };
    db.data.users.push(user);
    db.logAudit('AUTH_FIREBASE_USER_CREATED', username, 'کاربر جدید از مسیر Firebase ساخته شد');
  } else if (!user.firebaseUid) {
    user.firebaseUid = profile.uid;
    user.authProvider = user.authProvider || 'firebase';
  }
  db.save();

  const token = issueToken(user);
  db.logAudit('AUTH_FIREBASE_LOGIN', user.displayName, 'تبادل توکن Firebase → Express');
  res.json({
    success: true,
    token,
    role: user.role,
    user: { id: user.id, username: user.username, role: user.role, displayName: user.displayName, hubRole: user.hubRole }
  });
});

// ── Current user ─────────────────────────────────────────────
router.get('/me', requireAuth, (req, res) => {
  const perms = ROLES[req.user.role] || [];
  res.json({ user: req.user, permissions: perms });
});

// ── Update current user profile (Phase 19 / T-035) ───────────
// Only self-service fields are editable here; role/username/password
// changes stay behind /register (SuperAdmin) on purpose.
router.put('/me', requireAuth, (req, res) => {
  const { displayName, hubRole } = req.body || {};
  const user = db.data.users.find(u => u.id === req.user.id || u.username === req.user.username);
  if (!user) return res.status(404).json({ error: 'کاربر یافت نشد.' });

  if (typeof displayName === 'string' && displayName.trim()) {
    user.displayName = displayName.trim();
  }
  // hubRole is a UI-level label (hub assignment), independent of the
  // security `role` used for authorization.
  if (typeof hubRole === 'string') {
    user.hubRole = hubRole;
  }
  user.updatedAt = new Date().toISOString();
  db.logAudit('AUTH_PROFILE_UPDATED', user.username, 'به‌روزرسانی پروفایل کاربری');
  db.save();

  res.json({
    success: true,
    user: { id: user.id, username: user.username, role: user.role, displayName: user.displayName, hubRole: user.hubRole }
  });
});

// ── Token verification ───────────────────────────────────────
router.post('/verify', (req, res) => {
  const token = extractToken(req) || (req.body || {}).token;
  if (!token) return res.status(400).json({ error: 'توکن ارسال نشده است.' });
  const { valid, decoded, error } = verifyToken(token);
  if (!valid) return res.status(401).json({ valid: false, error });
  res.json({ valid: true, user: decoded });
});

// ── Role matrix (public — helps clients render role-aware UI) ─
router.get('/roles', (req, res) => {
  res.json({ roles: Object.keys(ROLES), matrix: ROLES });
});

module.exports = router;
