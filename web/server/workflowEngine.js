const db = require('./db');

class WorkflowEngine {
  constructor() {
    this.phases = [
      { index: 0, track: "TRACK A — ENTRY", nameFa: "فاز ۰ — ورود و ارزیابی اولیه لید (Lead Intake)", actor: "سیستم + انسان", engine: "Workflow Engine", gate: null },
      { index: 1, track: "TRACK B — RESEARCH", nameFa: "فاز ۱ — کشف و دیسکاوری (Discovery)", actor: "انسان + ایجنت", engine: "Knowledge Engine", gate: "Gate 1 (Discovery Approval)" },
      { index: 2, track: "TRACK B — RESEARCH", nameFa: "فاز ۲ — هوشمندی برند و بازار (Brand & Market Intel)", actor: "ایجنت هوشمند + بازبینی", engine: "Intelligence Engine", gate: "Prep Gate 2" },
      { index: 3, track: "TRACK C — STRATEGY", nameFa: "فاز ۳ — تدوین راهبرد و معماری پیام (Strategy)", actor: "معمار ارشد + ایجنت", engine: "Workflow Engine", gate: "Gate 2 (Strategy Signoff)" },
      { index: 4, track: "TRACK C — STRATEGY", nameFa: "فاز ۴ — برنامه‌ریزی و کانسپت خلاق (Creative Planning)", actor: "کارگردان خلاقیت", engine: "Experience Engine", gate: "Gate 3 (Creative Concept Gate)" },
      { index: 5, track: "TRACK D — PRODUCTION", nameFa: "فاز ۵ — پیش‌تولید و هماهنگی (Pre-Production)", actor: "تیم تولید + ایجنت پرامپت", engine: "Workflow Engine", gate: "Gate 4 (Pre-Production Readiness)" },
      { index: 6, track: "TRACK D — PRODUCTION", nameFa: "فاز ۶ — تولید رسانه و جنریت AI (Production)", actor: "استودیو رسانه + مدل‌های GenAI", engine: "Workflow Engine", gate: "Gate 5 (Production Wrap)" },
      { index: 7, track: "TRACK D — PRODUCTION", nameFa: "فاز ۷ — پس‌تولید، تدوین و صدا (Post-Production)", actor: "تدوینگر + ایجنت صدا", engine: "Workflow Engine", gate: "Gate 6 (Post-Production Polish)" },
      { index: 8, track: "TRACK D — PRODUCTION", nameFa: "فاز ۸ — تضمین کیفیت ۷ لایه (7-Layer QA)", actor: "مش ایجنت‌های QA + مدیر کنترل کیفیت", engine: "Governance Engine", gate: "Gate 7 (QA Signoff)" },
      { index: 9, track: "TRACK D — PRODUCTION", nameFa: "فاز ۹ — بازبینی کارفرما و اصلاحات (Client Review)", actor: "کارفرما + مدیر پروژه", engine: "Experience Engine", gate: "Gate 8 (Client Acceptance)" },
      { index: 10, track: "TRACK D — PRODUCTION", nameFa: "فاز ۱۰ — تحویل مستر نهایی (Master Delivery)", actor: "مدیر پروژه", engine: "Workflow Engine", gate: "Gate 8b (Delivery Signoff)" },
      { index: 11, track: "TRACK D — PRODUCTION", nameFa: "فاز ۱۱ — انتشار و توزیع چندکاناله (Publishing)", actor: "تیم رسانه و توزیع", engine: "Workflow Engine", gate: "Gate 9 (Publishing Gate)" },
      { index: 12, track: "TRACK D — PRODUCTION", nameFa: "فاز ۱۲ — تحلیل عملکرد و داده‌ها (Analytics)", actor: "ایجنت آنالیتیکس", engine: "Intelligence Engine", gate: null },
      { index: 13, track: "TRACK D — PRODUCTION", nameFa: "فاز ۱۳ — ثبت دانش و درس‌آموخته‌ها (Knowledge Capture)", actor: "ایجنت استخراج دانش + تیم", engine: "Knowledge Engine", gate: "Gate 10 (Project Close Gate)" },
      { index: 14, track: "TRACK D — PRODUCTION", nameFa: "فاز ۱۴ — حلقه خودتکاملی و بازخورد (Continuous Improvement)", actor: "موتور تکامل", engine: "Evolution Engine", gate: "Feedback to Strategy" }
    ];

    this.qaLayers = [
      { layer: 1, name: "QA بریف و اهداف اولیه (Brief Alignment)", agent: "QA Brief Agent", status: "passed" },
      { layer: 2, name: "QA لحن و هویت برند (Brand Tone & Voice)", agent: "QA Tone Agent", status: "passed" },
      { layer: 3, name: "QA استانداردهای بصری و زیبایی‌شناسی (Visual Aesthetics)", agent: "QA Visual Agent", status: "passed" },
      { layer: 4, name: "QA مشخصات فنی، رزولوشن و رندرها (Technical Specs)", agent: "QA Tech Agent", status: "passed" },
      { layer: 5, name: "QA ادبیات، املا و نگارش فارسی/انگلیسی (Copy & Grammar)", agent: "QA Copy Agent", status: "passed" },
      { layer: 6, name: "QA کپی‌رایت، لایسنس فونت و حقوق فکری (Legal & IP)", agent: "QA Legal Agent", status: "passed" },
      { layer: 7, name: "QA پولیش و تأییدیه نهایی (Final Polish Signoff)", agent: "QA Polish Agent", status: "passed" }
    ];
  }

  getWorkflowPhases() {
    return this.phases;
  }

  getQaLayers() {
    return this.qaLayers;
  }

  createLead(leadData) {
    const todayStr = new Date().toISOString().slice(0, 10).replace(/-/g, '');
    const randomSuffix = Math.floor(100 + Math.random() * 900);
    const code = `XST-LEAD-${todayStr}-${randomSuffix}`;

    const clientName = leadData.clientName || leadData.name || leadData.contactName || leadData.companyName || "کارفرمای جدید";
    const contactPerson = leadData.contactPerson || leadData.name || leadData.contactName || "";
    const email = leadData.email || leadData.contactEmail || "";
    const phone = leadData.phone || leadData.contactPhone || "";
    const projectTitle = leadData.projectTitle || leadData.serviceFamily || leadData.serviceType || "پروژه ثبت‌شده از وب‌سایت";
    const budgetTier = leadData.budgetTier || (leadData.budgetEstimateUsd ? `$${leadData.budgetEstimateUsd}` : "پایه (۵۰ تا ۱۰۰ میلیون تومان)");

    const newLead = {
      id: `lead-${Date.now()}`,
      code: code,
      clientName: clientName,
      contactPerson: contactPerson,
      email: email,
      phone: phone,
      projectTitle: projectTitle,
      selectedHubs: leadData.selectedHubs || ["X Architectury", "X Creative"],
      budgetTier: budgetTier,
      urgency: leadData.urgency || "عادی",
      status: "New Intake",
      score: 85,
      notes: leadData.notes || "ثبت شده از طریق فرم آنلاین صفحه اصلی Studio X.",
      createdAt: new Date().toISOString()
    };

    db.data.leads.unshift(newLead);
    db.logAudit("LEAD_CREATED", contactPerson || "Guest", `ثبت لید جدید با کد ${code}`);
    db.save();
    return newLead;
  }

  convertLeadToProject(leadId, projectOverrides = {}) {
    const lead = db.data.leads.find(l => l.id === leadId || l.code === leadId);
    if (!lead) throw new Error("لید مورد نظر یافت نشد.");

    const todayStr = new Date().toISOString().slice(0, 10).replace(/-/g, '');
    const randomNum = Math.floor(1000 + Math.random() * 9000);
    const projectCode = `XST-PRJ-${todayStr}-${randomNum}`;

    const newProject = {
      id: `prj-${Date.now()}`,
      code: projectCode,
      title: projectOverrides.title || lead.projectTitle,
      client: lead.clientName,
      leadId: lead.id,
      hubId: projectOverrides.hubId || "hub-architectury",
      currentPhaseIndex: 1, // Start at Phase 1 Discovery
      currentPhaseName: this.phases[1].nameFa,
      track: this.phases[1].track,
      progress: 10,
      budget: projectOverrides.budget || lead.budgetTier,
      assignedTeam: ["پیمان جودی (Lead)", "Brand Architect Agent", "Creative Director Agent"],
      stageGates: [
        { gate: 1, name: "Discovery Approval", status: "pending", date: null },
        { gate: 2, name: "Strategy & Intelligence Signoff", status: "locked" },
        { gate: 3, name: "Creative Concept Gate", status: "locked" },
        { gate: 4, name: "Pre-Production Readiness", status: "locked" },
        { gate: 5, name: "Production Wrap", status: "locked" },
        { gate: 6, name: "Post-Production Polish", status: "locked" },
        { gate: 7, name: "7-Layer QA Verification", status: "locked" },
        { gate: 8, name: "Client Acceptance", status: "locked" },
        { gate: 9, name: "Publishing & Launch", status: "locked" },
        { gate: 10, name: "Knowledge Capture & Close", status: "locked" }
      ],
      tasks: [
        { id: `tsk-${Date.now()}-1`, title: "تنظیم جلسه دیسکاوری با کارفرما و تکمیل فرم دیسکاوری", status: "todo", assignee: "Project Lead" },
        { id: `tsk-${Date.now()}-2`, title: "استخراج Project Brief اولیه توسط Discovery Agent", status: "todo", assignee: "Knowledge Engine" }
      ],
      createdAt: new Date().toISOString()
    };

    lead.status = "Converted to Project";
    db.data.projects.unshift(newProject);
    db.logAudit("LEAD_CONVERTED", "System Admin", `تبدیل لید ${lead.code} به پروژه ${projectCode}`);
    db.save();
    return newProject;
  }

  resolveHubId(hubInput) {
    if (!hubInput) return "hub-architectury";
    const hubs = db.data.hubs || [];
    const needle = String(hubInput).toLowerCase();
    const found = hubs.find(h => h.id === hubInput ||
      (h.name && String(h.name).toLowerCase() === needle) ||
      (h.title && String(h.title).toLowerCase() === needle));
    return found ? found.id : "hub-architectury";
  }

  // Direct project creation (Dashboard "New Project" dialog) — same 15-phase
  // shape as convertLeadToProject, but without a source lead.
  createProject(overrides = {}) {
    const title = String(overrides.title || overrides.name || '').trim();
    if (!title) throw new Error("نام پروژه الزامی است.");

    const now = Date.now();
    const todayStr = new Date(now).toISOString().slice(0, 10).replace(/-/g, '');
    const randomNum = Math.floor(1000 + Math.random() * 9000);
    const projectCode = `XST-PRJ-${todayStr}-${randomNum}`;

    const newProject = {
      id: `prj-${now}`,
      code: projectCode,
      title: title,
      client: overrides.client || "Studio X Direct",
      description: overrides.description || "",
      status: overrides.status || "planning",
      hubId: this.resolveHubId(overrides.hubId || overrides.hub),
      currentPhaseIndex: 1, // Start at Phase 1 Discovery
      currentPhaseName: this.phases[1].nameFa,
      track: this.phases[1].track,
      progress: 10,
      budget: overrides.budget || "توافقی",
      assignedTeam: ["پیمان جودی (Lead)", "Brand Architect Agent", "Creative Director Agent"],
      stageGates: [
        { gate: 1, name: "Discovery Approval", status: "pending", date: null },
        { gate: 2, name: "Strategy & Intelligence Signoff", status: "locked" },
        { gate: 3, name: "Creative Concept Gate", status: "locked" },
        { gate: 4, name: "Pre-Production Readiness", status: "locked" },
        { gate: 5, name: "Production Wrap", status: "locked" },
        { gate: 6, name: "Post-Production Polish", status: "locked" },
        { gate: 7, name: "7-Layer QA Verification", status: "locked" },
        { gate: 8, name: "Client Acceptance", status: "locked" },
        { gate: 9, name: "Publishing & Launch", status: "locked" },
        { gate: 10, name: "Knowledge Capture & Close", status: "locked" }
      ],
      tasks: [
        { id: `tsk-${now}-1`, title: "تنظیم جلسه دیسکاوری و تکمیل فرم دیسکاوری", status: "todo", assignee: "Project Lead" },
        { id: `tsk-${now}-2`, title: "استخراج Project Brief اولیه توسط Discovery Agent", status: "todo", assignee: "Knowledge Engine" }
      ],
      createdAt: new Date(now).toISOString()
    };

    db.data.projects.unshift(newProject);
    db.logAudit("PROJECT_CREATED", "Dashboard", `ایجاد پروژه مستقیم با کد ${projectCode}`);
    db.save();
    return newProject;
  }

  advanceProjectPhase(projectId, approvedBy = "Lead Architect") {
    const project = db.data.projects.find(p => p.id === projectId || p.code === projectId);
    if (!project) throw new Error("پروژه یافت نشد.");

    if (project.currentPhaseIndex < this.phases.length - 1) {
      project.currentPhaseIndex += 1;
      const nextPhase = this.phases[project.currentPhaseIndex];
      project.currentPhaseName = nextPhase.nameFa;
      project.track = nextPhase.track;
      project.progress = Math.min(100, Math.round((project.currentPhaseIndex / 14) * 100));

      // Auto update Stage Gate if associated
      if (nextPhase.gate) {
        const gateObj = project.stageGates.find(g => nextPhase.gate.includes(`Gate ${g.gate}`));
        if (gateObj) {
          gateObj.status = "passed";
          gateObj.approvedBy = approvedBy;
          gateObj.date = new Date().toISOString().slice(0, 10);
        }
      }

      db.logAudit("PHASE_ADVANCED", approvedBy, `انتقال پروژه ${project.code} به ${project.currentPhaseName}`);
      db.save();
      return project;
    } else {
      throw new Error("پروژه در آخرین فاز قرار دارد و چرخه آن تکمیل شده است.");
    }
  }
}

const workflowEngine = new WorkflowEngine();
module.exports = workflowEngine;
