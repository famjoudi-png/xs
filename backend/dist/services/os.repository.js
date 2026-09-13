/**
 * OS & Hubs Repositories
 * Hubs, Agents Directory, SOPs, Prompts, and Knowledge Base.
 */
import { BaseRepository } from './base.repository.js';
import { hubSchema, agentSchema, sopSchema, promptSchema, knowledgeDocSchema, } from '../models/schemas.js';
import { Collections } from '../utils/constants.js';
export class HubsRepository extends BaseRepository {
    constructor() {
        super(Collections.HUBS, hubSchema);
    }
    async findByCode(code) {
        const res = await this.findMany({
            filters: [{ field: 'code', op: '==', value: code.toUpperCase() }],
            limit: 1,
        });
        return res.data[0] || null;
    }
}
export class AgentsRepository extends BaseRepository {
    constructor() {
        super(Collections.AGENTS, agentSchema);
    }
    async findByHub(hubCode) {
        return this.findMany({
            filters: [{ field: 'hubCode', op: '==', value: hubCode }],
        });
    }
}
export class SOPsRepository extends BaseRepository {
    constructor() {
        super(Collections.SOPS, sopSchema);
    }
    async findByPhase(phase) {
        return this.findMany({
            filters: [{ field: 'phase', op: '==', value: phase }],
        });
    }
}
export class PromptsRepository extends BaseRepository {
    constructor() {
        super(Collections.PROMPTS, promptSchema);
    }
}
export class KnowledgeDocsRepository extends BaseRepository {
    constructor() {
        super(Collections.KNOWLEDGE_DOCS, knowledgeDocSchema);
    }
}
export const hubsRepository = new HubsRepository();
export const agentsRepository = new AgentsRepository();
export const sopsRepository = new SOPsRepository();
export const promptsRepository = new PromptsRepository();
export const knowledgeDocsRepository = new KnowledgeDocsRepository();
//# sourceMappingURL=os.repository.js.map