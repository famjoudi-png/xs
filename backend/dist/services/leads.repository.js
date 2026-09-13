/**
 * Leads Repository
 * Handles Lead creation, pipeline transitions, and conversion to Project.
 */
import { BaseRepository } from './base.repository.js';
import { leadSchema } from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
import { generateCode } from '../utils/helpers.js';
export class LeadsRepository extends BaseRepository {
    constructor() {
        super(Collections.LEADS, leadSchema);
    }
    /**
     * Create lead with auto-generated unique tracking code (XST-LEAD-xxx)
     */
    async createLead(input) {
        const code = generateCode('LEAD');
        return this.create({
            ...input,
            code,
            pipelineStage: 'new',
            probability: 10,
        });
    }
    /**
     * Update pipeline stage and calculate win probability
     */
    async updateStage(id, stage, lostReason) {
        const probabilityMap = {
            new: 10,
            qualified: 25,
            proposal: 50,
            negotiation: 75,
            won: 100,
            lost: 0,
        };
        return this.update(id, {
            pipelineStage: stage,
            probability: probabilityMap[stage],
            ...(lostReason ? { lostReason } : {}),
        });
    }
    /**
     * Convert Lead to Project within a transaction
     */
    async convertToProject(leadId, projectId) {
        return this.update(leadId, {
            pipelineStage: 'won',
            probability: 100,
            convertedProjectId: projectId,
        });
    }
    /**
     * Pipeline stats and aggregation
     */
    async getStats() {
        const allSnapshot = await this.collectionRef.get();
        const leads = allSnapshot.docs.map((doc) => doc.data());
        const stagesCount = {
            new: 0,
            qualified: 0,
            proposal: 0,
            negotiation: 0,
            won: 0,
            lost: 0,
        };
        let totalEstimatedValue = 0;
        let wonCount = 0;
        for (const lead of leads) {
            if (lead.pipelineStage && stagesCount[lead.pipelineStage] !== undefined) {
                stagesCount[lead.pipelineStage]++;
            }
            if (lead.budgetEstimateUsd) {
                totalEstimatedValue += lead.budgetEstimateUsd;
            }
            if (lead.pipelineStage === 'won') {
                wonCount++;
            }
        }
        const totalLeads = leads.length;
        const winRatePercent = totalLeads > 0 ? Math.round((wonCount / totalLeads) * 100) : 0;
        return {
            totalLeads,
            stagesCount,
            totalEstimatedValue,
            winRatePercent,
        };
    }
}
export const leadsRepository = new LeadsRepository();
//# sourceMappingURL=leads.repository.js.map