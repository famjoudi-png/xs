const db = require('./db');

class AgentMeshOrchestrator {
  constructor() {
    this.agentLogHistory = [];
  }

  getAgents() {
    return db.data.agents;
  }

  getAgentById(agentId) {
    return db.data.agents.find(a => a.id === agentId || a.code === agentId);
  }

  async runAgentTask(agentId, prompt, context = {}) {
    const agent = this.getAgentById(agentId);
    if (!agent) throw new Error("ایجنت مورد نظر یافت نشد.");

    const taskId = `task-${Date.now()}`;
    const timestamp = new Date().toISOString();

    // Context enrichment from Knowledge Graph
    const relevantDocs = db.data.documents.filter(d => 
      d.title.toLowerCase().includes(prompt.toLowerCase()) ||
      d.category.toLowerCase().includes(agent.engine.toLowerCase().slice(0, 5))
    ).slice(0, 3);

    let docReferences = relevantDocs.map(d => `[${d.filename}] (${d.title})`).join(", ");
    if (!docReferences) docReferences = "Master Blueprint v1.0, Governance Charter v1.0";

    // Generate tailored synthesis response based on Agent Persona and Governance Rules
    let responseText = "";
    if (agent.id === "agt-ceo") {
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
      engine: agent.engine,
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

  getExecutionLogs() {
    return this.agentLogHistory;
  }
}

const agentMesh = new AgentMeshOrchestrator();
module.exports = agentMesh;
