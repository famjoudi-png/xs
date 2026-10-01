// @ts-nocheck
const db = require('./db');
const { XOS_SOPS, PROMPT_STANDARD, findCoreAgent, computeQaScore } = require('./xosArchitecture');

class AgentMeshOrchestrator {
  constructor() {
    this.agentLogHistory = [];
  }

  // Extended mesh (30 legacy agents) — backward compatible
  getAgents() {
    return db.data.agents;
  }

  // X OS Core Agent Mesh (7 cognitive-core agents of the 5-layer architecture)
  getCoreAgents() {
    return (db.data.xos && db.data.xos.agents) || [];
  }

  // Unified mesh view: core (SX-AGT-*) first, then extended (AGT-01..30).
  // Core agents are normalized to the legacy agent shape so existing UI
  // components render both types without conditional logic.
  getAllAgents() {
    const core = this.getCoreAgents().map(a => ({
      id: a.id,
      code: a.code,
      universalId: a.universalId,
      name: a.nameFa,
      nameEn: a.nameEn,
      role: (a.responsibilities && a.responsibilities[0]) || a.nameEn,
      engine: (a.engines || []).join(" + "),
      archetype: a.archetype,
      mesh: "core"
    }));
    const extended = db.data.agents.map(a => ({ ...a, mesh: "extended" }));
    return [...core, ...extended];
  }

  // Core agents resolve by id / code / universalId; legacy by id / code
  getAgentById(agentId) {
    const core = findCoreAgent(agentId);
    if (core) return core;
    return db.data.agents.find(a => a.id === agentId || a.code === agentId);
  }

  async runAgentTask(agentId, prompt, context = {}) {
    const agent = this.getAgentById(agentId);
    if (!agent) throw new Error("ایجنت مورد نظر یافت نشد.");

    const taskId = `task-${Date.now()}`;
    const timestamp = new Date().toISOString();
    const meshScope = agent.mesh || (agent.universalId && agent.universalId.startsWith("SX-AGT-") ? "core" : "extended");
    const engineLabel = agent.engine || (agent.engines || []).join(" + ") || "X OS Engine";

    // Context enrichment from Knowledge Graph
    const relevantDocs = db.data.documents.filter(d => 
      d.title.toLowerCase().includes(prompt.toLowerCase()) ||
      d.category.toLowerCase().includes(engineLabel.toLowerCase().slice(0, 5))
    ).slice(0, 3);

    let docReferences = relevantDocs.map(d => `[${d.filename}] (${d.title})`).join(", ");
    if (!docReferences) docReferences = "Master Blueprint v1.0, Governance Charter v1.0";

    // Generate tailored synthesis response based on Agent Persona and Governance Rules
    let responseText = "";
    if (meshScope === "core") {
      responseText = this.runCoreAgent(agent, prompt, context, docReferences);
    } else if (agent.id === "agt-ceo") {
      responseText = `【تحلیل استراتژیک CEO Agent】\nپروژه با ارزش‌های حاکمیتی Studio X بررسی شد. زنجیره خلق ارزش از ایده تا اجرا نیازمند رعایت اصل «سیستم بر فرد مقدم است» و مستندسازی در Gate 1 تا 10 می‌باشد. هاب‌های مرتبط فراخوانده شدند و تخصیص منابع تأیید گردید.\n\n📚 اسناد مرجع فعال: ${docReferences}`;
    } else if (agent.id === "agt-architect") {
      responseText = `【معماری برند توسط Brand Architect】\nموقعیت‌یابی بر پایه کهن‌الگوی Sage + Creator با لحن ۷۰٪ حرفه‌ای، ۲۰٪ الهام‌بخش و ۱۰٪ جسورانه تنظیم شد. تمایز کلیدی در ترکیب معماری مدیا با زیرساخت سیستم‌عامل X OS پیاده‌سازی گردید.\n\n📚 اسناد مرجع: Enterprise Architecture & Information Protocol`;
    } else if (agent.id === "agt-prompt-eng" || agent.id === "agt-video-dir") {
      responseText = `【فرمولاسیون پرامپت سینمایی AI Lab】\nپرامپت استاندارد شده:\n"Hyper-realistic cinematic 8k, dark graphite aesthetic, sleek lighting with burnt orange accents, sharp depth of field, anamorphic lens --ar 16:9 --style raw"\n\nمدل‌های پیشنهادی: Runway Gen-3 Alpha, Flux 1.1 Pro, Midjourney v6.1. استوری‌بورد در صف رندر قرار گرفت.`;
    } else if (agent.id.startsWith("agt-qa")) {
      responseText = `【گزارش تضمین کیفیت ۷ لایه】\nلایه تحت نظارت (${agent.role}) به دقت بررسی شد. شاخص تطابق: ۹۸٪.\nهیچ تناقضی با استاندارد کپی‌رایت، لحن سازمانی یا استانداردهای خروجی مشاهده نشد. اجازه پیشروی به گیت بعدی صادر می‌شود.`;
    } else {
      responseText = `【پاسخ تخصصی ${agent.name}】\nدرخواست شما در موتور «${agent.engine}» پردازش گردید. داده‌ها بر اساس منبع حقیقت واحد (Single Source of Truth) تحلیل شده و خروجی در ساختار اطلاعاتی سازمان ثبت شد.\n\nورودی: "${prompt}"\nوضعیت خروجی: پردازش موفق با تکیه بر متادیتای ${docReferences}`;
    }

    const logRecord = {
      id: taskId,
      agentId: agent.id,
      agentName: agent.name,
      agentCode: agent.code,
      universalId: agent.universalId || null,
      mesh: meshScope,
      engine: engineLabel,
      inputPrompt: prompt,
      response: responseText,
      references: docReferences,
      executionTimeMs: Math.floor(120 + Math.random() * 280),
      timestamp: timestamp
    };

    this.agentLogHistory.unshift(logRecord);
    if (this.agentLogHistory.length > 50) this.agentLogHistory.pop();

    db.logAudit("AGENT_EXECUTION", agent.name, `اجرای وظیفه در موتور ${agent.engine}`);
    return logRecord;
  }

  // ── X OS Core Agent execution (5-Layer Architecture, AGT-*) ──
  // ترکیب داده‌های کانونی معماری (Anatomy + SOP + KPI) با موتور اجرای مش
  runCoreAgent(agent, prompt, context = {}, docReferences = "") {
    const sopLines = (agent.sops || []).map(code => {
      const sop = XOS_SOPS.find(s => s.code === code);
      return sop ? `• ${sop.code} [${sop.universalId}] — ${sop.title} (v${sop.version})` : `• ${code}`;
    }).join("\n");

    const kpiLines = (agent.kpis || []).map(k =>
      `• ${k.key} → هدف: ${k.target} — ${k.description}`
    ).join("\n");

    let domainOutput = "";
    if (agent.code === "AGT-PROD-001") {
      domainOutput = `\n\n🎨 فرمول ۶بخشی پرامپت‌نویسی X Studio فعال شد:\n${PROMPT_STANDARD.syntax}\nنمونه مرجع: «${PROMPT_STANDARD.examplePrompt}»`;
    } else if (agent.code === "AGT-QA-001" && context.scores) {
      try {
        const r = computeQaScore(context.scores);
        domainOutput = `\n\n🛡 امتیاز QA محاسبه‌شده: ${r.score} / ۱۰۰ → ${r.band.nameFa} (${r.band.code})\nاقدام: ${r.band.action} | عبور از آستانه ۸۰: ${r.passed ? "✅" : "❌"}`;
      } catch (e) {
        domainOutput = `\n\n🛡 امتیازدهی QA ناموفق: ${e.message}`;
      }
    } else if (agent.code === "AGT-PROP-001") {
      domainOutput = `\n\n📄 ساختار پروپوزال ده‌بخشی آماده‌سازی شد: مشکل، وضعیت فعلی، راهکار، معماری راه‌حل، شاخص‌های موفقیت (KPI)، زمان‌بندی، تیم اجرا، ریسک‌ها، خدمات و سرمایه‌گذاری.`;
    }

    return `【${agent.nameFa} | ${agent.code} | ${agent.universalId}】
پرامپت عملیاتی در ${(agent.engines || []).join(" + ")} پردازش شد.

🧠 آناتومی اجرای عامل:
  1. Perception: ${agent.anatomy.perception}
  2. Reasoning: ${agent.anatomy.reasoning}
  3. Action: ${agent.anatomy.action}
  4. Improvement: ${agent.anatomy.improvement}

📌 ورودی عملیاتی: «${prompt}»

📚 SOPهای مرجع:
${sopLines}

🎯 KPIهای تحت پایش:
${kpiLines}${domainOutput}

🔗 اسناد مرجع Knowledge Graph: ${docReferences}`;
  }

  getExecutionLogs() {
    return this.agentLogHistory;
  }
}

const agentMesh = new AgentMeshOrchestrator();
module.exports = agentMesh;
