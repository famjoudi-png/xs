/**
 * Firestore Collection Names — Single source of truth
 */
export const Collections = {
  LEADS: 'leads',
  PROJECTS: 'projects',
  HUBS: 'hubs',
  SERVICES: 'services',
  AGENTS: 'agents',
  USERS: 'users',
  CMS_SCHEMAS: 'cms_schemas',
  CMS_RECORDS: 'cms_records',
  CRM_CONTACTS: 'crm_contacts',
  CRM_ACTIVITIES: 'crm_activities',
  ERP_INVOICES: 'erp_invoices',
  ERP_OKRS: 'erp_okrs',
  ERP_TEAM: 'erp_team',
  ERP_VENDORS: 'erp_vendors',
  NEXUS_PARTNERS: 'nexus_partners',
  KNOWLEDGE_DOCS: 'knowledge_docs',
  SOPS: 'sops',
  PROMPTS: 'prompts',
  AUDIT_LOGS: 'audit_logs',
  SETTINGS: 'settings',
  NOTIFICATIONS: 'notifications',
} as const;

export type CollectionName = typeof Collections[keyof typeof Collections];

/**
 * Project phases (0-14) with Persian labels
 */
export const PROJECT_PHASES = [
  { phase: 0, nameFa: 'دریافت درخواست', nameEn: 'Lead Intake', gate: null },
  { phase: 1, nameFa: 'کشف و تحقیق', nameEn: 'Discovery', gate: 'G1_Discovery' },
  { phase: 2, nameFa: 'تحقیق و رقبا', nameEn: 'Research', gate: null },
  { phase: 3, nameFa: 'استراتژی', nameEn: 'Strategy', gate: 'G2_Strategy' },
  { phase: 4, nameFa: 'مودبورد و جهت خلاق', nameEn: 'Moodboard', gate: 'G3_Creative' },
  { phase: 5, nameFa: 'سناریو و اسکریپت', nameEn: 'Script', gate: 'G4_Script' },
  { phase: 6, nameFa: 'پری‌پروداکشن', nameEn: 'Pre-Production', gate: 'G5_ProductionReady' },
  { phase: 7, nameFa: 'تولید', nameEn: 'Production', gate: 'G6_ProductionReview' },
  { phase: 8, nameFa: 'پست‌پروداکشن', nameEn: 'Post-Production', gate: 'G7_PostProduction' },
  { phase: 9, nameFa: 'کنترل کیفیت', nameEn: 'QA', gate: 'G8_QA' },
  { phase: 10, nameFa: 'تأیید مشتری', nameEn: 'Client Approval', gate: 'G9_ClientApproval' },
  { phase: 11, nameFa: 'انتشار', nameEn: 'Distribution', gate: null },
  { phase: 12, nameFa: 'گزارش و تحلیل', nameEn: 'Analytics', gate: null },
  { phase: 13, nameFa: 'استخراج دانش', nameEn: 'Knowledge Capture', gate: 'G10_Knowledge' },
  { phase: 14, nameFa: 'بهبود مستمر', nameEn: 'Continuous Improvement', gate: null },
] as const;

/**
 * Pipeline stages for CRM
 */
export const PIPELINE_STAGES = [
  'new', 'qualified', 'proposal', 'negotiation', 'won', 'lost',
] as const;

export type PipelineStage = typeof PIPELINE_STAGES[number];

/**
 * Roles & Permissions Matrix
 */
export const ROLES = ['admin', 'manager', 'editor', 'viewer'] as const;
export type UserRole = typeof ROLES[number];

export const PERMISSIONS = {
  LEADS_READ: 'leads:read',
  LEADS_WRITE: 'leads:write',
  LEADS_DELETE: 'leads:delete',

  PROJECTS_READ: 'projects:read',
  PROJECTS_WRITE: 'projects:write',
  PROJECTS_DELETE: 'projects:delete',
  PROJECTS_ADVANCE: 'projects:advance',

  CMS_READ: 'cms:read',
  CMS_WRITE: 'cms:write',
  CMS_PUBLISH: 'cms:publish',

  ERP_READ: 'erp:read',
  ERP_WRITE: 'erp:write',

  USERS_MANAGE: 'users:manage',
  AUDIT_READ: 'audit:read',
} as const;

export type Permission = typeof PERMISSIONS[keyof typeof PERMISSIONS];

export const ROLE_PERMISSIONS: Record<UserRole, Permission[]> = {
  admin: Object.values(PERMISSIONS),
  manager: [
    PERMISSIONS.LEADS_READ,
    PERMISSIONS.LEADS_WRITE,
    PERMISSIONS.PROJECTS_READ,
    PERMISSIONS.PROJECTS_WRITE,
    PERMISSIONS.PROJECTS_ADVANCE,
    PERMISSIONS.CMS_READ,
    PERMISSIONS.CMS_WRITE,
    PERMISSIONS.CMS_PUBLISH,
    PERMISSIONS.ERP_READ,
    PERMISSIONS.ERP_WRITE,
    PERMISSIONS.AUDIT_READ,
  ],
  editor: [
    PERMISSIONS.LEADS_READ,
    PERMISSIONS.LEADS_WRITE,
    PERMISSIONS.PROJECTS_READ,
    PERMISSIONS.PROJECTS_WRITE,
    PERMISSIONS.CMS_READ,
    PERMISSIONS.CMS_WRITE,
  ],
  viewer: [
    PERMISSIONS.LEADS_READ,
    PERMISSIONS.PROJECTS_READ,
    PERMISSIONS.CMS_READ,
    PERMISSIONS.ERP_READ,
  ],
};

