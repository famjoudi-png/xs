// Phase 12 — Conversations, History & Workspace Foundation Tests
// Run with: cd ai-studio-web; npx tsx tests/phase12/conversation.test.ts

class LocalStorageMock {
  private store: Record<string, string> = {};
  clear() { this.store = {}; }
  getItem(key: string) { return this.store[key] || null; }
  setItem(key: string, value: string) { this.store[key] = String(value); }
  removeItem(key: string) { delete this.store[key]; }
  get length() { return Object.keys(this.store).length; }
  key(index: number) { return Object.keys(this.store)[index] || null; }
}

if (typeof window === 'undefined') {
  (global as any).window = { localStorage: new LocalStorageMock() };
  (global as any).localStorage = (global as any).window.localStorage;
}

import { ConversationService } from '../../src/lib/ai/conversationService';

let pass = 0;
let fail = 0;

function check(name: string, ok: boolean) {
  console.log(`  [${ok ? 'PASS' : 'FAIL'}] ${name}`);
  if (ok) pass += 1; else fail += 1;
}

async function runTests() {
  console.log('\n=== Phase 12 — Conversation & History Foundation Tests ===\n');
  localStorage.clear();
  const service = new ConversationService();

  // 1. Create conversation
  const conv1 = service.createConversation('تست کمپین برند');
  check('1. Create Conversation', Boolean(conv1.id && conv1.title === 'تست کمپین برند'));

  // 2. List conversations
  const list1 = service.listConversations();
  check('2. List Conversations', list1.length === 1 && list1[0].id === conv1.id);

  // 3. Get conversation
  const fetched = service.getConversation(conv1.id);
  check('3. Get Conversation', Boolean(fetched && fetched.id === conv1.id));

  // 4. Rename conversation
  const renamed = service.renameConversation(conv1.id, 'عنوان جدید فارسی و انگلیسی X Studio');
  check('4. Rename Conversation', Boolean(renamed && renamed.title === 'عنوان جدید فارسی و انگلیسی X Studio'));

  // 5 & 16. Add User Message & Auto Title
  const convAuto = service.createConversation();
  console.log('CREATED AUTO ID:', convAuto.id, 'TITLE:', convAuto.title);
  const addRes = service.addMessage(convAuto.id, {
    id: 'msg-u1', role: 'user', content: 'برای برند ایکس استودیو یک کمپین نوروزی طراحی کن که جذاب باشد', timestamp: Date.now(),
  });
  console.log('ADD MESSAGE RESULT:', addRes ? 'SUCCESS' : 'NULL', 'NEW TITLE:', addRes?.title);
  const updatedAuto = service.getConversation(convAuto.id);
  console.log('GET CONVERSATION AUTO TITLE:', updatedAuto?.title);
  check('5 & 16. Auto Title Generation', Boolean(updatedAuto?.title.includes('کمپین نوروزی')));

  // 7 & 18. Add Assistant Message & Metadata
  service.addMessage(convAuto.id, {
    id: 'msg-a1', role: 'assistant', content: 'پاسخ استراتژیک...', timestamp: Date.now(),
    route: 'X_STUDIO_KNOWLEDGE', provider: 'qwen-local', model: 'qwen2.5:3b-instruct',
    sources: [{ title: 'X Studio Brand Guide', source: 'docs/brand.md', score: 0.95 }],
    toolsUsed: [{ toolId: 'calculator', result: { calc: '20M' } }],
    tokensUsed: 150,
  });
  const withAssistant = service.getConversation(convAuto.id);
  check('7 & 18. Assistant Message & Metadata', Boolean(withAssistant?.messages.length === 2 && withAssistant.messages[1].sources?.[0].title === 'X Studio Brand Guide'));

  // 8 & 11. Message Ordering & Refresh Recovery
  const serviceFresh = new ConversationService();
  const recovered = serviceFresh.getConversation(convAuto.id);
  check('8 & 11. Refresh Recovery & Ordering', Boolean(recovered && recovered.messages.length === 2 && recovered.messages[0].role === 'user'));

  // 12. Conversation A/B Isolation
  const convA = service.createConversation('موضوع A');
  const convB = service.createConversation('موضوع B');
  service.addMessage(convA.id, { id: 'a-msg', role: 'user', content: 'پیام A', timestamp: Date.now() });
  service.addMessage(convB.id, { id: 'b-msg', role: 'user', content: 'پیام B', timestamp: Date.now() });
  check('12. A/B Isolation', Boolean(service.getMessages(convA.id)[0].content === 'پیام A' && service.getMessages(convB.id)[0].content === 'پیام B'));

  // 5 & 13. Delete Conversation & Isolation
  const toDelete = service.createConversation('برای حذف');
  service.deleteConversation(toDelete.id);
  check('5 & 13. Delete Isolation', Boolean(service.getConversation(toDelete.id) === null && service.getConversation(convA.id) !== null));

  // 17. Search conversations
  const searchRes = service.searchConversations('کمپین نوروزی');
  check('17. Search Conversations', searchRes.length > 0);

  // 19 & 20. Malformed Data Recovery
  localStorage.setItem('ai-storage', JSON.stringify({ state: { conversations: [{ id: 'corrupt', title: null, messages: 'not-an-array' }] } }));
  const resilientService = new ConversationService();
  check('19 & 20. Malformed Data Recovery', Array.isArray(resilientService.listConversations()));

  // 21. Empty state & Clear
  const clearConv = service.createConversation('پاکسازی');
  service.addMessage(clearConv.id, { id: 'c1', role: 'user', content: 'تست', timestamp: Date.now() });
  service.clearConversation(clearConv.id);
  check('21. Empty State & Clear', service.getMessages(clearConv.id).length === 0);

  console.log(`\n--- Test Summary ---\nPassed: ${pass} / Failed: ${fail}`);
  if (fail === 0) {
    console.log('✅ All Phase 12 tests passed.');
    process.exit(0);
  } else {
    process.exit(1);
  }
}

runTests();
