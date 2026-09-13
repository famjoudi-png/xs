'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { Layers, School, TrendingUp, ShoppingBag, Network, Users, ArrowRight } from 'lucide-react';
import { useNavigationStore } from '@/stores/navigationStore';
import { clsx } from 'clsx';

const layers = [
  { id: 'NEXUS', icon: Layers, label: { fa: 'X Nexus', en: 'X Nexus' }, desc: { fa: 'درگاه سفارش، بریف‌گیری و پیگیری زنده', en: 'Intake, briefs & tracking engine' }, color: '#FF6B00', route: '/nexus' },
  { id: 'ACADEMY', icon: School, label: { fa: 'X Academy', en: 'X Academy' }, desc: { fa: 'مسترکلاس‌های AI و صدور مدرک', en: 'AI courses & certified tracks' }, color: '#8B5CF6', route: '/academy' },
  { id: 'VENTURE', icon: TrendingUp, label: { fa: 'X Venture', en: 'X Venture' }, desc: { fa: 'شتاب‌دهی استارتاپ‌ها و سرمایه‌گذاری', en: 'Growth, venture & acceleration' }, color: '#10B981', route: '/venture' },
  { id: 'STORE', icon: ShoppingBag, label: { fa: 'X Store', en: 'X Store' }, desc: { fa: 'فروشگاه دارایی‌های دیجیتال و کتابچه‌ها', en: 'Digital assets, prompts & books' }, color: '#EC4899', route: '/store' },
  { id: 'NETWORK', icon: Network, label: { fa: 'X Network', en: 'X Network' }, desc: { fa: 'شبکه بین‌المللی متخصصان', en: 'Global specialists network' }, color: '#00C8FF', route: '/network' },
  { id: 'CLIENTS', icon: Users, label: { fa: 'X Clients', en: 'X Clients' }, desc: { fa: 'مشتریان، برندها و نقد و بررسی‌ها', en: 'Clients, brand wall & proof' }, color: '#6366F1', route: '/clients' },
];

export function EcosystemLayers() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="ecosystem" aria-labelledby="ecosystem-title">
      <div className="container-main">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <h2 id="ecosystem-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            لایه‌های موازی <span className="gradient-text">{tr('اکوسیستم X Studio')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            پلتفرم‌های تخصصی که در کنار هاب‌ها کار می‌کنند
          </p>
        </header>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
          {layers.map((layer, index) => {
            const Icon = layer.icon;
            return (
              <article
                key={layer.id}
                className={clsx(
                  'glass-card p-6 group cursor-pointer',
                  'hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)] transition-all duration-300',
                  'hover:scale-[1.01]'
                )}
                style={{ animationDelay: `${index * 100}ms` }}
                onClick={() => navigateToWebsiteSection(layer.id as any)}
              >
                <div className="flex items-start gap-4">
                  <div
                    className="w-12 h-12 rounded-[var(--radius-lg)] flex items-center justify-center flex-shrink-0 group-hover:scale-110 transition-transform"
                    style={{ backgroundColor: `${layer.color}15` }}
                  >
                    <Icon className="w-6 h-6" style={{ color: layer.color }} />
                  </div>
                  <div className="flex-1 min-w-0">
                    <h3 className="font-semibold text-text-primary mb-1">{L(layer.label)}</h3>
                    <p className="text-sm text-text-secondary">{L(layer.desc)}</p>
                  </div>
                </div>
                <div className="mt-4 pt-4 border-t border-border flex items-center justify-between">
                  <span className="text-sm font-medium text-turquoise flex items-center gap-1 group-hover:gap-2 transition-all">
                    ورود به {L(layer.label)}
                    <ArrowRight className="w-4 h-4" />
                  </span>
                </div>
              </article>
            );
          })}
        </div>
      </div>
    </section>
  );
}