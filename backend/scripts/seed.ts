/**
 * Seed Script: Initial seed data for XStudio
 * Run with: npm run db:seed
 */

import { initFirebaseAdmin, getAdminDb } from '../src/config/firebase.js';
import { logger } from '../src/config/logger.js';
import { Collections } from '../src/utils/constants.js';

async function seed() {
  logger.info('🌱 Starting XStudio Database Seeding...');

  initFirebaseAdmin();
  const db = getAdminDb();

  // 1. Hubs
  const hubs = [
    {
      id: 'hub-arch',
      code: 'HUB-ARCH',
      nameFa: 'ایکس آرکیتکچری',
      nameEn: 'X Architectury',
      domain: 'معماری، فضا، واقعیت ترکیبی و سه بعدی',
      description: 'طراحی تجارب فضایی نوین، معماری پارامتریک و متاورس',
      services: ['Spatial Design', 'Parametric Architecture', 'XR Virtual Worlds'],
      leadAgent: 'Agent Archi-Prime',
      color: '#3B82F6',
      activeProjects: 3,
    },
    {
      id: 'hub-creative',
      code: 'HUB-CRTV',
      nameFa: 'ایکس کریتیو',
      nameEn: 'X Creative',
      domain: 'هویت بصری، برندسازی، محتوای تعاملی و داستان‌پردازی',
      description: 'خلق هویت پایدار برای برندها با رویکرد AI-First',
      services: ['Brand Identity', 'Interactive Storytelling', 'Visual Systems'],
      leadAgent: 'Agent Muse-Zero',
      color: '#EC4899',
      activeProjects: 5,
    },
    {
      id: 'hub-ailab',
      code: 'HUB-AI',
      nameFa: 'ایکس ای‌آی لب',
      nameEn: 'X AI Lab',
      domain: 'هوش مصنوعی زایا، عامل‌های هوشمند، سیستم‌های خودکار',
      description: 'توسعه و استقرار راهکارهای هوش مصنوعی سفارشی و ایجنت‌های پیشرفته',
      services: ['Custom GenAI Models', 'Autonomous Agents', 'RAG Knowledge Bases'],
      leadAgent: 'Agent Synapse-9',
      color: '#8B5CF6',
      activeProjects: 4,
    },
    {
      id: 'hub-growth',
      code: 'HUB-GRWT',
      nameFa: 'ایکس گروث',
      nameEn: 'X Growth',
      domain: 'رشد تصاعدی، استراتژی بازار و جذب مخاطب هدفمند',
      description: 'کمپین‌های داده‌محور و بهینه‌سازی مداوم مسیر تبدیل مشتری',
      services: ['Data-Driven Growth', 'Omnichannel Campaigns', 'Conversion Mastery'],
      leadAgent: 'Agent Vector-X',
      color: '#10B981',
      activeProjects: 2,
    },
  ];

  logger.info('Creating Hubs...');
  for (const hub of hubs) {
    await db.collection(Collections.HUBS).doc(hub.id).set(hub, { merge: true });
  }

  // 2. CMS Default Schemas
  const blogSchema = {
    id: 'schema-blog',
    name: 'مقالات و اخبار استودیو',
    slug: 'articles',
    description: 'مدیریت مقالات، مطالعات موردی و بینش‌های هوش مصنوعی',
    fields: [
      { name: 'title', type: 'text', required: true },
      { name: 'summary', type: 'text', required: true },
      { name: 'content', type: 'richtext', required: true },
      { name: 'coverImage', type: 'media', required: false },
      { name: 'tags', type: 'multiselect', required: false },
      { name: 'readTimeMinutes', type: 'number', required: false },
    ],
    createdAt: new Date(),
    updatedAt: new Date(),
  };

  logger.info('Creating CMS Schemas...');
  await db.collection(Collections.CMS_SCHEMAS).doc(blogSchema.id).set(blogSchema, { merge: true });

  // 3. Settings Singleton
  logger.info('Creating System Settings...');
  await db.collection(Collections.SETTINGS).doc('general').set({
    platformName: 'Studio X Universal',
    version: '2.0.0',
    defaultLanguage: 'fa',
    persianCalendar: true,
    maintenanceMode: false,
    activeHubsCount: hubs.length,
    updatedAt: new Date(),
  }, { merge: true });

  logger.info('✨ Seeding completed successfully!');
}

seed().catch((err) => {
  logger.error('Seed script error:', err);
  process.exit(1);
});
