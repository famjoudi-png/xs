/**
 * Zod Schemas — All entity models defined here
 * Used for both validation and TypeScript type inference
 */

import { z } from 'zod';

// ─── Common ────────────────────────────────────────────

export const timestampSchema = z.object({
  createdAt: z.coerce.date().default(() => new Date()),
  updatedAt: z.coerce.date().default(() => new Date()),
});

// ─── Lead ──────────────────────────────────────────────

export const leadCreateSchema = z.object({
  contactName: z.string().min(2, 'نام حداقل ۲ کاراکتر'),
  email: z.string().email('ایمیل نامعتبر'),
  phone: z.string().optional(),
  company: z.string().optional(),
  serviceFamily: z.string().min(1, 'خانواده خدماتی الزامی است'),
  projectTitle: z.string().optional(),
  budgetTier: z.enum(['starter', 'growth', 'enterprise', 'custom']).optional(),
  budgetEstimateUsd: z.number().positive().optional(),
  notes: z.string().optional(),
  source: z.enum(['website', 'referral', 'social', 'direct', 'other']).default('website'),
});

export const leadSchema = leadCreateSchema.extend({
  id: z.string(),
  code: z.string(),
  pipelineStage: z.enum(['new', 'qualified', 'proposal', 'negotiation', 'won', 'lost']).default('new'),
  probability: z.number().min(0).max(100).default(10),
  assignedTo: z.string().optional(),
  expectedCloseDate: z.coerce.date().optional(),
  lostReason: z.string().optional(),
  convertedProjectId: z.string().optional(),
  ...timestampSchema.shape,
});

export type Lead = z.infer<typeof leadSchema>;
export type LeadCreate = z.infer<typeof leadCreateSchema>;

// ─── Project ───────────────────────────────────────────

export const projectCreateSchema = z.object({
  title: z.string().min(2),
  hubId: z.string().optional(),
  clientName: z.string().optional(),
  description: z.string().optional(),
  tags: z.array(z.string()).default([]),
});

export const projectSchema = projectCreateSchema.extend({
  id: z.string(),
  code: z.string(),
  phase: z.number().min(0).max(14).default(0),
  status: z.enum(['draft', 'active', 'on_hold', 'blocked', 'delivered', 'closed', 'archived']).default('draft'),
  healthScore: z.number().min(0).max(100).default(50),
  completionProgress: z.number().min(0).max(100).default(0),
  ownerId: z.string().optional(),
  leadCode: z.string().optional(),
  gateApprovals: z.array(z.object({
    gateId: z.string(),
    approvedBy: z.string(),
    approvedAt: z.coerce.date(),
    criteria: z.record(z.boolean()),
  })).default([]),
  tasks: z.array(z.object({
    id: z.string(),
    title: z.string(),
    status: z.enum(['todo', 'in_progress', 'done', 'blocked']),
    assignedTo: z.string().optional(),
    dueDate: z.coerce.date().optional(),
  })).default([]),
  milestones: z.array(z.object({
    id: z.string(),
    title: z.string(),
    dueDate: z.coerce.date().optional(),
    completed: z.boolean().default(false),
  })).default([]),
  starred: z.boolean().default(false),
  ...timestampSchema.shape,
});

export type Project = z.infer<typeof projectSchema>;
export type ProjectCreate = z.infer<typeof projectCreateSchema>;

// ─── Hub ───────────────────────────────────────────────

export const hubSchema = z.object({
  id: z.string(),
  code: z.string(),
  nameFa: z.string(),
  nameEn: z.string(),
  domain: z.string(),
  description: z.string(),
  services: z.array(z.string()),
  leadAgent: z.string(),
  color: z.string(),
  activeProjects: z.number().default(0),
});

export type Hub = z.infer<typeof hubSchema>;

// ─── AI Agents ─────────────────────────────────────────

export const agentSchema = z.object({
  id: z.string(),
  name: z.string(),
  role: z.string(),
  hubCode: z.string(),
  avatar: z.string().optional(),
  model: z.string().optional(),
  capabilities: z.array(z.string()).default([]),
  status: z.enum(['active', 'idle', 'training', 'offline']).default('active'),
  description: z.string().optional(),
  systemPrompt: z.string().optional(),
  lastActiveAt: z.coerce.date().optional(),
});

export type Agent = z.infer<typeof agentSchema>;

// ─── Knowledge / SOPs / Prompts ────────────────────────

export const sopSchema = z.object({
  id: z.string(),
  title: z.string(),
  hubCode: z.string().optional(),
  phase: z.number().optional(),
  content: z.string(),
  version: z.string().default('1.0'),
  tags: z.array(z.string()).default([]),
  updatedAt: z.coerce.date().default(() => new Date()),
});

export type SOP = z.infer<typeof sopSchema>;

export const promptSchema = z.object({
  id: z.string(),
  title: z.string(),
  category: z.string(),
  hubCode: z.string().optional(),
  promptText: z.string(),
  variables: z.array(z.string()).default([]),
  modelRecommendation: z.string().optional(),
  tags: z.array(z.string()).default([]),
});

export type Prompt = z.infer<typeof promptSchema>;

export const knowledgeDocSchema = z.object({
  id: z.string(),
  title: z.string(),
  category: z.string().optional(),
  content: z.string(),
  hubCode: z.string().optional(),
  tags: z.array(z.string()).default([]),
  createdAt: z.coerce.date().default(() => new Date()),
  updatedAt: z.coerce.date().default(() => new Date()),
});

export type KnowledgeDoc = z.infer<typeof knowledgeDocSchema>;

// ─── CRM Contact ───────────────────────────────────────

export const crmContactCreateSchema = z.object({
  name: z.string().min(2),
  email: z.string().email(),
  phone: z.string().optional(),
  company: z.string().optional(),
  tags: z.array(z.string()).default([]),
  source: z.enum(['website', 'referral', 'social', 'direct', 'other']).default('direct'),
  notes: z.string().optional(),
});

export const crmContactSchema = crmContactCreateSchema.extend({
  id: z.string(),
  status: z.enum(['active', 'inactive', 'blocked']).default('active'),
  assignedTo: z.string().optional(),
  lastContactAt: z.coerce.date().optional(),
  ...timestampSchema.shape,
});

export type CRMContact = z.infer<typeof crmContactSchema>;
export type CRMContactCreate = z.infer<typeof crmContactCreateSchema>;

// ─── CRM Activity ──────────────────────────────────────

export const crmActivityCreateSchema = z.object({
  contactId: z.string(),
  type: z.enum(['call', 'meeting', 'email', 'note', 'task']),
  title: z.string().min(1),
  note: z.string().optional(),
  dueAt: z.coerce.date().optional(),
});

export const crmActivitySchema = crmActivityCreateSchema.extend({
  id: z.string(),
  completedAt: z.coerce.date().optional(),
  createdBy: z.string().optional(),
  ...timestampSchema.shape,
});

export type CRMActivity = z.infer<typeof crmActivitySchema>;
export type CRMActivityCreate = z.infer<typeof crmActivityCreateSchema>;

// ─── CMS Schema ────────────────────────────────────────

export const cmsFieldSchema = z.object({
  name: z.string(),
  type: z.enum(['text', 'richtext', 'number', 'boolean', 'date', 'select', 'multiselect', 'media', 'reference', 'json', 'slug']),
  required: z.boolean().default(false),
  options: z.array(z.string()).optional(), // for select/multiselect
  defaultValue: z.unknown().optional(),
});

export const cmsSchemaCreateSchema = z.object({
  name: z.string().min(2),
  slug: z.string().min(2).regex(/^[a-z0-9-]+$/, 'slug فقط حروف کوچک، عدد و خط تیره'),
  description: z.string().optional(),
  fields: z.array(cmsFieldSchema).min(1, 'حداقل یک فیلد الزامی است'),
});

export const cmsSchemaSchema = cmsSchemaCreateSchema.extend({
  id: z.string(),
  createdBy: z.string().optional(),
  ...timestampSchema.shape,
});

export type CMSSchema = z.infer<typeof cmsSchemaSchema>;
export type CMSSchemaCreate = z.infer<typeof cmsSchemaCreateSchema>;

// ─── CMS Record ────────────────────────────────────────

export const cmsRecordCreateSchema = z.object({
  schemaSlug: z.string(),
  data: z.record(z.unknown()),
  slug: z.string().optional(),
});

export const cmsRecordSchema = cmsRecordCreateSchema.extend({
  id: z.string(),
  status: z.enum(['draft', 'review', 'published', 'archived']).default('draft'),
  publishedAt: z.coerce.date().optional(),
  authorId: z.string().optional(),
  version: z.number().default(1),
  ...timestampSchema.shape,
});

export type CMSRecord = z.infer<typeof cmsRecordSchema>;
export type CMSRecordCreate = z.infer<typeof cmsRecordCreateSchema>;

// ─── ERP Invoice ───────────────────────────────────────

export const erpInvoiceCreateSchema = z.object({
  projectId: z.string().optional(),
  clientName: z.string(),
  items: z.array(z.object({
    description: z.string(),
    quantity: z.number().positive(),
    unitPrice: z.number().positive(),
  })).min(1),
  currency: z.enum(['IRR', 'USD', 'EUR']).default('IRR'),
  dueAt: z.coerce.date(),
  notes: z.string().optional(),
});

export const erpInvoiceSchema = erpInvoiceCreateSchema.extend({
  id: z.string(),
  invoiceNumber: z.string(),
  totalAmount: z.number(),
  paidAmount: z.number().default(0),
  status: z.enum(['draft', 'sent', 'partial', 'paid', 'overdue', 'cancelled']).default('draft'),
  issuedAt: z.coerce.date().default(() => new Date()),
  payments: z.array(z.object({
    amount: z.number().positive(),
    method: z.string(),
    paidAt: z.coerce.date(),
    note: z.string().optional(),
  })).default([]),
  ...timestampSchema.shape,
});

export type ERPInvoice = z.infer<typeof erpInvoiceSchema>;
export type ERPInvoiceCreate = z.infer<typeof erpInvoiceCreateSchema>;

// ─── ERP OKRs ──────────────────────────────────────────

export const erpOKRCreateSchema = z.object({
  title: z.string().min(2),
  quarter: z.string().min(2),
  keyResults: z.array(z.object({
    id: z.string(),
    title: z.string().min(2),
    target: z.number().positive(),
    current: z.number().default(0),
    unit: z.string().default('%'),
  })).default([]),
  ownerId: z.string().optional(),
});

export const erpOKRSchema = erpOKRCreateSchema.extend({
  id: z.string(),
  progress: z.number().min(0).max(100).default(0),
  status: z.enum(['on_track', 'at_risk', 'behind', 'completed']).default('on_track'),
  ...timestampSchema.shape,
});

export type ERPOKR = z.infer<typeof erpOKRSchema>;
export type ERPOKRCreate = z.infer<typeof erpOKRCreateSchema>;

// ─── ERP Vendors & Nexus Partners ──────────────────────

export const erpVendorCreateSchema = z.object({
  name: z.string().min(2),
  category: z.string().min(2),
  contactPerson: z.string().optional(),
  email: z.string().email().optional(),
  phone: z.string().optional(),
  notes: z.string().optional(),
});

export const erpVendorSchema = erpVendorCreateSchema.extend({
  id: z.string(),
  status: z.enum(['active', 'inactive']).default('active'),
  ...timestampSchema.shape,
});

export type ERPVendor = z.infer<typeof erpVendorSchema>;
export type ERPVendorCreate = z.infer<typeof erpVendorCreateSchema>;

export const nexusPartnerCreateSchema = z.object({
  name: z.string().min(2),
  domain: z.string().min(2),
  tier: z.enum(['strategic', 'technology', 'creative', 'affiliate']).default('strategic'),
  contactEmail: z.string().email().optional(),
  sharePercent: z.number().min(0).max(100).optional(),
});

export const nexusPartnerSchema = nexusPartnerCreateSchema.extend({
  id: z.string(),
  status: z.enum(['active', 'pending', 'inactive']).default('active'),
  ...timestampSchema.shape,
});

export type NexusPartner = z.infer<typeof nexusPartnerSchema>;
export type NexusPartnerCreate = z.infer<typeof nexusPartnerCreateSchema>;

// ─── Audit Log ─────────────────────────────────────────

export const auditLogSchema = z.object({
  id: z.string(),
  userId: z.string(),
  userEmail: z.string().optional(),
  action: z.enum(['create', 'update', 'delete', 'login', 'logout', 'export', 'publish', 'advance_phase', 'role_change']),
  entity: z.string(),
  entityId: z.string(),
  changes: z.record(z.unknown()).optional(),
  ipAddress: z.string().optional(),
  timestamp: z.coerce.date().default(() => new Date()),
});

export type AuditLog = z.infer<typeof auditLogSchema>;

// ─── User Profile & RBAC ───────────────────────────────

export const userRoleSchema = z.enum(['admin', 'manager', 'editor', 'viewer']);

export const userProfileSchema = z.object({
  id: z.string(), // Firebase Auth UID
  email: z.string().email(),
  displayName: z.string().optional(),
  photoURL: z.string().optional(),
  role: userRoleSchema.default('viewer'),
  isActive: z.boolean().default(true),
  lastLoginAt: z.coerce.date().optional(),
  ...timestampSchema.shape,
});

export const userUpdateRoleSchema = z.object({
  targetUid: z.string().min(1, 'targetUid الزامی است'),
  role: userRoleSchema,
});

export type UserProfile = z.infer<typeof userProfileSchema>;
export type UserUpdateRole = z.infer<typeof userUpdateRoleSchema>;

