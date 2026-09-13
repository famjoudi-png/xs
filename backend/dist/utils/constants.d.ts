/**
 * Firestore Collection Names — Single source of truth
 */
export declare const Collections: {
    readonly LEADS: "leads";
    readonly PROJECTS: "projects";
    readonly HUBS: "hubs";
    readonly SERVICES: "services";
    readonly AGENTS: "agents";
    readonly USERS: "users";
    readonly CMS_SCHEMAS: "cms_schemas";
    readonly CMS_RECORDS: "cms_records";
    readonly CRM_CONTACTS: "crm_contacts";
    readonly CRM_ACTIVITIES: "crm_activities";
    readonly ERP_INVOICES: "erp_invoices";
    readonly ERP_OKRS: "erp_okrs";
    readonly ERP_TEAM: "erp_team";
    readonly ERP_VENDORS: "erp_vendors";
    readonly NEXUS_PARTNERS: "nexus_partners";
    readonly KNOWLEDGE_DOCS: "knowledge_docs";
    readonly SOPS: "sops";
    readonly PROMPTS: "prompts";
    readonly AUDIT_LOGS: "audit_logs";
    readonly SETTINGS: "settings";
    readonly NOTIFICATIONS: "notifications";
};
export type CollectionName = typeof Collections[keyof typeof Collections];
/**
 * Project phases (0-14) with Persian labels
 */
export declare const PROJECT_PHASES: readonly [{
    readonly phase: 0;
    readonly nameFa: "دریافت درخواست";
    readonly nameEn: "Lead Intake";
    readonly gate: null;
}, {
    readonly phase: 1;
    readonly nameFa: "کشف و تحقیق";
    readonly nameEn: "Discovery";
    readonly gate: "G1_Discovery";
}, {
    readonly phase: 2;
    readonly nameFa: "تحقیق و رقبا";
    readonly nameEn: "Research";
    readonly gate: null;
}, {
    readonly phase: 3;
    readonly nameFa: "استراتژی";
    readonly nameEn: "Strategy";
    readonly gate: "G2_Strategy";
}, {
    readonly phase: 4;
    readonly nameFa: "مودبورد و جهت خلاق";
    readonly nameEn: "Moodboard";
    readonly gate: "G3_Creative";
}, {
    readonly phase: 5;
    readonly nameFa: "سناریو و اسکریپت";
    readonly nameEn: "Script";
    readonly gate: "G4_Script";
}, {
    readonly phase: 6;
    readonly nameFa: "پری‌پروداکشن";
    readonly nameEn: "Pre-Production";
    readonly gate: "G5_ProductionReady";
}, {
    readonly phase: 7;
    readonly nameFa: "تولید";
    readonly nameEn: "Production";
    readonly gate: "G6_ProductionReview";
}, {
    readonly phase: 8;
    readonly nameFa: "پست‌پروداکشن";
    readonly nameEn: "Post-Production";
    readonly gate: "G7_PostProduction";
}, {
    readonly phase: 9;
    readonly nameFa: "کنترل کیفیت";
    readonly nameEn: "QA";
    readonly gate: "G8_QA";
}, {
    readonly phase: 10;
    readonly nameFa: "تأیید مشتری";
    readonly nameEn: "Client Approval";
    readonly gate: "G9_ClientApproval";
}, {
    readonly phase: 11;
    readonly nameFa: "انتشار";
    readonly nameEn: "Distribution";
    readonly gate: null;
}, {
    readonly phase: 12;
    readonly nameFa: "گزارش و تحلیل";
    readonly nameEn: "Analytics";
    readonly gate: null;
}, {
    readonly phase: 13;
    readonly nameFa: "استخراج دانش";
    readonly nameEn: "Knowledge Capture";
    readonly gate: "G10_Knowledge";
}, {
    readonly phase: 14;
    readonly nameFa: "بهبود مستمر";
    readonly nameEn: "Continuous Improvement";
    readonly gate: null;
}];
/**
 * Pipeline stages for CRM
 */
export declare const PIPELINE_STAGES: readonly ["new", "qualified", "proposal", "negotiation", "won", "lost"];
export type PipelineStage = typeof PIPELINE_STAGES[number];
/**
 * Roles & Permissions Matrix
 */
export declare const ROLES: readonly ["admin", "manager", "editor", "viewer"];
export type UserRole = typeof ROLES[number];
export declare const PERMISSIONS: {
    readonly LEADS_READ: "leads:read";
    readonly LEADS_WRITE: "leads:write";
    readonly LEADS_DELETE: "leads:delete";
    readonly PROJECTS_READ: "projects:read";
    readonly PROJECTS_WRITE: "projects:write";
    readonly PROJECTS_DELETE: "projects:delete";
    readonly PROJECTS_ADVANCE: "projects:advance";
    readonly CMS_READ: "cms:read";
    readonly CMS_WRITE: "cms:write";
    readonly CMS_PUBLISH: "cms:publish";
    readonly ERP_READ: "erp:read";
    readonly ERP_WRITE: "erp:write";
    readonly USERS_MANAGE: "users:manage";
    readonly AUDIT_READ: "audit:read";
};
export type Permission = typeof PERMISSIONS[keyof typeof PERMISSIONS];
export declare const ROLE_PERMISSIONS: Record<UserRole, Permission[]>;
//# sourceMappingURL=constants.d.ts.map