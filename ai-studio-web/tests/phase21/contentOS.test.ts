import {
  validateBrief,
  CHANNEL_WORD_LIMITS,
  runBrandGuard,
  formatGuardResult,
  buildContentPrompt,
  buildSocialPrompt,
  buildCaseStudyPrompt,
  buildQuickPrompt,
  runContentPipeline,
  type ContentBrief,
  type KnowledgeChunk,
} from '../../src/lib/content';

let passed = 0;
let failed = 0;

function assert(condition: boolean, name: string) {
  if (condition) {
    passed++;
    console.log(`[PASS] ${name}`);
  } else {
    failed++;
    console.log(`[FAIL] ${name}`);
  }
}

async function runTests() {
  console.log('\n=== Phase 21: Content OS Engine Tests ===\n');

  // 1. Brief Validation
  const validBrief: ContentBrief = {
    hub: 'X Media',
    channel: 'اینستاگرام',
    objective: 'معرفی خدمات جدید هوش مصنوعی ایکس استودیو به مخاطبان',
    tone: 'آموزشی',
  };
  const vErrors = validateBrief(validBrief);
  assert(vErrors.length === 0, 'Valid brief passes validation with 0 errors');

  const invalidBrief = {
    hub: 'X Media',
    channel: 'وب',
    objective: 'کوتاه',
  } as ContentBrief;
  const invErrors = validateBrief(invalidBrief);
  assert(invErrors.length > 0, 'Invalid brief produces validation errors');

  assert(CHANNEL_WORD_LIMITS['اینستاگرام'][0] === 80, 'Channel word limit min defined');
  assert(CHANNEL_WORD_LIMITS['اینستاگرام'][1] === 220, 'Channel word limit max defined');

  // 2. Brand Guard
  const goodCopy = `
راهبردی ایکس استودیو در حوزه طراحی وب هوشمند.
طبق گزارش [سند: آمار رشد ۱۴۰۲]، بازدهی سیستم‌های مبتنی بر داده تا ۳۵٪ افزایش می‌یابد.
در این راهکار حرفه‌ای، تمام الزامات پیاده‌سازی شده‌اند.
  `.repeat(5);

  const bgPass = runBrandGuard(goodCopy, 'اینستاگرام');
  assert(bgPass.passed === true, 'Valid copy passes Brand Guard with score >= 80');
  assert(bgPass.score >= 80, `Brand Guard score is high (${bgPass.score})`);

  const badCopy = 'این محصول رقیب ما بهترین در جهان و ارزان‌تر است.';
  const bgFail = runBrandGuard(badCopy, 'وب');
  assert(bgFail.passed === false, 'Copy with forbidden terms fails Brand Guard');

  const fmt = formatGuardResult(bgPass);
  assert(fmt.includes('امتیاز برند گارد'), 'formatGuardResult returns readable Persian string');

  // 3. Prompt Templates
  const mockChunk: KnowledgeChunk = {
    title: 'اصول طراحی',
    section: 'بخش ۱',
    content: 'محتوای آموزشی پایگاه دانش ایکس استودیو',
  };

  const mainPrompt = buildContentPrompt(validBrief, [mockChunk]);
  assert(mainPrompt.includes('X Media'), 'Main content prompt includes hub name');
  assert(mainPrompt.includes('اصول طراحی'), 'Main content prompt includes RAG context title');

  const socialPrompt = buildSocialPrompt(validBrief, [mockChunk]);
  assert(socialPrompt.includes('اینستاگرام'), 'Social prompt includes channel');

  const caseStudyPrompt = buildCaseStudyPrompt(validBrief, [mockChunk], 'پروژه مشتری A');
  assert(caseStudyPrompt.includes('پروژه مشتری A'), 'Case study prompt includes project title');

  const quickPrompt = buildQuickPrompt('X Media', 'وب', 'تست سریع');
  assert(quickPrompt.includes('تست سریع'), 'Quick prompt includes objective');

  // 4. Pipeline Execution (Invalid brief abort)
  const invalidRes = await runContentPipeline(invalidBrief);
  assert(invalidRes.ok === false, 'Pipeline rejects invalid brief');
  if (!invalidRes.ok) {
    assert(invalidRes.error.stage === 'validating', 'Invalid brief error occurs at validating stage');
  }

  console.log(`\nTotal: ${passed + failed} | Passed: ${passed} | Failed: ${failed}\n`);
  if (failed > 0) process.exit(1);
}

runTests().catch((err) => {
  console.error('Unhandled error in contentOS test suite:', err);
  process.exit(1);
});
