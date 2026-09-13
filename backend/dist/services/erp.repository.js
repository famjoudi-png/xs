/**
 * ERP Repository
 * Handles Invoices, Payments, Financial Reporting, OKRs, Vendors & Nexus Partners.
 */
import { BaseRepository } from './base.repository.js';
import { erpInvoiceSchema, erpOKRSchema, erpVendorSchema, nexusPartnerSchema, } from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
import { generateCode } from '../utils/helpers.js';
export class ERPInvoiceRepository extends BaseRepository {
    constructor() {
        super(Collections.ERP_INVOICES, erpInvoiceSchema);
    }
    async createInvoice(input) {
        const invoiceNumber = generateCode('INV');
        const totalAmount = input.items.reduce((sum, item) => sum + item.quantity * item.unitPrice, 0);
        return this.create({
            ...input,
            invoiceNumber,
            totalAmount,
            paidAmount: 0,
            status: 'draft',
            issuedAt: new Date(),
            payments: [],
        });
    }
    async addPayment(invoiceId, payment) {
        const invoice = await this.findByIdOrThrow(invoiceId);
        const newPayments = [
            ...invoice.payments,
            {
                ...payment,
                paidAt: new Date(),
            },
        ];
        const updatedPaidAmount = newPayments.reduce((sum, p) => sum + p.amount, 0);
        let status = invoice.status;
        if (updatedPaidAmount >= invoice.totalAmount) {
            status = 'paid';
        }
        else if (updatedPaidAmount > 0) {
            status = 'partial';
        }
        return this.update(invoiceId, {
            payments: newPayments,
            paidAmount: updatedPaidAmount,
            status,
        });
    }
    async getFinancialSummary() {
        const allSnapshot = await this.collectionRef.get();
        const invoices = allSnapshot.docs.map((doc) => doc.data());
        let totalInvoiced = 0;
        let totalCollected = 0;
        let totalOutstanding = 0;
        const statusCounts = {
            draft: 0,
            sent: 0,
            partial: 0,
            paid: 0,
            overdue: 0,
            cancelled: 0,
        };
        for (const inv of invoices) {
            if (inv.status && statusCounts[inv.status] !== undefined) {
                statusCounts[inv.status]++;
            }
            if (inv.status !== 'cancelled') {
                totalInvoiced += inv.totalAmount || 0;
                totalCollected += inv.paidAmount || 0;
                totalOutstanding += (inv.totalAmount || 0) - (inv.paidAmount || 0);
            }
        }
        return {
            totalInvoiced,
            totalCollected,
            totalOutstanding: Math.max(0, totalOutstanding),
            statusCounts,
            invoicesCount: invoices.length,
        };
    }
}
export class ERPOKRRepository extends BaseRepository {
    constructor() {
        super(Collections.ERP_OKRS, erpOKRSchema);
    }
    async updateKeyResultProgress(okrId, krId, currentVal) {
        const okr = await this.findByIdOrThrow(okrId);
        const keyResults = okr.keyResults.map((kr) => {
            if (kr.id === krId) {
                return { ...kr, current: currentVal };
            }
            return kr;
        });
        // Recalculate overall OKR progress
        const totalProgress = keyResults.reduce((sum, kr) => {
            const pct = Math.min(100, Math.round((kr.current / kr.target) * 100));
            return sum + pct;
        }, 0);
        const progress = keyResults.length > 0 ? Math.round(totalProgress / keyResults.length) : 0;
        const status = progress >= 100 ? 'completed' : progress >= 60 ? 'on_track' : progress >= 30 ? 'at_risk' : 'behind';
        return this.update(okrId, {
            keyResults,
            progress,
            status,
        });
    }
}
export class ERPVendorRepository extends BaseRepository {
    constructor() {
        super(Collections.ERP_VENDORS, erpVendorSchema);
    }
}
export class NexusPartnerRepository extends BaseRepository {
    constructor() {
        super(Collections.NEXUS_PARTNERS, nexusPartnerSchema);
    }
}
export const erpInvoiceRepository = new ERPInvoiceRepository();
export const erpOKRRepository = new ERPOKRRepository();
export const erpVendorRepository = new ERPVendorRepository();
export const nexusPartnerRepository = new NexusPartnerRepository();
//# sourceMappingURL=erp.repository.js.map