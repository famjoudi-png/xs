/**
 * X Studio Universal — Validation Middleware (Zod)
 * Request validation schemas for all write endpoints
 */

const { z } = require('zod');

// Common schemas
const schemas = {
  // Lead intake
  leadCreate: z.object({
    clientName: z.string().min(2).max(100),
    contactPerson: z.string().min(2).max(100).optional(),
    email: z.string().email(),
    phone: z.string().max(30).optional(),
    projectTitle: z.string().min(5).max(200),
    selectedHubs: z.array(z.string()).min(1).optional(),
    budgetTier: z.string().max(100).optional(),
    urgency: z.string().max(50).optional(),
    notes: z.string().max(2000).optional()
  }),

  // Project advance
  projectAdvance: z.object({
    approvedBy: z.string().min(2).max(100),
    notes: z.string().max(1000).optional()
  }),

  // Task create/update
  taskCreate: z.object({
    title: z.string().min(3).max(200),
    status: z.enum(['todo', 'in_progress', 'done', 'blocked']).default('todo'),
    assignee: z.string().max(100).optional()
  }),
  taskUpdate: z.object({
    title: z.string().min(3).max(200).optional(),
    status: z.enum(['todo', 'in_progress', 'done', 'blocked']).optional(),
    assignee: z.string().max(100).optional()
  }).refine(obj => Object.keys(obj).length > 0, { message: 'At least one field required' }),

  // CMS schemas
  cmsSchemaCreate: z.object({
    title: z.string().min(3).max(100),
    slug: z.string().min(2).max(50).regex(/^[a-z0-9-]+$/),
    fields: z.array(z.object({
      name: z.string().min(1).max(50),
      label: z.string().min(1).max(100),
      type: z.enum(['string', 'text', 'markdown', 'select', 'array', 'number', 'boolean', 'date']),
      required: z.boolean().default(false),
      options: z.array(z.string()).optional()
    })).min(1)
  }),

  cmsRecordCreate: z.object({
    title: z.string().min(3).max(200),
    schemaSlug: z.string().min(2).max(50),
    summary: z.string().max(500).optional(),
    content: z.string().optional(),
    author: z.string().max(100).optional(),
    status: z.enum(['draft', 'published', 'archived']).default('draft'),
    tags: z.array(z.string()).optional(),
    coverImage: z.string().url().optional()
  }),

  // ERP finance
  invoiceCreate: z.object({
    client: z.string().min(2).max(100),
    amount: z.number().positive(),
    currency: z.enum(['IRR', 'USD', 'EUR']).default('IRR'),
    description: z.string().max(500),
    status: z.enum(['Pending', 'Paid', 'Overdue', 'Cancelled']).default('Pending')
  }),

  contractCreate: z.object({
    client: z.string().min(2).max(100),
    title: z.string().min(3).max(200),
    type: z.enum(['project', 'retainer', 'barter', 'partnership']),
    value: z.number().positive(),
    currency: z.enum(['IRR', 'USD', 'EUR']).default('IRR'),
    installments: z.array(z.object({
      amount: z.number().positive(),
      dueDate: z.string().regex(/^\d{4}-\d{2}-\d{2}$/),
      type: z.enum(['cash', 'check', 'transfer', 'barter', 'shares']).default('cash'),
      description: z.string().max(300).optional()
    })).optional(),
    shares: z.number().min(0).max(100).optional(),
    barterDetails: z.string().max(1000).optional(),
    status: z.enum(['draft', 'active', 'completed', 'terminated']).default('draft')
  }),

  // Agent execution
  agentRun: z.object({
    prompt: z.string().min(3).max(5000),
    context: z.record(z.any()).optional()
  }),

  // Auth
  authLogin: z.object({
    username: z.string().min(3).max(50).optional(),
    password: z.string().min(6).max(100).optional(),
    passkey: z.string().max(100).optional()
  }).refine(data => (data.username && data.password) || data.passkey, {
    message: 'Either username+password or passkey required'
  }),

  authRegister: z.object({
    username: z.string().min(3).max(50).regex(/^[a-z0-9_-]+$/),
    password: z.string().min(8).max(100),
    displayName: z.string().min(2).max(100).optional(),
    role: z.enum(['Admin', 'PM', 'Creative', 'Client', 'Partner', 'Viewer'])
  }),

  // X OS ID generation
  xosIdGenerate: z.object({
    type: z.enum(['SOP', 'PRM', 'AGT', 'AST', 'PRJ', 'RSH']),
    domain: z.enum(['SLS', 'STR', 'CRE', 'PRD', 'PROP', 'QA', 'KNO', 'AI', 'IMG', 'VID']),
    seq: z.number().int().nonnegative(),
    includeYear: z.boolean().default(true),
    pad: z.number().int().positive().max(10).optional()
  }),

  // QA Score computation
  qaScoreCompute: z.object({
    technical: z.number().min(0).max(100),
    creative: z.number().min(0).max(100),
    brand: z.number().min(0).max(100),
    business: z.number().min(0).max(100)
  }),

  // KPI satisfaction survey
  satisfactionSubmit: z.object({
    projectId: z.string().optional(),
    serviceRating: z.number().min(1).max(5),
    communicationRating: z.number().min(1).max(5),
    qualityRating: z.number().min(1).max(5),
    timelinessRating: z.number().min(1).max(5),
    nps: z.number().min(0).max(10),
    feedback: z.string().max(2000).optional(),
    wouldRecommend: z.boolean()
  })
};

// Middleware factory
function validate(schemaName) {
  const schema = schemas[schemaName];
  if (!schema) {
    throw new Error(`Validation schema "${schemaName}" not found`);
  }
  return (req, res, next) => {
    const result = schema.safeParse(req.body);
    if (!result.success) {
      const errors = result.error.flatten().fieldErrors;
      return res.status(400).json({
        error: 'داده‌های ارسالی نامعتبر است.',
        details: errors
      });
    }
    req.validated = result.data;
    next();
  };
}

module.exports = { schemas, validate };