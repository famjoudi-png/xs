import { Router } from 'express';
import { healthRouter } from './health.js';
import { authRouter } from './auth.js';
import { leadsRouter } from './leads.js';
import { crmRouter } from './crm.js';
import { cmsRouter } from './cms.js';
import { erpRouter } from './erp.js';
import { projectsRouter } from './projects.js';
import { osRouter } from './os.js';
export const apiRouter = Router();
// Base health endpoint -> /api/health
apiRouter.use(healthRouter);
// Auth & User Management -> /api/auth/*
apiRouter.use(authRouter);
// CRM & Leads Engine -> /api/leads/* & /api/crm/*
apiRouter.use(leadsRouter);
apiRouter.use(crmRouter);
// Headless CMS Engine -> /api/cms/*
apiRouter.use(cmsRouter);
// ERP Engine -> /api/erp/*
apiRouter.use(erpRouter);
// Projects Lifecycle & Studio OS Engine -> /api/projects/* & /api/hubs/* & /api/agents/*
apiRouter.use(projectsRouter);
apiRouter.use(osRouter);
//# sourceMappingURL=index.js.map