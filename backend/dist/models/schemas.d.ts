/**
 * Zod Schemas — All entity models defined here
 * Used for both validation and TypeScript type inference
 */
import { z } from 'zod';
export declare const timestampSchema: z.ZodObject<{
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    createdAt: Date;
    updatedAt: Date;
}, {
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
}>;
export declare const leadCreateSchema: z.ZodObject<{
    contactName: z.ZodString;
    email: z.ZodString;
    phone: z.ZodOptional<z.ZodString>;
    company: z.ZodOptional<z.ZodString>;
    serviceFamily: z.ZodString;
    projectTitle: z.ZodOptional<z.ZodString>;
    budgetTier: z.ZodOptional<z.ZodEnum<["starter", "growth", "enterprise", "custom"]>>;
    budgetEstimateUsd: z.ZodOptional<z.ZodNumber>;
    notes: z.ZodOptional<z.ZodString>;
    source: z.ZodDefault<z.ZodEnum<["website", "referral", "social", "direct", "other"]>>;
}, "strip", z.ZodTypeAny, {
    contactName: string;
    email: string;
    serviceFamily: string;
    source: "website" | "referral" | "social" | "direct" | "other";
    phone?: string | undefined;
    company?: string | undefined;
    projectTitle?: string | undefined;
    budgetTier?: "starter" | "growth" | "enterprise" | "custom" | undefined;
    budgetEstimateUsd?: number | undefined;
    notes?: string | undefined;
}, {
    contactName: string;
    email: string;
    serviceFamily: string;
    phone?: string | undefined;
    company?: string | undefined;
    projectTitle?: string | undefined;
    budgetTier?: "starter" | "growth" | "enterprise" | "custom" | undefined;
    budgetEstimateUsd?: number | undefined;
    notes?: string | undefined;
    source?: "website" | "referral" | "social" | "direct" | "other" | undefined;
}>;
export declare const leadSchema: z.ZodObject<{
    contactName: z.ZodString;
    email: z.ZodString;
    phone: z.ZodOptional<z.ZodString>;
    company: z.ZodOptional<z.ZodString>;
    serviceFamily: z.ZodString;
    projectTitle: z.ZodOptional<z.ZodString>;
    budgetTier: z.ZodOptional<z.ZodEnum<["starter", "growth", "enterprise", "custom"]>>;
    budgetEstimateUsd: z.ZodOptional<z.ZodNumber>;
    notes: z.ZodOptional<z.ZodString>;
    source: z.ZodDefault<z.ZodEnum<["website", "referral", "social", "direct", "other"]>>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    code: z.ZodString;
    pipelineStage: z.ZodDefault<z.ZodEnum<["new", "qualified", "proposal", "negotiation", "won", "lost"]>>;
    probability: z.ZodDefault<z.ZodNumber>;
    assignedTo: z.ZodOptional<z.ZodString>;
    expectedCloseDate: z.ZodOptional<z.ZodDate>;
    lostReason: z.ZodOptional<z.ZodString>;
    convertedProjectId: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    code: string;
    id: string;
    createdAt: Date;
    updatedAt: Date;
    contactName: string;
    email: string;
    serviceFamily: string;
    source: "website" | "referral" | "social" | "direct" | "other";
    pipelineStage: "new" | "qualified" | "proposal" | "negotiation" | "won" | "lost";
    probability: number;
    phone?: string | undefined;
    company?: string | undefined;
    projectTitle?: string | undefined;
    budgetTier?: "starter" | "growth" | "enterprise" | "custom" | undefined;
    budgetEstimateUsd?: number | undefined;
    notes?: string | undefined;
    assignedTo?: string | undefined;
    expectedCloseDate?: Date | undefined;
    lostReason?: string | undefined;
    convertedProjectId?: string | undefined;
}, {
    code: string;
    id: string;
    contactName: string;
    email: string;
    serviceFamily: string;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    phone?: string | undefined;
    company?: string | undefined;
    projectTitle?: string | undefined;
    budgetTier?: "starter" | "growth" | "enterprise" | "custom" | undefined;
    budgetEstimateUsd?: number | undefined;
    notes?: string | undefined;
    source?: "website" | "referral" | "social" | "direct" | "other" | undefined;
    pipelineStage?: "new" | "qualified" | "proposal" | "negotiation" | "won" | "lost" | undefined;
    probability?: number | undefined;
    assignedTo?: string | undefined;
    expectedCloseDate?: Date | undefined;
    lostReason?: string | undefined;
    convertedProjectId?: string | undefined;
}>;
export type Lead = z.infer<typeof leadSchema>;
export type LeadCreate = z.infer<typeof leadCreateSchema>;
export declare const projectCreateSchema: z.ZodObject<{
    title: z.ZodString;
    hubId: z.ZodOptional<z.ZodString>;
    clientName: z.ZodOptional<z.ZodString>;
    description: z.ZodOptional<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
}, "strip", z.ZodTypeAny, {
    title: string;
    tags: string[];
    hubId?: string | undefined;
    clientName?: string | undefined;
    description?: string | undefined;
}, {
    title: string;
    hubId?: string | undefined;
    clientName?: string | undefined;
    description?: string | undefined;
    tags?: string[] | undefined;
}>;
export declare const projectSchema: z.ZodObject<{
    title: z.ZodString;
    hubId: z.ZodOptional<z.ZodString>;
    clientName: z.ZodOptional<z.ZodString>;
    description: z.ZodOptional<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    code: z.ZodString;
    phase: z.ZodDefault<z.ZodNumber>;
    status: z.ZodDefault<z.ZodEnum<["draft", "active", "on_hold", "blocked", "delivered", "closed", "archived"]>>;
    healthScore: z.ZodDefault<z.ZodNumber>;
    completionProgress: z.ZodDefault<z.ZodNumber>;
    ownerId: z.ZodOptional<z.ZodString>;
    leadCode: z.ZodOptional<z.ZodString>;
    gateApprovals: z.ZodDefault<z.ZodArray<z.ZodObject<{
        gateId: z.ZodString;
        approvedBy: z.ZodString;
        approvedAt: z.ZodDate;
        criteria: z.ZodRecord<z.ZodString, z.ZodBoolean>;
    }, "strip", z.ZodTypeAny, {
        gateId: string;
        approvedBy: string;
        approvedAt: Date;
        criteria: Record<string, boolean>;
    }, {
        gateId: string;
        approvedBy: string;
        approvedAt: Date;
        criteria: Record<string, boolean>;
    }>, "many">>;
    tasks: z.ZodDefault<z.ZodArray<z.ZodObject<{
        id: z.ZodString;
        title: z.ZodString;
        status: z.ZodEnum<["todo", "in_progress", "done", "blocked"]>;
        assignedTo: z.ZodOptional<z.ZodString>;
        dueDate: z.ZodOptional<z.ZodDate>;
    }, "strip", z.ZodTypeAny, {
        status: "blocked" | "todo" | "in_progress" | "done";
        id: string;
        title: string;
        assignedTo?: string | undefined;
        dueDate?: Date | undefined;
    }, {
        status: "blocked" | "todo" | "in_progress" | "done";
        id: string;
        title: string;
        assignedTo?: string | undefined;
        dueDate?: Date | undefined;
    }>, "many">>;
    milestones: z.ZodDefault<z.ZodArray<z.ZodObject<{
        id: z.ZodString;
        title: z.ZodString;
        dueDate: z.ZodOptional<z.ZodDate>;
        completed: z.ZodDefault<z.ZodBoolean>;
    }, "strip", z.ZodTypeAny, {
        id: string;
        title: string;
        completed: boolean;
        dueDate?: Date | undefined;
    }, {
        id: string;
        title: string;
        dueDate?: Date | undefined;
        completed?: boolean | undefined;
    }>, "many">>;
    starred: z.ZodDefault<z.ZodBoolean>;
}, "strip", z.ZodTypeAny, {
    code: string;
    status: "draft" | "active" | "on_hold" | "blocked" | "delivered" | "closed" | "archived";
    id: string;
    createdAt: Date;
    updatedAt: Date;
    title: string;
    tags: string[];
    phase: number;
    healthScore: number;
    completionProgress: number;
    gateApprovals: {
        gateId: string;
        approvedBy: string;
        approvedAt: Date;
        criteria: Record<string, boolean>;
    }[];
    tasks: {
        status: "blocked" | "todo" | "in_progress" | "done";
        id: string;
        title: string;
        assignedTo?: string | undefined;
        dueDate?: Date | undefined;
    }[];
    milestones: {
        id: string;
        title: string;
        completed: boolean;
        dueDate?: Date | undefined;
    }[];
    starred: boolean;
    hubId?: string | undefined;
    clientName?: string | undefined;
    description?: string | undefined;
    ownerId?: string | undefined;
    leadCode?: string | undefined;
}, {
    code: string;
    id: string;
    title: string;
    status?: "draft" | "active" | "on_hold" | "blocked" | "delivered" | "closed" | "archived" | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    hubId?: string | undefined;
    clientName?: string | undefined;
    description?: string | undefined;
    tags?: string[] | undefined;
    phase?: number | undefined;
    healthScore?: number | undefined;
    completionProgress?: number | undefined;
    ownerId?: string | undefined;
    leadCode?: string | undefined;
    gateApprovals?: {
        gateId: string;
        approvedBy: string;
        approvedAt: Date;
        criteria: Record<string, boolean>;
    }[] | undefined;
    tasks?: {
        status: "blocked" | "todo" | "in_progress" | "done";
        id: string;
        title: string;
        assignedTo?: string | undefined;
        dueDate?: Date | undefined;
    }[] | undefined;
    milestones?: {
        id: string;
        title: string;
        dueDate?: Date | undefined;
        completed?: boolean | undefined;
    }[] | undefined;
    starred?: boolean | undefined;
}>;
export type Project = z.infer<typeof projectSchema>;
export type ProjectCreate = z.infer<typeof projectCreateSchema>;
export declare const hubSchema: z.ZodObject<{
    id: z.ZodString;
    code: z.ZodString;
    nameFa: z.ZodString;
    nameEn: z.ZodString;
    domain: z.ZodString;
    description: z.ZodString;
    services: z.ZodArray<z.ZodString, "many">;
    leadAgent: z.ZodString;
    color: z.ZodString;
    activeProjects: z.ZodDefault<z.ZodNumber>;
}, "strip", z.ZodTypeAny, {
    code: string;
    id: string;
    description: string;
    nameFa: string;
    nameEn: string;
    domain: string;
    services: string[];
    leadAgent: string;
    color: string;
    activeProjects: number;
}, {
    code: string;
    id: string;
    description: string;
    nameFa: string;
    nameEn: string;
    domain: string;
    services: string[];
    leadAgent: string;
    color: string;
    activeProjects?: number | undefined;
}>;
export type Hub = z.infer<typeof hubSchema>;
export declare const agentSchema: z.ZodObject<{
    id: z.ZodString;
    name: z.ZodString;
    role: z.ZodString;
    hubCode: z.ZodString;
    avatar: z.ZodOptional<z.ZodString>;
    model: z.ZodOptional<z.ZodString>;
    capabilities: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
    status: z.ZodDefault<z.ZodEnum<["active", "idle", "training", "offline"]>>;
    description: z.ZodOptional<z.ZodString>;
    systemPrompt: z.ZodOptional<z.ZodString>;
    lastActiveAt: z.ZodOptional<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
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
}, {
    id: string;
    name: string;
    role: string;
    hubCode: string;
    status?: "active" | "idle" | "training" | "offline" | undefined;
    description?: string | undefined;
    avatar?: string | undefined;
    model?: string | undefined;
    capabilities?: string[] | undefined;
    systemPrompt?: string | undefined;
    lastActiveAt?: Date | undefined;
}>;
export type Agent = z.infer<typeof agentSchema>;
export declare const sopSchema: z.ZodObject<{
    id: z.ZodString;
    title: z.ZodString;
    hubCode: z.ZodOptional<z.ZodString>;
    phase: z.ZodOptional<z.ZodNumber>;
    content: z.ZodString;
    version: z.ZodDefault<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
    updatedAt: z.ZodDefault<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    id: string;
    updatedAt: Date;
    title: string;
    tags: string[];
    content: string;
    version: string;
    phase?: number | undefined;
    hubCode?: string | undefined;
}, {
    id: string;
    title: string;
    content: string;
    updatedAt?: Date | undefined;
    tags?: string[] | undefined;
    phase?: number | undefined;
    hubCode?: string | undefined;
    version?: string | undefined;
}>;
export type SOP = z.infer<typeof sopSchema>;
export declare const promptSchema: z.ZodObject<{
    id: z.ZodString;
    title: z.ZodString;
    category: z.ZodString;
    hubCode: z.ZodOptional<z.ZodString>;
    promptText: z.ZodString;
    variables: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
    modelRecommendation: z.ZodOptional<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
}, "strip", z.ZodTypeAny, {
    id: string;
    title: string;
    tags: string[];
    category: string;
    promptText: string;
    variables: string[];
    hubCode?: string | undefined;
    modelRecommendation?: string | undefined;
}, {
    id: string;
    title: string;
    category: string;
    promptText: string;
    tags?: string[] | undefined;
    hubCode?: string | undefined;
    variables?: string[] | undefined;
    modelRecommendation?: string | undefined;
}>;
export type Prompt = z.infer<typeof promptSchema>;
export declare const knowledgeDocSchema: z.ZodObject<{
    id: z.ZodString;
    title: z.ZodString;
    category: z.ZodOptional<z.ZodString>;
    content: z.ZodString;
    hubCode: z.ZodOptional<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    id: string;
    createdAt: Date;
    updatedAt: Date;
    title: string;
    tags: string[];
    content: string;
    hubCode?: string | undefined;
    category?: string | undefined;
}, {
    id: string;
    title: string;
    content: string;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    tags?: string[] | undefined;
    hubCode?: string | undefined;
    category?: string | undefined;
}>;
export type KnowledgeDoc = z.infer<typeof knowledgeDocSchema>;
export declare const crmContactCreateSchema: z.ZodObject<{
    name: z.ZodString;
    email: z.ZodString;
    phone: z.ZodOptional<z.ZodString>;
    company: z.ZodOptional<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
    source: z.ZodDefault<z.ZodEnum<["website", "referral", "social", "direct", "other"]>>;
    notes: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    email: string;
    source: "website" | "referral" | "social" | "direct" | "other";
    tags: string[];
    name: string;
    phone?: string | undefined;
    company?: string | undefined;
    notes?: string | undefined;
}, {
    email: string;
    name: string;
    phone?: string | undefined;
    company?: string | undefined;
    notes?: string | undefined;
    source?: "website" | "referral" | "social" | "direct" | "other" | undefined;
    tags?: string[] | undefined;
}>;
export declare const crmContactSchema: z.ZodObject<{
    name: z.ZodString;
    email: z.ZodString;
    phone: z.ZodOptional<z.ZodString>;
    company: z.ZodOptional<z.ZodString>;
    tags: z.ZodDefault<z.ZodArray<z.ZodString, "many">>;
    source: z.ZodDefault<z.ZodEnum<["website", "referral", "social", "direct", "other"]>>;
    notes: z.ZodOptional<z.ZodString>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    status: z.ZodDefault<z.ZodEnum<["active", "inactive", "blocked"]>>;
    assignedTo: z.ZodOptional<z.ZodString>;
    lastContactAt: z.ZodOptional<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    status: "active" | "blocked" | "inactive";
    id: string;
    createdAt: Date;
    updatedAt: Date;
    email: string;
    source: "website" | "referral" | "social" | "direct" | "other";
    tags: string[];
    name: string;
    phone?: string | undefined;
    company?: string | undefined;
    notes?: string | undefined;
    assignedTo?: string | undefined;
    lastContactAt?: Date | undefined;
}, {
    id: string;
    email: string;
    name: string;
    status?: "active" | "blocked" | "inactive" | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    phone?: string | undefined;
    company?: string | undefined;
    notes?: string | undefined;
    source?: "website" | "referral" | "social" | "direct" | "other" | undefined;
    assignedTo?: string | undefined;
    tags?: string[] | undefined;
    lastContactAt?: Date | undefined;
}>;
export type CRMContact = z.infer<typeof crmContactSchema>;
export type CRMContactCreate = z.infer<typeof crmContactCreateSchema>;
export declare const crmActivityCreateSchema: z.ZodObject<{
    contactId: z.ZodString;
    type: z.ZodEnum<["call", "meeting", "email", "note", "task"]>;
    title: z.ZodString;
    note: z.ZodOptional<z.ZodString>;
    dueAt: z.ZodOptional<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    type: "email" | "call" | "meeting" | "note" | "task";
    title: string;
    contactId: string;
    note?: string | undefined;
    dueAt?: Date | undefined;
}, {
    type: "email" | "call" | "meeting" | "note" | "task";
    title: string;
    contactId: string;
    note?: string | undefined;
    dueAt?: Date | undefined;
}>;
export declare const crmActivitySchema: z.ZodObject<{
    contactId: z.ZodString;
    type: z.ZodEnum<["call", "meeting", "email", "note", "task"]>;
    title: z.ZodString;
    note: z.ZodOptional<z.ZodString>;
    dueAt: z.ZodOptional<z.ZodDate>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    completedAt: z.ZodOptional<z.ZodDate>;
    createdBy: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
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
}, {
    type: "email" | "call" | "meeting" | "note" | "task";
    id: string;
    title: string;
    contactId: string;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    note?: string | undefined;
    dueAt?: Date | undefined;
    completedAt?: Date | undefined;
    createdBy?: string | undefined;
}>;
export type CRMActivity = z.infer<typeof crmActivitySchema>;
export type CRMActivityCreate = z.infer<typeof crmActivityCreateSchema>;
export declare const cmsFieldSchema: z.ZodObject<{
    name: z.ZodString;
    type: z.ZodEnum<["text", "richtext", "number", "boolean", "date", "select", "multiselect", "media", "reference", "json", "slug"]>;
    required: z.ZodDefault<z.ZodBoolean>;
    options: z.ZodOptional<z.ZodArray<z.ZodString, "many">>;
    defaultValue: z.ZodOptional<z.ZodUnknown>;
}, "strip", z.ZodTypeAny, {
    type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
    name: string;
    required: boolean;
    options?: string[] | undefined;
    defaultValue?: unknown;
}, {
    type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
    name: string;
    options?: string[] | undefined;
    required?: boolean | undefined;
    defaultValue?: unknown;
}>;
export declare const cmsSchemaCreateSchema: z.ZodObject<{
    name: z.ZodString;
    slug: z.ZodString;
    description: z.ZodOptional<z.ZodString>;
    fields: z.ZodArray<z.ZodObject<{
        name: z.ZodString;
        type: z.ZodEnum<["text", "richtext", "number", "boolean", "date", "select", "multiselect", "media", "reference", "json", "slug"]>;
        required: z.ZodDefault<z.ZodBoolean>;
        options: z.ZodOptional<z.ZodArray<z.ZodString, "many">>;
        defaultValue: z.ZodOptional<z.ZodUnknown>;
    }, "strip", z.ZodTypeAny, {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        required: boolean;
        options?: string[] | undefined;
        defaultValue?: unknown;
    }, {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        options?: string[] | undefined;
        required?: boolean | undefined;
        defaultValue?: unknown;
    }>, "many">;
}, "strip", z.ZodTypeAny, {
    name: string;
    slug: string;
    fields: {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        required: boolean;
        options?: string[] | undefined;
        defaultValue?: unknown;
    }[];
    description?: string | undefined;
}, {
    name: string;
    slug: string;
    fields: {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        options?: string[] | undefined;
        required?: boolean | undefined;
        defaultValue?: unknown;
    }[];
    description?: string | undefined;
}>;
export declare const cmsSchemaSchema: z.ZodObject<{
    name: z.ZodString;
    slug: z.ZodString;
    description: z.ZodOptional<z.ZodString>;
    fields: z.ZodArray<z.ZodObject<{
        name: z.ZodString;
        type: z.ZodEnum<["text", "richtext", "number", "boolean", "date", "select", "multiselect", "media", "reference", "json", "slug"]>;
        required: z.ZodDefault<z.ZodBoolean>;
        options: z.ZodOptional<z.ZodArray<z.ZodString, "many">>;
        defaultValue: z.ZodOptional<z.ZodUnknown>;
    }, "strip", z.ZodTypeAny, {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        required: boolean;
        options?: string[] | undefined;
        defaultValue?: unknown;
    }, {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        options?: string[] | undefined;
        required?: boolean | undefined;
        defaultValue?: unknown;
    }>, "many">;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    createdBy: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    id: string;
    createdAt: Date;
    updatedAt: Date;
    name: string;
    slug: string;
    fields: {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        required: boolean;
        options?: string[] | undefined;
        defaultValue?: unknown;
    }[];
    description?: string | undefined;
    createdBy?: string | undefined;
}, {
    id: string;
    name: string;
    slug: string;
    fields: {
        type: "number" | "boolean" | "json" | "date" | "text" | "richtext" | "select" | "multiselect" | "media" | "reference" | "slug";
        name: string;
        options?: string[] | undefined;
        required?: boolean | undefined;
        defaultValue?: unknown;
    }[];
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    description?: string | undefined;
    createdBy?: string | undefined;
}>;
export type CMSSchema = z.infer<typeof cmsSchemaSchema>;
export type CMSSchemaCreate = z.infer<typeof cmsSchemaCreateSchema>;
export declare const cmsRecordCreateSchema: z.ZodObject<{
    schemaSlug: z.ZodString;
    data: z.ZodRecord<z.ZodString, z.ZodUnknown>;
    slug: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    data: Record<string, unknown>;
    schemaSlug: string;
    slug?: string | undefined;
}, {
    data: Record<string, unknown>;
    schemaSlug: string;
    slug?: string | undefined;
}>;
export declare const cmsRecordSchema: z.ZodObject<{
    schemaSlug: z.ZodString;
    data: z.ZodRecord<z.ZodString, z.ZodUnknown>;
    slug: z.ZodOptional<z.ZodString>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    status: z.ZodDefault<z.ZodEnum<["draft", "review", "published", "archived"]>>;
    publishedAt: z.ZodOptional<z.ZodDate>;
    authorId: z.ZodOptional<z.ZodString>;
    version: z.ZodDefault<z.ZodNumber>;
}, "strip", z.ZodTypeAny, {
    status: "draft" | "archived" | "review" | "published";
    data: Record<string, unknown>;
    id: string;
    createdAt: Date;
    updatedAt: Date;
    version: number;
    schemaSlug: string;
    slug?: string | undefined;
    publishedAt?: Date | undefined;
    authorId?: string | undefined;
}, {
    data: Record<string, unknown>;
    id: string;
    schemaSlug: string;
    status?: "draft" | "archived" | "review" | "published" | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    version?: number | undefined;
    slug?: string | undefined;
    publishedAt?: Date | undefined;
    authorId?: string | undefined;
}>;
export type CMSRecord = z.infer<typeof cmsRecordSchema>;
export type CMSRecordCreate = z.infer<typeof cmsRecordCreateSchema>;
export declare const erpInvoiceCreateSchema: z.ZodObject<{
    projectId: z.ZodOptional<z.ZodString>;
    clientName: z.ZodString;
    items: z.ZodArray<z.ZodObject<{
        description: z.ZodString;
        quantity: z.ZodNumber;
        unitPrice: z.ZodNumber;
    }, "strip", z.ZodTypeAny, {
        description: string;
        quantity: number;
        unitPrice: number;
    }, {
        description: string;
        quantity: number;
        unitPrice: number;
    }>, "many">;
    currency: z.ZodDefault<z.ZodEnum<["IRR", "USD", "EUR"]>>;
    dueAt: z.ZodDate;
    notes: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    clientName: string;
    dueAt: Date;
    items: {
        description: string;
        quantity: number;
        unitPrice: number;
    }[];
    currency: "IRR" | "USD" | "EUR";
    projectId?: string | undefined;
    notes?: string | undefined;
}, {
    clientName: string;
    dueAt: Date;
    items: {
        description: string;
        quantity: number;
        unitPrice: number;
    }[];
    projectId?: string | undefined;
    notes?: string | undefined;
    currency?: "IRR" | "USD" | "EUR" | undefined;
}>;
export declare const erpInvoiceSchema: z.ZodObject<{
    projectId: z.ZodOptional<z.ZodString>;
    clientName: z.ZodString;
    items: z.ZodArray<z.ZodObject<{
        description: z.ZodString;
        quantity: z.ZodNumber;
        unitPrice: z.ZodNumber;
    }, "strip", z.ZodTypeAny, {
        description: string;
        quantity: number;
        unitPrice: number;
    }, {
        description: string;
        quantity: number;
        unitPrice: number;
    }>, "many">;
    currency: z.ZodDefault<z.ZodEnum<["IRR", "USD", "EUR"]>>;
    dueAt: z.ZodDate;
    notes: z.ZodOptional<z.ZodString>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    invoiceNumber: z.ZodString;
    totalAmount: z.ZodNumber;
    paidAmount: z.ZodDefault<z.ZodNumber>;
    status: z.ZodDefault<z.ZodEnum<["draft", "sent", "partial", "paid", "overdue", "cancelled"]>>;
    issuedAt: z.ZodDefault<z.ZodDate>;
    payments: z.ZodDefault<z.ZodArray<z.ZodObject<{
        amount: z.ZodNumber;
        method: z.ZodString;
        paidAt: z.ZodDate;
        note: z.ZodOptional<z.ZodString>;
    }, "strip", z.ZodTypeAny, {
        amount: number;
        method: string;
        paidAt: Date;
        note?: string | undefined;
    }, {
        amount: number;
        method: string;
        paidAt: Date;
        note?: string | undefined;
    }>, "many">>;
}, "strip", z.ZodTypeAny, {
    status: "draft" | "sent" | "partial" | "paid" | "overdue" | "cancelled";
    id: string;
    createdAt: Date;
    updatedAt: Date;
    clientName: string;
    dueAt: Date;
    items: {
        description: string;
        quantity: number;
        unitPrice: number;
    }[];
    currency: "IRR" | "USD" | "EUR";
    invoiceNumber: string;
    totalAmount: number;
    paidAmount: number;
    issuedAt: Date;
    payments: {
        amount: number;
        method: string;
        paidAt: Date;
        note?: string | undefined;
    }[];
    projectId?: string | undefined;
    notes?: string | undefined;
}, {
    id: string;
    clientName: string;
    dueAt: Date;
    items: {
        description: string;
        quantity: number;
        unitPrice: number;
    }[];
    invoiceNumber: string;
    totalAmount: number;
    status?: "draft" | "sent" | "partial" | "paid" | "overdue" | "cancelled" | undefined;
    projectId?: string | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    notes?: string | undefined;
    currency?: "IRR" | "USD" | "EUR" | undefined;
    paidAmount?: number | undefined;
    issuedAt?: Date | undefined;
    payments?: {
        amount: number;
        method: string;
        paidAt: Date;
        note?: string | undefined;
    }[] | undefined;
}>;
export type ERPInvoice = z.infer<typeof erpInvoiceSchema>;
export type ERPInvoiceCreate = z.infer<typeof erpInvoiceCreateSchema>;
export declare const erpOKRCreateSchema: z.ZodObject<{
    title: z.ZodString;
    quarter: z.ZodString;
    keyResults: z.ZodDefault<z.ZodArray<z.ZodObject<{
        id: z.ZodString;
        title: z.ZodString;
        target: z.ZodNumber;
        current: z.ZodDefault<z.ZodNumber>;
        unit: z.ZodDefault<z.ZodString>;
    }, "strip", z.ZodTypeAny, {
        id: string;
        title: string;
        target: number;
        current: number;
        unit: string;
    }, {
        id: string;
        title: string;
        target: number;
        current?: number | undefined;
        unit?: string | undefined;
    }>, "many">>;
    ownerId: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    title: string;
    quarter: string;
    keyResults: {
        id: string;
        title: string;
        target: number;
        current: number;
        unit: string;
    }[];
    ownerId?: string | undefined;
}, {
    title: string;
    quarter: string;
    ownerId?: string | undefined;
    keyResults?: {
        id: string;
        title: string;
        target: number;
        current?: number | undefined;
        unit?: string | undefined;
    }[] | undefined;
}>;
export declare const erpOKRSchema: z.ZodObject<{
    title: z.ZodString;
    quarter: z.ZodString;
    keyResults: z.ZodDefault<z.ZodArray<z.ZodObject<{
        id: z.ZodString;
        title: z.ZodString;
        target: z.ZodNumber;
        current: z.ZodDefault<z.ZodNumber>;
        unit: z.ZodDefault<z.ZodString>;
    }, "strip", z.ZodTypeAny, {
        id: string;
        title: string;
        target: number;
        current: number;
        unit: string;
    }, {
        id: string;
        title: string;
        target: number;
        current?: number | undefined;
        unit?: string | undefined;
    }>, "many">>;
    ownerId: z.ZodOptional<z.ZodString>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    progress: z.ZodDefault<z.ZodNumber>;
    status: z.ZodDefault<z.ZodEnum<["on_track", "at_risk", "behind", "completed"]>>;
}, "strip", z.ZodTypeAny, {
    status: "completed" | "on_track" | "at_risk" | "behind";
    id: string;
    createdAt: Date;
    updatedAt: Date;
    title: string;
    quarter: string;
    keyResults: {
        id: string;
        title: string;
        target: number;
        current: number;
        unit: string;
    }[];
    progress: number;
    ownerId?: string | undefined;
}, {
    id: string;
    title: string;
    quarter: string;
    status?: "completed" | "on_track" | "at_risk" | "behind" | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    ownerId?: string | undefined;
    keyResults?: {
        id: string;
        title: string;
        target: number;
        current?: number | undefined;
        unit?: string | undefined;
    }[] | undefined;
    progress?: number | undefined;
}>;
export type ERPOKR = z.infer<typeof erpOKRSchema>;
export type ERPOKRCreate = z.infer<typeof erpOKRCreateSchema>;
export declare const erpVendorCreateSchema: z.ZodObject<{
    name: z.ZodString;
    category: z.ZodString;
    contactPerson: z.ZodOptional<z.ZodString>;
    email: z.ZodOptional<z.ZodString>;
    phone: z.ZodOptional<z.ZodString>;
    notes: z.ZodOptional<z.ZodString>;
}, "strip", z.ZodTypeAny, {
    name: string;
    category: string;
    email?: string | undefined;
    phone?: string | undefined;
    notes?: string | undefined;
    contactPerson?: string | undefined;
}, {
    name: string;
    category: string;
    email?: string | undefined;
    phone?: string | undefined;
    notes?: string | undefined;
    contactPerson?: string | undefined;
}>;
export declare const erpVendorSchema: z.ZodObject<{
    name: z.ZodString;
    category: z.ZodString;
    contactPerson: z.ZodOptional<z.ZodString>;
    email: z.ZodOptional<z.ZodString>;
    phone: z.ZodOptional<z.ZodString>;
    notes: z.ZodOptional<z.ZodString>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    status: z.ZodDefault<z.ZodEnum<["active", "inactive"]>>;
}, "strip", z.ZodTypeAny, {
    status: "active" | "inactive";
    id: string;
    createdAt: Date;
    updatedAt: Date;
    name: string;
    category: string;
    email?: string | undefined;
    phone?: string | undefined;
    notes?: string | undefined;
    contactPerson?: string | undefined;
}, {
    id: string;
    name: string;
    category: string;
    status?: "active" | "inactive" | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    email?: string | undefined;
    phone?: string | undefined;
    notes?: string | undefined;
    contactPerson?: string | undefined;
}>;
export type ERPVendor = z.infer<typeof erpVendorSchema>;
export type ERPVendorCreate = z.infer<typeof erpVendorCreateSchema>;
export declare const nexusPartnerCreateSchema: z.ZodObject<{
    name: z.ZodString;
    domain: z.ZodString;
    tier: z.ZodDefault<z.ZodEnum<["strategic", "technology", "creative", "affiliate"]>>;
    contactEmail: z.ZodOptional<z.ZodString>;
    sharePercent: z.ZodOptional<z.ZodNumber>;
}, "strip", z.ZodTypeAny, {
    domain: string;
    name: string;
    tier: "strategic" | "technology" | "creative" | "affiliate";
    contactEmail?: string | undefined;
    sharePercent?: number | undefined;
}, {
    domain: string;
    name: string;
    tier?: "strategic" | "technology" | "creative" | "affiliate" | undefined;
    contactEmail?: string | undefined;
    sharePercent?: number | undefined;
}>;
export declare const nexusPartnerSchema: z.ZodObject<{
    name: z.ZodString;
    domain: z.ZodString;
    tier: z.ZodDefault<z.ZodEnum<["strategic", "technology", "creative", "affiliate"]>>;
    contactEmail: z.ZodOptional<z.ZodString>;
    sharePercent: z.ZodOptional<z.ZodNumber>;
} & {
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    status: z.ZodDefault<z.ZodEnum<["active", "pending", "inactive"]>>;
}, "strip", z.ZodTypeAny, {
    status: "active" | "inactive" | "pending";
    id: string;
    createdAt: Date;
    updatedAt: Date;
    domain: string;
    name: string;
    tier: "strategic" | "technology" | "creative" | "affiliate";
    contactEmail?: string | undefined;
    sharePercent?: number | undefined;
}, {
    id: string;
    domain: string;
    name: string;
    status?: "active" | "inactive" | "pending" | undefined;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    tier?: "strategic" | "technology" | "creative" | "affiliate" | undefined;
    contactEmail?: string | undefined;
    sharePercent?: number | undefined;
}>;
export type NexusPartner = z.infer<typeof nexusPartnerSchema>;
export type NexusPartnerCreate = z.infer<typeof nexusPartnerCreateSchema>;
export declare const auditLogSchema: z.ZodObject<{
    id: z.ZodString;
    userId: z.ZodString;
    userEmail: z.ZodOptional<z.ZodString>;
    action: z.ZodEnum<["create", "update", "delete", "login", "logout", "export", "publish", "advance_phase", "role_change"]>;
    entity: z.ZodString;
    entityId: z.ZodString;
    changes: z.ZodOptional<z.ZodRecord<z.ZodString, z.ZodUnknown>>;
    ipAddress: z.ZodOptional<z.ZodString>;
    timestamp: z.ZodDefault<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    timestamp: Date;
    id: string;
    userId: string;
    action: "create" | "update" | "delete" | "login" | "logout" | "export" | "publish" | "advance_phase" | "role_change";
    entity: string;
    entityId: string;
    userEmail?: string | undefined;
    changes?: Record<string, unknown> | undefined;
    ipAddress?: string | undefined;
}, {
    id: string;
    userId: string;
    action: "create" | "update" | "delete" | "login" | "logout" | "export" | "publish" | "advance_phase" | "role_change";
    entity: string;
    entityId: string;
    timestamp?: Date | undefined;
    userEmail?: string | undefined;
    changes?: Record<string, unknown> | undefined;
    ipAddress?: string | undefined;
}>;
export type AuditLog = z.infer<typeof auditLogSchema>;
export declare const userRoleSchema: z.ZodEnum<["admin", "manager", "editor", "viewer"]>;
export declare const userProfileSchema: z.ZodObject<{
    createdAt: z.ZodDefault<z.ZodDate>;
    updatedAt: z.ZodDefault<z.ZodDate>;
    id: z.ZodString;
    email: z.ZodString;
    displayName: z.ZodOptional<z.ZodString>;
    photoURL: z.ZodOptional<z.ZodString>;
    role: z.ZodDefault<z.ZodEnum<["admin", "manager", "editor", "viewer"]>>;
    isActive: z.ZodDefault<z.ZodBoolean>;
    lastLoginAt: z.ZodOptional<z.ZodDate>;
}, "strip", z.ZodTypeAny, {
    id: string;
    createdAt: Date;
    updatedAt: Date;
    email: string;
    role: "admin" | "manager" | "editor" | "viewer";
    isActive: boolean;
    displayName?: string | undefined;
    photoURL?: string | undefined;
    lastLoginAt?: Date | undefined;
}, {
    id: string;
    email: string;
    createdAt?: Date | undefined;
    updatedAt?: Date | undefined;
    role?: "admin" | "manager" | "editor" | "viewer" | undefined;
    displayName?: string | undefined;
    photoURL?: string | undefined;
    isActive?: boolean | undefined;
    lastLoginAt?: Date | undefined;
}>;
export declare const userUpdateRoleSchema: z.ZodObject<{
    targetUid: z.ZodString;
    role: z.ZodEnum<["admin", "manager", "editor", "viewer"]>;
}, "strip", z.ZodTypeAny, {
    role: "admin" | "manager" | "editor" | "viewer";
    targetUid: string;
}, {
    role: "admin" | "manager" | "editor" | "viewer";
    targetUid: string;
}>;
export type UserProfile = z.infer<typeof userProfileSchema>;
export type UserUpdateRole = z.infer<typeof userUpdateRoleSchema>;
//# sourceMappingURL=schemas.d.ts.map