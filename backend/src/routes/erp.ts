/**
 * ERP Routes
 * Invoicing, Payments, Financial Reporting, OKRs, Vendors & Nexus Partners.
 */

import { Router, type Request, type Response } from 'express';
import { requireAuth, requireRole, requirePermission } from '../middleware/auth.js';
import { validate } from '../middleware/validate.js';
import {
  erpInvoiceCreateSchema,
  erpOKRCreateSchema,
  erpVendorCreateSchema,
  nexusPartnerCreateSchema,
} from '../models/schemas.js';
import {
  erpInvoiceRepository,
  erpOKRRepository,
  erpVendorRepository,
  nexusPartnerRepository,
} from '../services/erp.repository.js';
import { auditService } from '../services/audit.service.js';
import { paginationDefaults } from '../utils/helpers.js';
import { PERMISSIONS } from '../utils/constants.js';
import { z } from 'zod';

export const erpRouter = Router();

const paymentSchema = z.object({
  amount: z.number().positive('مبلغ پرداخت باید مثبت باشد'),
  method: z.string().min(1, 'روش پرداخت الزامی است'),
  note: z.string().optional(),
});

const krProgressSchema = z.object({
  current: z.number().min(0),
});

// ─── Financial Reports ─────────────────────────────────

/**
 * GET /api/erp/reports/financial-summary
 * Aggregate cashflow, outstanding debt, and invoice statuses
 */
erpRouter.get(
  '/erp/reports/financial-summary',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_READ),
  async (_req: Request, res: Response, next) => {
    try {
      const summary = await erpInvoiceRepository.getFinancialSummary();
      res.status(200).json({
        success: true,
        summary,
      });
    } catch (err) {
      next(err);
    }
  }
);

// ─── Invoices & Payments ───────────────────────────────

/**
 * GET /api/erp/invoices
 * List invoices with status filter and pagination
 */
erpRouter.get(
  '/erp/invoices',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_READ),
  async (req: Request, res: Response, next) => {
    try {
      const { page, limit } = paginationDefaults(req.query);
      const status = req.query.status ? (String(req.query.status) as any) : undefined;

      const filters = status ? [{ field: 'status', op: '==' as const, value: status }] : undefined;

      const result = await erpInvoiceRepository.findMany({
        filters,
        orderBy: { field: 'issuedAt', direction: 'desc' },
        page,
        limit,
      });

      res.status(200).json({
        success: true,
        ...result,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * POST /api/erp/invoices
 * Create new invoice
 */
erpRouter.post(
  '/erp/invoices',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  validate(erpInvoiceCreateSchema, 'body'),
  async (req: Request, res: Response, next) => {
    try {
      const invoice = await erpInvoiceRepository.createInvoice(req.body);

      auditService.log({
        userId: req.user!.uid,
        userEmail: req.user!.email,
        action: 'create',
        entity: 'invoice',
        entityId: invoice.id,
        changes: { invoiceNumber: invoice.invoiceNumber, totalAmount: invoice.totalAmount },
        ipAddress: req.ip,
      }).catch(() => {});

      res.status(201).json({
        success: true,
        message: 'پیش‌فاکتور با موفقیت ایجاد شد.',
        invoice,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * GET /api/erp/invoices/:id
 * Retrieve invoice by ID
 */
erpRouter.get(
  '/erp/invoices/:id',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_READ),
  async (req: Request, res: Response, next) => {
    try {
      const id = String(req.params.id);
      const invoice = await erpInvoiceRepository.findByIdOrThrow(id);
      res.status(200).json({
        success: true,
        invoice,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * PUT /api/erp/invoices/:id
 * Update invoice
 */
erpRouter.put(
  '/erp/invoices/:id',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  async (req: Request, res: Response, next) => {
    try {
      const id = String(req.params.id);
      const updated = await erpInvoiceRepository.update(id, req.body);

      res.status(200).json({
        success: true,
        message: 'فاکتور به‌روزرسانی شد.',
        invoice: updated,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * POST /api/erp/invoices/:id/payments
 * Record payment for invoice
 */
erpRouter.post(
  '/erp/invoices/:id/payments',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  validate(paymentSchema, 'body'),
  async (req: Request, res: Response, next) => {
    try {
      const id = String(req.params.id);
      const updated = await erpInvoiceRepository.addPayment(id, req.body);

      auditService.log({
        userId: req.user!.uid,
        userEmail: req.user!.email,
        action: 'update',
        entity: 'invoice',
        entityId: id,
        changes: { newPayment: req.body, status: updated.status, paidAmount: updated.paidAmount },
        ipAddress: req.ip,
      }).catch(() => {});

      res.status(200).json({
        success: true,
        message: 'پرداخت با موفقیت ثبت شد.',
        invoice: updated,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * DELETE /api/erp/invoices/:id
 * Delete invoice (admin or manager only)
 */
erpRouter.delete(
  '/erp/invoices/:id',
  requireAuth,
  requireRole('admin', 'manager'),
  async (req: Request, res: Response, next) => {
    try {
      const id = String(req.params.id);
      await erpInvoiceRepository.delete(id);

      auditService.log({
        userId: req.user!.uid,
        userEmail: req.user!.email,
        action: 'delete',
        entity: 'invoice',
        entityId: id,
        ipAddress: req.ip,
      }).catch(() => {});

      res.status(200).json({
        success: true,
        message: 'فاکتور با موفقیت حذف شد.',
      });
    } catch (err) {
      next(err);
    }
  }
);

// ─── OKRs ──────────────────────────────────────────────

/**
 * GET /api/erp/okrs
 * List all strategic objectives
 */
erpRouter.get(
  '/erp/okrs',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_READ),
  async (_req: Request, res: Response, next) => {
    try {
      const result = await erpOKRRepository.findMany({
        orderBy: { field: 'createdAt', direction: 'desc' },
      });

      res.status(200).json({
        success: true,
        okrs: result.data,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * POST /api/erp/okrs
 * Create new strategic objective
 */
erpRouter.post(
  '/erp/okrs',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  validate(erpOKRCreateSchema, 'body'),
  async (req: Request, res: Response, next) => {
    try {
      const okr = await erpOKRRepository.create({
        ...req.body,
        ownerId: req.user!.uid,
        progress: 0,
        status: 'on_track',
      });

      res.status(201).json({
        success: true,
        message: 'هدف استراتژیک ثبت شد.',
        okr,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * PATCH /api/erp/okrs/:id/key-results/:krId
 * Update progress of a specific key result
 */
erpRouter.patch(
  '/erp/okrs/:id/key-results/:krId',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  validate(krProgressSchema, 'body'),
  async (req: Request, res: Response, next) => {
    try {
      const id = String(req.params.id);
      const krId = String(req.params.krId);
      const updated = await erpOKRRepository.updateKeyResultProgress(id, krId, req.body.current);

      res.status(200).json({
        success: true,
        message: 'پیشرفت نتیجه کلیدی به‌روزرسانی شد.',
        okr: updated,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * DELETE /api/erp/okrs/:id
 * Delete OKR
 */
erpRouter.delete(
  '/erp/okrs/:id',
  requireAuth,
  requireRole('admin', 'manager'),
  async (req: Request, res: Response, next) => {
    try {
      const id = String(req.params.id);
      await erpOKRRepository.delete(id);
      res.status(200).json({
        success: true,
        message: 'هدف استراتژیک حذف شد.',
      });
    } catch (err) {
      next(err);
    }
  }
);

// ─── Vendors & Nexus Partners ──────────────────────────

/**
 * GET /api/erp/vendors
 * List vendors
 */
erpRouter.get(
  '/erp/vendors',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_READ),
  async (_req: Request, res: Response, next) => {
    try {
      const result = await erpVendorRepository.findMany({
        orderBy: { field: 'createdAt', direction: 'desc' },
      });

      res.status(200).json({
        success: true,
        vendors: result.data,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * POST /api/erp/vendors
 * Register new vendor
 */
erpRouter.post(
  '/erp/vendors',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  validate(erpVendorCreateSchema, 'body'),
  async (req: Request, res: Response, next) => {
    try {
      const vendor = await erpVendorRepository.create({
        ...req.body,
        status: 'active',
      });

      res.status(201).json({
        success: true,
        message: 'تأمین‌کننده با موفقیت ثبت شد.',
        vendor,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * GET /api/erp/nexus-partners
 * List nexus ecosystem partners
 */
erpRouter.get(
  '/erp/nexus-partners',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_READ),
  async (_req: Request, res: Response, next) => {
    try {
      const result = await nexusPartnerRepository.findMany({
        orderBy: { field: 'createdAt', direction: 'desc' },
      });

      res.status(200).json({
        success: true,
        partners: result.data,
      });
    } catch (err) {
      next(err);
    }
  }
);

/**
 * POST /api/erp/nexus-partners
 * Add nexus partner
 */
erpRouter.post(
  '/erp/nexus-partners',
  requireAuth,
  requirePermission(PERMISSIONS.ERP_WRITE),
  validate(nexusPartnerCreateSchema, 'body'),
  async (req: Request, res: Response, next) => {
    try {
      const partner = await nexusPartnerRepository.create({
        ...req.body,
        status: 'active',
      });

      res.status(201).json({
        success: true,
        message: 'شریک تجاری نکسوس افزوده شد.',
        partner,
      });
    } catch (err) {
      next(err);
    }
  }
);
