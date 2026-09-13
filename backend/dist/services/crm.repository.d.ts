/**
 * CRM Contacts & Activities Repository
 * Handles customer contacts, communications, logs, and interaction history.
 */
import { BaseRepository } from './base.repository.js';
import { type CRMContact, type CRMActivity } from '../models/schemas.js';
export declare class CRMContactRepository extends BaseRepository<CRMContact> {
    constructor();
    findByEmail(email: string): Promise<CRMContact | null>;
}
export declare class CRMActivityRepository extends BaseRepository<CRMActivity> {
    constructor();
    findByContact(contactId: string): Promise<import("../utils/helpers.js").PaginatedResult<{
        type: "email" | "call" | "meeting" | "note" | "task";
        id: string;
        createdAt: Date;
        updatedAt: Date;
        title: string;
        contactId: string;
        note?: string | undefined;
        dueAt?: Date | undefined;
        completedAt?: Date | undefined;
        createdBy?: string | undefined;
    }>>;
    markComplete(activityId: string): Promise<CRMActivity>;
}
export declare const crmContactRepository: CRMContactRepository;
export declare const crmActivityRepository: CRMActivityRepository;
//# sourceMappingURL=crm.repository.d.ts.map