/**
 * ERP Repository
 * Handles Invoices, Payments, Financial Reporting, OKRs, Vendors & Nexus Partners.
 */
import { BaseRepository } from './base.repository.js';
import { type ERPInvoice, type ERPInvoiceCreate, type ERPOKR, type ERPVendor, type NexusPartner } from '../models/schemas.js';
export declare class ERPInvoiceRepository extends BaseRepository<ERPInvoice> {
    constructor();
    createInvoice(input: ERPInvoiceCreate): Promise<ERPInvoice>;
    addPayment(invoiceId: string, payment: {
        amount: number;
        method: string;
        note?: string;
    }): Promise<ERPInvoice>;
    getFinancialSummary(): Promise<{
        totalInvoiced: number;
        totalCollected: number;
        totalOutstanding: number;
        statusCounts: Record<"draft" | "sent" | "partial" | "paid" | "overdue" | "cancelled", number>;
        invoicesCount: number;
    }>;
}
export declare class ERPOKRRepository extends BaseRepository<ERPOKR> {
    constructor();
    updateKeyResultProgress(okrId: string, krId: string, currentVal: number): Promise<ERPOKR>;
}
export declare class ERPVendorRepository extends BaseRepository<ERPVendor> {
    constructor();
}
export declare class NexusPartnerRepository extends BaseRepository<NexusPartner> {
    constructor();
}
export declare const erpInvoiceRepository: ERPInvoiceRepository;
export declare const erpOKRRepository: ERPOKRRepository;
export declare const erpVendorRepository: ERPVendorRepository;
export declare const nexusPartnerRepository: NexusPartnerRepository;
//# sourceMappingURL=erp.repository.d.ts.map