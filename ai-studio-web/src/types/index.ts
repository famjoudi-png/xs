export type StudioHub =
  | 'X_ARCHITECTURY'
  | 'X_CREATIVE'
  | 'X_MEDIA'
  | 'X_PRODUCTION'
  | 'X_DIGITAL'
  | 'X_EXPERIENCE'
  | 'X_ADVERTISING'
  | 'X_AI_LAB';

export const STUDIO_HUB_LABELS: Record<StudioHub, { en: string; fa: string; icon: string; color: string }> = {
  X_ARCHITECTURY: { en: 'X Architectury', fa: 'معماری برند', icon: 'Layout', color: '#00E5FF' },
  X_CREATIVE: { en: 'X Creative', fa: 'استراتژی خلاق', icon: 'Palette', color: '#FF6B00' },
  X_MEDIA: { en: 'X Media', fa: 'شبکه رسانه', icon: 'Mic', color: '#10B981' },
  X_PRODUCTION: { en: 'X Production', fa: 'تولید AI', icon: 'Clapperboard', color: '#8B5CF6' },
  X_DIGITAL: { en: 'X Digital', fa: 'محصولات دیجیتال', icon: 'Monitor', color: '#EC4899' },
  X_EXPERIENCE: { en: 'X Experience', fa: 'طراحی تجربه', icon: 'MousePointer', color: '#F97316' },
  X_ADVERTISING: { en: 'X Advertising', fa: 'کمپین‌ها', icon: 'Megaphone', color: '#EF4444' },
  X_AI_LAB: { en: 'X AI Lab', fa: 'آزمایشگاه AI', icon: 'Brain', color: '#00C8FF' },
};

export const HUB_ORDER: StudioHub[] = [
  'X_ARCHITECTURY',
  'X_CREATIVE',
  'X_MEDIA',
  'X_PRODUCTION',
  'X_DIGITAL',
  'X_EXPERIENCE',
  'X_ADVERTISING',
  'X_AI_LAB',
];

export type ProjectStatus =
  | 'DRAFT'
  | 'IN_PROGRESS'
  | 'COMPLETED'
  | 'REMIXED'
  | 'PUBLISHED'
  | 'ARCHIVED';

export const PROJECT_STATUS_LABELS: Record<ProjectStatus, { en: string; fa: string; color: string }> = {
  DRAFT: { en: 'Draft', fa: 'پیش‌نویس', color: '#6D6D6D' },
  IN_PROGRESS: { en: 'In Progress', fa: 'در حال اجرا', color: '#3B82F6' },
  COMPLETED: { en: 'Completed', fa: 'تکمیل شده', color: '#10B981' },
  REMIXED: { en: 'Remixed', fa: 'ریمیکس شده', color: '#8B5CF6' },
  PUBLISHED: { en: 'Published', fa: 'منتشر شده', color: '#00E5FF' },
  ARCHIVED: { en: 'Archived', fa: 'آرشیو شده', color: '#6D6D6D' },
};

export type LeadSource =
  | 'WEBSITE'
  | 'REFERRAL'
  | 'SOCIAL_MEDIA'
  | 'EMAIL_CAMPAIGN'
  | 'COLD_OUTREACH'
  | 'EVENT'
  | 'PARTNER'
  | 'OTHER';

export type LeadStatus =
  | 'NEW'
  | 'CONTACTED'
  | 'QUALIFIED'
  | 'PROPOSAL_SENT'
  | 'NEGOTIATION'
  | 'WON'
  | 'LOST'
  | 'ARCHIVED';

export const LEAD_STATUS_LABELS: Record<LeadStatus, { en: string; fa: string; color: string }> = {
  NEW: { en: 'New', fa: 'جدید', color: '#3B82F6' },
  CONTACTED: { en: 'Contacted', fa: 'تماس گرفته شده', color: '#00E5FF' },
  QUALIFIED: { en: 'Qualified', fa: 'مثبت', color: '#10B981' },
  PROPOSAL_SENT: { en: 'Proposal Sent', fa: 'پروپوزال ارسال', color: '#F59E0B' },
  NEGOTIATION: { en: 'Negotiation', fa: 'مذاکره', color: '#8B5CF6' },
  WON: { en: 'Won', fa: 'برنده', color: '#10B981' },
  LOST: { en: 'Lost', fa: 'بازنده', color: '#EF4444' },
  ARCHIVED: { en: 'Archived', fa: 'آرشیو', color: '#6D6D6D' },
};

export type TaskPriority = 'HIGH' | 'MEDIUM' | 'LOW';
export type TaskStatus = 'TODO' | 'IN_PROGRESS' | 'IN_REVIEW' | 'DONE';

export type MediaOsStage =
  | 'DISCOVERY'
  | 'BRAND_INTELLIGENCE'
  | 'CREATIVE_PREPROD'
  | 'PRODUCTION'
  | 'QA_STAGE_GATES'
  | 'SLA_DELIVERY'
  | 'PUBLISHING_ANALYTICS'
  | 'KNOWLEDGE_CAPTURE';

export const MEDIA_OS_STAGES: MediaOsStage[] = [
  'DISCOVERY',
  'BRAND_INTELLIGENCE',
  'CREATIVE_PREPROD',
  'PRODUCTION',
  'QA_STAGE_GATES',
  'SLA_DELIVERY',
  'PUBLISHING_ANALYTICS',
  'KNOWLEDGE_CAPTURE',
];

export const MEDIA_OS_STAGE_LABELS: Record<MediaOsStage, { en: string; fa: string; number: number; icon: string }> = {
  DISCOVERY: { en: 'Lead Intake & Discovery', fa: 'پذیرش سرنخ و بریف', number: 1, icon: 'Search' },
  BRAND_INTELLIGENCE: { en: 'Brand Intelligence & Strategy', fa: 'هوش برند و استراتژی', number: 2, icon: 'Brain' },
  CREATIVE_PREPROD: { en: 'Creative Brief & Storyboard', fa: 'سناریونویسی و پیش‌تولید', number: 3, icon: 'FileText' },
  PRODUCTION: { en: 'AI Production & Post-Render', fa: 'تولید AI و پس‌تولید', number: 4, icon: 'Cpu' },
  QA_STAGE_GATES: { en: '4-Layer QA & Stage Gates', fa: 'QA ۴ لایه و گیت‌ها', number: 5, icon: 'ShieldCheck' },
  SLA_DELIVERY: { en: 'SLA Commitment & Delivery', fa: 'توافق SLA و تحویل', number: 6, icon: 'Truck' },
  PUBLISHING_ANALYTICS: { en: 'Publishing & KPI Analytics', fa: 'انتشار و آنالیتیکس', number: 7, icon: 'BarChart' },
  KNOWLEDGE_CAPTURE: { en: 'Knowledge Capture & IP Output', fa: 'ثبت دانش و خروجی IP', number: 8, icon: 'BookOpen' },
};

export type QaLayer = 'TECHNICAL' | 'CREATIVE' | 'BRAND' | 'BUSINESS';

export type StageGateStatus = 'APPROVED' | 'PENDING' | 'REVISION_REQUIRED';

export type SlaTier = 'ESSENTIAL' | 'PROFESSIONAL' | 'RETAINER' | 'ENTERPRISE';

export type AccessRole = 'OWNER' | 'ADMIN' | 'WRITE' | 'READ';

export interface UserProfile {
  uid: string;
  email: string;
  displayName: string;
  photoURL: string;
  hubRole: string;
  roles: ('admin' | 'cms_admin' | 'editor' | 'client')[];
  twoFactorEnabled: boolean;
  twoFactorMethod?: 'totp' | 'sms';
  createdAt: Date;
}

export interface CreativeProject {
  id: string;
  userId: string;
  title: string;
  description: string;
  hub: StudioHub;
  category: string;
  status: ProjectStatus;
  tags: string[];
  content: string;
  aiPromptUsed: string;
  completionProgress: number;
  healthScore: number;
  deadline: string;
  isStarred: boolean;
  createdAt: Date;
  updatedAt: Date;
  currentPhaseNumber: number;
  activeMediaOsStage: MediaOsStage;
  discoveryBrief: DiscoveryBriefData;
  brandStrategy: BrandStrategyData;
  stageGates: MediaOsStageGate[];
  slaCommitment: SlaCommitmentData;
  knowledgeCapture: KnowledgeCaptureData;
  strategyCheckitems: StrategyCheckitem[];
  accessControlList: ProjectMemberAccess[];
  erpFinancials: ErpFinancials;
  tasks: ProjectTask[];
  milestones: ProjectMilestone[];
  versions: ProjectVersion[];
}

export interface DiscoveryBriefData {
  clientName: string;
  brandIndustry: string;
  coreBusinessProblem: string;
  targetAudiencePersona: string;
  primaryKpi: string;
  budgetTier: string;
  deadlineDate: string;
}

export interface BrandStrategyData {
  brandPositioning: string;
  toneOfVoice: string;
  contentPillars: string[];
  funnelStageFocus: string;
  mediaBlueprintArchitecture: string;
}

export interface MediaOsStageGate {
  gateNumber: number;
  titleEn: string;
  titleFa: string;
  requiredOutputEn: string;
  requiredOutputFa: string;
  status: StageGateStatus;
  approverRole: string;
}

export interface SlaCommitmentData {
  tier: SlaTier;
  responseTimeHours: number;
  resolutionTimeDays: number;
  clientCsatScore: number;
  changeRequestsCount: number;
  onTimeDeliveryRate: number;
}

export interface KnowledgeCaptureData {
  lessonsLearnedEn: string;
  lessonsLearnedFa: string;
  generatedSopTitle: string;
  generatedSopContent: string;
  registeredPrompt: string;
  caseStudySummary: string;
  reusabilityScore: number;
}

export interface StrategyCheckitem {
  id: string;
  phase: 'DISCOVERY' | 'RESEARCH' | 'IDEATION' | 'EXECUTION';
  titleEn: string;
  titleFa: string;
  isCompleted: boolean;
  linkedTaskId: string;
  comments: ProjectComment[];
  timeSpentSeconds: number;
  isTimerRunning: boolean;
  timerStartTimeMillis: number;
}

export interface ProjectTask {
  id: string;
  title: string;
  description: string;
  assigneeName: string;
  assigneeRole: string;
  priority: TaskPriority;
  status: TaskStatus;
  dueDate: string;
  estimatedHours: number;
  loggedHours: number;
}

export interface ProjectMilestone {
  id: string;
  titleEn: string;
  titleFa: string;
  isCompleted: boolean;
  orderIndex: number;
  comments: ProjectComment[];
  timeSpentSeconds: number;
  isTimerRunning: boolean;
  timerStartTimeMillis: number;
  dueDateString: string;
}

export interface ProjectVersion {
  versionId: string;
  title: string;
  content: string;
  description: string;
  authorName: string;
  timestamp: number;
}

export interface ProjectComment {
  id: string;
  authorName: string;
  authorRole: string;
  milestoneTag: string;
  text: string;
  timestamp: number;
}

export interface ProjectMemberAccess {
  userId: string;
  userEmail: string;
  displayName: string;
  role: AccessRole;
  assignedAt: number;
}

export interface ErpFinancials {
  estimatedBudgetUsd: number;
  actualSpentUsd: number;
  allocatedHours: number;
  loggedHours: number;
  hourlyRateUsd: number;
  currencySymbol: string;
}

export interface ErpResourceAllocation {
  memberName: string;
  roleTitle: string;
  assignedTasksCount: number;
  workloadPercentage: number;
  avatarColorHex: number;
}

export interface Lead {
  id: string;
  source: LeadSource;
  contactName: string;
  contactEmail: string;
  contactPhone: string;
  companyName: string;
  serviceType: string;
  status: LeadStatus;
  budgetEstimateUsd: number;
  notes: string;
  createdAt: Date;
}

export interface CmsDataModelSchema {
  id: string;
  collectionSlug: string;
  nameEn: string;
  nameFa: string;
  descriptionEn: string;
  descriptionFa: string;
  hubCategory: string;
  fields: CmsFieldDefinition[];
  isSystemCore: boolean;
  createdAt: Date;
  itemCount: number;
}

export interface CmsFieldDefinition {
  fieldKey: string;
  labelEn: string;
  labelFa: string;
  type: 'STRING' | 'MARKDOWN' | 'NUMBER' | 'BOOLEAN' | 'IMAGE_URL' | 'DATE' | 'SELECT' | 'JSON';
  isRequired: boolean;
  defaultValue: string;
  optionsList: string[];
}

export interface CmsContentItem {
  id: string;
  schemaId: string;
  collectionSlug: string;
  titleEn: string;
  titleFa: string;
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';
  fieldData: Record<string, string>;
  author: string;
  createdAt: Date;
  updatedAt: Date;
}

export interface CmsAutomationTask {
  id: string;
  taskNameEn: string;
  taskNameFa: string;
  triggerType: 'ON_CONTENT_CREATE' | 'ON_CONTENT_PUBLISH' | 'SCHEDULED_CRON' | 'ON_KPI_THRESHOLD' | 'ON_LEAD_INTAKE';
  actionType: 'AUTO_SEO_GENERATE' | 'AI_PERSIAN_TRANSLATION' | 'NOTIFY_ADMIN_FCM' | 'AUTO_EXPIRE_SCHEDULED' | 'DATABASE_BACKUP_EXPORT' | 'WEBHOOK_DISPATCH';
  targetCollectionSlug: string;
  status: 'ACTIVE' | 'PAUSED' | 'FAILED' | 'COMPLETED';
  scheduleIntervalMinutes: number;
  lastExecutedTime: string;
  executionCount: number;
  parameters: Record<string, string>;
  isAutoRetryEnabled: boolean;
}

export interface WebsiteSection {
  id: string;
  labelEn: string;
  labelFa: string;
  icon: string;
  route: string;
}

export const WEBSITE_SECTIONS: WebsiteSection[] = [
  { id: 'OVERVIEW', labelEn: 'Overview', labelFa: 'صفحه نخست', icon: 'Home', route: '/' },
  { id: 'HUBS', labelEn: 'X Hubs', labelFa: 'ایکس هاب‌ها', icon: 'Layout', route: '/hubs' },
  { id: 'PORTFOLIO', labelEn: 'Portfolio', labelFa: 'نمونه کارها', icon: 'FolderOpen', route: '/portfolio' },
  { id: 'CLIENTS', labelEn: 'Clients', labelFa: 'مشتریان', icon: 'Users', route: '/clients' },
  { id: 'NETWORK', labelEn: 'X Network', labelFa: 'ایکس نتورک', icon: 'Network', route: '/network' },
  { id: 'KNOWLEDGE', labelEn: 'Knowledge', labelFa: 'دانش‌نامه', icon: 'Search', route: '/knowledge' },
  { id: 'NEXUS', labelEn: 'X Nexus', labelFa: 'ایکس نکسیوس', icon: 'Zap', route: '/nexus' },
  { id: 'ACADEMY', labelEn: 'X Academy', labelFa: 'ایکس آکادمی', icon: 'GraduationCap', route: '/academy' },
  { id: 'BLOG', labelEn: 'X Blog', labelFa: 'ایکس بلاگ', icon: 'FileText', route: '/blog' },
  { id: 'STORE', labelEn: 'X Store', labelFa: 'ایکس استور', icon: 'ShoppingBag', route: '/store' },
  { id: 'VENTURE', labelEn: 'X Venture', labelFa: 'ایکس ونچر', icon: 'TrendingUp', route: '/venture' },
  { id: 'CONTACT', labelEn: 'Contact', labelFa: 'ارتباط با ما', icon: 'Mail', route: '/contact' },
];

export type ThemeMode = 'DARK' | 'LIGHT';

export type Screen =
  | 'AUTH'
  | 'WELCOME'
  | 'HOME'
  | 'PROJECT_EDITOR'
  | 'MAIN_WEBSITE'
  | 'AI_REMIXER'
  | 'PROFILE'
  | 'ERROR_TESTER'
  | 'CMS_PORTAL'
  | 'ROOM_PROJECTS'
  | 'CHAT'
  | 'PROJECTS'
  | 'PROJECT_STATS'
  | 'PHASE0'
  | 'ERP'
  | 'CRM';

export const SCREEN_LABELS: Record<Screen, { en: string; fa: string }> = {
  AUTH: { en: 'Authentication', fa: 'احراز هویت' },
  WELCOME: { en: 'Welcome', fa: 'خوش آمدید' },
  HOME: { en: 'Dashboard', fa: 'داشبورد' },
  PROJECT_EDITOR: { en: 'Project Editor', fa: 'ویرایش پروژه' },
  MAIN_WEBSITE: { en: 'Website', fa: 'وب‌سایت' },
  AI_REMIXER: { en: 'AI Remixer', fa: 'ریمیکسر AI' },
  PROFILE: { en: 'Profile', fa: 'پروفایل' },
  ERROR_TESTER: { en: 'Error Tester', fa: 'تست خطا' },
  CMS_PORTAL: { en: 'CMS Portal', fa: 'پورتال CMS' },
  ROOM_PROJECTS: { en: 'Room Projects', fa: 'پروژه‌های اتاق' },
  CHAT: { en: 'Chat', fa: 'چت' },
  PROJECTS: { en: 'Projects', fa: 'پروژه‌ها' },
  PROJECT_STATS: { en: 'Project Stats', fa: 'آمار پروژه' },
  PHASE0: { en: 'Phase 0 Lead', fa: 'فاز ۰ لید' },
  ERP: { en: 'ERP Center', fa: 'مرکز ERP' },
  CRM: { en: 'CRM Pipeline', fa: 'CRM مشتریان' },
};