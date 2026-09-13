import { routeQuery, routeLabel, type QueryRoute } from '../src/lib/ai/queryRouter';
interface Case { query: string; expect: QueryRoute; note?: string; }
const cases: Case[] = [
  { query: 'X Studio چه سرویس هایی دارد؟', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'سرویس های ایکس استودیو چیست؟', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'Brand Agent در X Studio چیست؟', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'Hubهای اکوسیستم X Studio کدام اند؟', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'master blueprint چیست؟', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'Enterprise Architecture X Studio را توضیح بده', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'امروز قیمت دلار چقدر است؟', expect: 'WEB_REQUIRED' },
  { query: 'آخرین اخبار هوش مصنوعی چیست؟', expect: 'WEB_REQUIRED' },
  { query: 'latest news about OpenAI', expect: 'WEB_REQUIRED' },
  { query: 'current bitcoin price', expect: 'WEB_REQUIRED' },
  { query: 'قیمت بیت‌کوین الان چقدر است؟', expect: 'WEB_REQUIRED' },
  { query: 'قیمت دقیق خدمات X Studio در شهریور ۱۴۰۵ چقدر است؟', expect: 'X_STUDIO_KNOWLEDGE' },
  { query: 'X Studio در سال 2026 چه استراتژی ای داشته باشد؟', expect: 'HYBRID' },
  { query: 'استراتژی ایکس استودیو در سال 2026 چه باید باشد؟', expect: 'HYBRID' },
  { query: 'تفاوت RAM و VRAM چیست؟', expect: 'GENERAL_KNOWLEDGE' },
  { query: 'چگونه پایتون یاد بگیرم؟', expect: 'GENERAL_KNOWLEDGE' },
  { query: 'capital of France', expect: 'GENERAL_KNOWLEDGE' },
  { query: 'سلام', expect: 'NO_SEARCH' },
  { query: 'ممنون', expect: 'NO_SEARCH' },
  { query: 'خوبی؟', expect: 'NO_SEARCH' },
  { query: 'توضیح بده', expect: 'NO_SEARCH' },
  { query: 'ادامه بده', expect: 'NO_SEARCH' },
  { query: 'hi', expect: 'NO_SEARCH' },
];
let passed = 0; let failed = 0;
for (const c of cases) {
  const d = routeQuery(c.query);
  const ok = d.route === c.expect;
  if (ok) passed++; else failed++;
  console.log('[' + (ok ? 'PASS' : 'FAIL') + '] "' + c.query + '" -> ' + d.route + ' (expected ' + c.expect + ') flags=[' + d.matchedFlags.join(', ') + ']');
}
console.log('');
console.log('Total: ' + cases.length + ' | Passed: ' + passed + ' | Failed: ' + failed);
if (failed > 0) process.exit(1);
console.log('All router assertions passed.');
