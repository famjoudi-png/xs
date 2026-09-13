/**
 * Leads Repository
 * Handles Lead creation, pipeline transitions, and conversion to Project.
 */
import { BaseRepository } from './base.repository.js';
import { type Lead, type LeadCreate } from '../models/schemas.js';
import { type PipelineStage } from '../utils/constants.js';
export declare class LeadsRepository extends BaseRepository<Lead> {
    constructor();
    /**
     * Create lead with auto-generated unique tracking code (XST-LEAD-xxx)
     */
    createLead(input: LeadCreate): Promise<Lead>;
    /**
     * Update pipeline stage and calculate win probability
     */
    updateStage(id: string, stage: PipelineStage, lostReason?: string): Promise<Lead>;
    /**
     * Convert Lead to Project within a transaction
     */
    convertToProject(leadId: string, projectId: string): Promise<Lead>;
    /**
     * Pipeline stats and aggregation
     */
    getStats(): Promise<{
        totalLeads: number;
        stagesCount: Record<"new" | "qualified" | "proposal" | "negotiation" | "won" | "lost", number>;
        totalEstimatedValue: number;
        winRatePercent: number;
    }>;
}
export declare const leadsRepository: LeadsRepository;
//# sourceMappingURL=leads.repository.d.ts.map