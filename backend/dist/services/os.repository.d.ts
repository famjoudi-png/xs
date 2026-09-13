/**
 * OS & Hubs Repositories
 * Hubs, Agents Directory, SOPs, Prompts, and Knowledge Base.
 */
import { BaseRepository } from './base.repository.js';
import { type Hub, type Agent, type SOP, type Prompt, type KnowledgeDoc } from '../models/schemas.js';
export declare class HubsRepository extends BaseRepository<Hub> {
    constructor();
    findByCode(code: string): Promise<Hub | null>;
}
export declare class AgentsRepository extends BaseRepository<Agent> {
    constructor();
    findByHub(hubCode: string): Promise<import("../utils/helpers.js").PaginatedResult<{
        status: "active" | "idle" | "training" | "offline";
        id: string;
        name: string;
        role: string;
        hubCode: string;
        capabilities: string[];
        description?: string | undefined;
        avatar?: string | undefined;
        model?: string | undefined;
        systemPrompt?: string | undefined;
        lastActiveAt?: Date | undefined;
    }>>;
}
export declare class SOPsRepository extends BaseRepository<SOP> {
    constructor();
    findByPhase(phase: number): Promise<import("../utils/helpers.js").PaginatedResult<{
        id: string;
        updatedAt: Date;
        title: string;
        tags: string[];
        content: string;
        version: string;
        phase?: number | undefined;
        hubCode?: string | undefined;
    }>>;
}
export declare class PromptsRepository extends BaseRepository<Prompt> {
    constructor();
}
export declare class KnowledgeDocsRepository extends BaseRepository<KnowledgeDoc> {
    constructor();
}
export declare const hubsRepository: HubsRepository;
export declare const agentsRepository: AgentsRepository;
export declare const sopsRepository: SOPsRepository;
export declare const promptsRepository: PromptsRepository;
export declare const knowledgeDocsRepository: KnowledgeDocsRepository;
//# sourceMappingURL=os.repository.d.ts.map