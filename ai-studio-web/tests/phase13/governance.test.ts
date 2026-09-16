/**
 * X Studio — Phase 13.1 Governance, RBAC, Audit Log & Analytics Test Suite
 */

import assert from 'node:assert';
import { ROLE_PERMISSIONS, VALID_ROLES, UserIdentity, getRolePermissions, isValidRole } from '../../src/lib/security/rbac';
import { hasPermission, enforcePermission, validateRoleChange } from '../../src/lib/security/guard';
import { logAuditEvent, getAuditLogs, sanitizeAuditMetadata, clearAuditLogsForTesting } from '../../src/lib/audit/auditService';
import { trackAnalyticsEvent, trackMetric, getAnalyticsSummary, clearAnalyticsForTesting } from '../../src/lib/analytics/analyticsService';
import { getAIOrchestrator } from '../../src/lib/ai/orchestrator';
import { retrieveXStudioKnowledge } from '../../src/lib/rag/retriever';
import { getTool, listTools } from '../../src/lib/tools/toolRegistry';
import { getAIProvider, listProviders } from '../../src/lib/ai/providerRegistry';
import { conversationService } from '../../src/lib/ai/conversationService';

async function runGovernanceTests() {
  console.log('🧪 Starting Phase 13.1 Governance & RBAC Test Suite...\n');

  clearAuditLogsForTesting();
  clearAnalyticsForTesting();

  const viewer: UserIdentity = { id: 'usr-viewer', name: 'Viewer', role: 'VIEWER' };
  const admin: UserIdentity = { id: 'usr-admin', name: 'Admin', role: 'SUPER_ADMIN' };
  const editor: UserIdentity = { id: 'usr-editor', name: 'Editor', role: 'EDITOR' };

  assert(hasPermission(viewer, 'cms.read') === true, 'T1: Viewer can read CMS');
  assert(hasPermission(viewer, 'settings.write') === false && hasPermission(admin, 'settings.write') === true, 'T2: Settings write');
  assert(hasPermission(viewer, 'settings.read') === true, 'T3: Settings read');
  assert(hasPermission(admin, 'security.read') === true, 'T4: Security read');
  assert(isValidRole('SUPER_ADMIN') && !isValidRole('HACKER'), 'T5: Role validation');

  const managerPerms = getRolePermissions('MANAGER');
  assert(managerPerms.includes('cms.write') && !managerPerms.includes('audit.read'), 'T6: Manager permissions');
  assert(enforcePermission(null, 'knowledge.write').allowed === false, 'T7: Null user rejected');
  assert(validateRoleChange(editor, 'SUPER_ADMIN').allowed === false, 'T8: Privilege escalation blocked');
  assert(hasPermission(viewer, 'knowledge.read') === true, 'T9: Knowledge read allowed');
  assert(hasPermission(viewer, 'knowledge.write') === false && hasPermission(admin, 'knowledge.write') === true, 'T10: Knowledge write protected');

  assert(hasPermission(admin, 'knowledge.delete') === true, 'T11: Knowledge delete protected');
  assert(hasPermission(viewer, 'ai.read') === true, 'T12: Provider read allowed');
  assert(hasPermission(viewer, 'ai.configure') === false, 'T13: Provider config protected');
  assert(hasPermission(admin, 'ai.configure') === true, 'T14: Model config allowed for admin');
  assert(hasPermission(viewer, 'tools.read') === true, 'T15: Tool read allowed');

  assert(hasPermission(viewer, 'tools.configure') === false, 'T16: Tool config protected');
  assert(hasPermission(viewer, 'conversations.read') === true, 'T17: Conversation read allowed');
  assert(hasPermission(admin, 'conversations.manage') === true, 'T18: Conversation manage allowed for admin');
  assert(hasPermission({ id: 'u', name: 'M', role: 'MANAGER' }, 'conversations.manage') === true, 'T19: Manager conversation manage');

  const event = await logAuditEvent({ userId: admin.id, action: 'SETTING_CHANGED', resource: 'Settings', result: 'SUCCESS' });
  assert(event.id.startsWith('audit-') && getAuditLogs().length === 1, 'T20: Audit event created');
  assert(enforcePermission({ id: 'u', name: 'U', role: 'BAD' as any }, 'cms.read').code === 'INVALID_ROLE', 'T21: Invalid role handling');
  assert(enforcePermission(undefined, 'security.read').allowed === false, 'T22: Undefined user denied');

  const sanitized = sanitizeAuditMetadata({ apiKey: 'sk-12345', password: 'sec', name: 'x' });
  assert(sanitized?.apiKey === '[REDACTED]' && sanitized?.password === '[REDACTED]' && sanitized?.name === 'x', 'T23: Secrets redacted');

  trackAnalyticsEvent('ai_req', { q: 'hi' });
  trackMetric('lat', 100);
  assert(getAnalyticsSummary().totalEventsCount === 1, 'T24: Analytics tracked');
  assert(VALID_ROLES.length === 5, 'T25: 5 core roles present');

  // Regression tests
  assert(getAIOrchestrator() !== undefined, 'T26: Orchestrator functional');
  const rag = await retrieveXStudioKnowledge('استودیو', 2);
  assert(Array.isArray(rag), 'T27: RAG functional');
  assert(getTool('calculator') !== undefined, 'T28: Calculator tool functional');
  assert(getAIProvider() !== undefined, 'T28: AI provider functional');
  assert(listProviders().length > 0, 'T29: Provider registry functional');

  const conv = conversationService.createConversation('Gov Test');
  assert(conv.id !== undefined && conv.title === 'Gov Test', 'T30: ConversationService functional');

  console.log('✅ ALL 30 GOVERNANCE & REGRESSION TESTS PASSED!');
}

runGovernanceTests().catch((err) => {
  console.error('❌ Governance test failed:', err);
  process.exit(1);
});
