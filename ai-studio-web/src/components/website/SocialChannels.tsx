'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { clsx } from 'clsx';
import {
  AtSign,
  Camera,
  GitBranch,
  Share2,
  Send,
  Video,
  Globe,
  Mail,
} from 'lucide-react';

const channels = [
  { name: 'Website', label: 'وب‌سایت رسمی', icon: Globe, url: 'https://xstudio.xs', color: '#00E5FF', primary: true },
  { name: 'Telegram', label: 'کانال تلگرام', icon: Send, url: 'https://t.me/xstudio_official', color: '#0088CC', primary: true },
  { name: 'Twitter', label: 'توییتر (X)', icon: AtSign, url: 'https://twitter.com/xstudio_ir', color: '#1DA1F2' },
  { name: 'LinkedIn', label: 'لینکدین', icon: Share2, url: 'https://linkedin.com/company/xstudio', color: '#0A66C2' },
  { name: 'Instagram', label: 'اینستاگرام', icon: Camera, url: 'https://instagram.com/xstudio.ir', color: '#E4405F' },
  { name: 'YouTube', label: 'یوتیوب', icon: Video, url: 'https://youtube.com/@xstudio', color: '#FF0000' },
  { name: 'GitHub', label: 'گیت‌هاب', icon: GitBranch, url: 'https://github.com/xstudio', color: '#333333' },
  { name: 'Email', label: 'ایمیل پشتیبانی', icon: Mail, url: 'mailto:support@xstudio.xs', color: '#FF6B00' },
];

export function SocialChannels() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  return (
    <section id="social" aria-labelledby="social-title" className="relative">
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <div className="absolute inset-0 bg-gradient-to-b from-transparent via-turquoise/5 to-transparent" />
      </div>

      <div className="relative container-main">
        <header className="text-center max-w-3xl mx-auto mb-10">
          <h2 id="social-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            کانال‌های <span className="gradient-text">{tr('رسمی ارتباطی')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            در همه پلتفرم‌ها با ما در ارتباط باشید
          </p>
        </header>

        <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-4 max-w-4xl mx-auto">
          {channels.map((channel) => (
            <a
              key={channel.name}
              href={channel.url}
              target={channel.url.startsWith('http') ? '_blank' : undefined}
              rel={channel.url.startsWith('http') ? 'noopener noreferrer' : undefined}
              className={clsx(
                'flex flex-col items-center gap-3 p-6 rounded-[var(--radius-xl)] transition-all duration-300',
                'group',
                channel.primary
                  ? 'glass-strong border-2 border-turquoise/30 bg-turquoise/5'
                  : 'glass-card border border-border hover:border-turquoise/30 hover:shadow-[var(--shadow-glow-turquoise)]'
              )}
            >
              <div
                className={clsx(
                  'w-14 h-14 rounded-[var(--radius-lg)] flex items-center justify-center transition-all duration-300',
                  channel.primary
                    ? 'bg-turquoise/15 group-hover:bg-turquoise/25'
                    : 'bg-surface group-hover:bg-surface-hover'
                )}
              >
                <channel.icon className="w-7 h-7" style={{ color: channel.color }} />
              </div>
              <span className="font-semibold text-text-primary text-sm">{channel.label}</span>
            </a>
          ))}
        </div>

        {/* Newsletter Signup */}
        <div className="max-w-xl mx-auto mt-12 glass-strong p-8 rounded-[var(--radius-xl)] border border-turquoise/30">
          <div className="text-center mb-6">
            <div className="w-16 h-16 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center mx-auto mb-4">
              <Mail className="w-8 h-8 text-turquoise" />
            </div>
            <h3 className="text-xl font-bold text-text-primary mb-2">{tr('عضویت در خبرنامه')}</h3>
            <p className="text-text-secondary">{tr('جدیدترین اخبار، قالب‌ها و آموزش‌های AI را در ایمیل خود دریافت کنید')}</p>
          </div>
          <form className="flex flex-col sm:flex-row gap-3 max-w-md mx-auto" onSubmit={(e) => { e.preventDefault(); alert('عضویت شما ثبت شد!'); }}>
            <input
              type="email"
              placeholder={tr('ایمیل خود را وارد کنید')}
              className="flex-1 px-4 py-3 rounded-[var(--radius-md)] bg-surface border border-border text-text-primary placeholder-text-muted focus:border-turquoise focus:ring-2 focus:ring-turquoise/20"
              required
            />
            <button type="submit" className="btn-primary px-6 py-3 whitespace-nowrap">
              اشتراک
            </button>
          </form>
          <p className="text-center text-xs text-text-muted mt-4">{tr('هر هفته یک ایمیل، بدون اسپم، لغو اشتراک در هر لحظه')}</p>
        </div>
      </div>
    </section>
  );
}