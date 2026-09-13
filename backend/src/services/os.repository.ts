/**
 * OS & Hubs Repositories
 * Hubs, Agents Directory, SOPs, Prompts, and Knowledge Base.
 */

import { BaseRepository } from './base.repository.js';
import {
  hubSchema,
  agentSchema,
  sopSchema,
  promptSchema,
  knowledgeDocSchema,
  type Hub,
  type Agent,
  type SOP,
  type Prompt,
  type KnowledgeDoc,
} from '../models/schemas.js';
import { Collections } from '../utils/constants.js';

export class HubsRepository extends BaseRepository<Hub> {
  constructor() {
    super(Collections.HUBS, hubSchema);
  }

  async findByCode(code: string): Promise<Hub | null> {
    const res = await this.findMany({
      filters: [{ field: 'code', op: '==', value: code.toUpperCase() }],
      limit: 1,
    });
    return res.data[0] || null;
  }
}

export class AgentsRepository extends BaseRepository<Agent> {
  constructor() {
    super(Collections.AGENTS, agentSchema);
  }

  async findByHub(hubCode: string) {
    return this.findMany({
      filters: [{ field: 'hubCode', op: '==', value: hubCode }],
    });
  }
}

export class SOPsRepository extends BaseRepository<SOP> {
  constructor() {
    super(Collections.SOPS, sopSchema);
  }

  async findByPhase(phase: number) {
    return this.findMany({
      filters: [{ field: 'phase', op: '==', value: phase }],
    });
  }
}

export class PromptsRepository extends BaseRepository<Prompt> {
  constructor() {
    super(Collections.PROMPTS, promptSchema);
  }
}

export class KnowledgeDocsRepository extends BaseRepository<KnowledgeDoc> {
  constructor() {
    super(Collections.KNOWLEDGE_DOCS, knowledgeDocSchema);
  }
}

export const hubsRepository = new HubsRepository();
export const agentsRepository = new AgentsRepository();
export const sopsRepository = new SOPsRepository();
export const promptsRepository = new PromptsRepository();
export const knowledgeDocsRepository = new KnowledgeDocsRepository();
