'use client';

import { useState } from 'react';
import { Play, Maximize2, Video, Clock, AlertTriangle, CheckCircle } from 'lucide-react';
import { Button } from '@/components/ui/Button';
import { useLang } from '@/lib/i18n';
import { FA_EN } from '@/lib/faEn';

export function HyperframesSection() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) =>
    o?.[lang] ?? o?.fa ?? o?.en ?? '';

  const [isGenerating, setIsGenerating] = useState(false);
  const [hasFrame, setHasFrame] = useState(false);
  const [frameUrl, setFrameUrl] = useState<string>('');
  const [error, setError] = useState<string>('');

  const handleGenerate = async () => {
    setError('');
    setIsGenerating(true);

    try {
      const apiBase = import.meta.env.VITE_API_BASE ?? 'http://localhost:8000';
      const res = await fetch(`${apiBase}/api/heygen/hyperframe`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          Authorization: `Bearer ${import.meta.env.VITE_HEYGEN_API_KEY ?? ''}`,
        },
        body: JSON.stringify({
          aspect_ratio: '16:9',
          duration: 5,
          locale: lang === 'fa' ? 'fa-IR' : 'en-US',
        }),
      });

      if (!res.ok) throw new Error('HeyGen API response not ok');
      const data = await res.json();
      setFrameUrl(data.url ?? '');
      setHasFrame(!!data.url);
    } catch (e) {
      setError(
        e instanceof Error ? e.message : tr('خطا در تماس با سرویس HeyGen')
      );
    } finally {
      setIsGenerating(false);
    }
  };

  return (
    <section className="container-main mt-16 mb-20 relative overflow-hidden">
      <div className="absolute -inset-1 bg-gradient-to-r from-turquoise/10 to-copper/10 rounded-[var(--radius-xl)] blur-[20px] pointer-events-none" />
      <div className="relative z-10 max-w-5xl mx-auto px-6">
        <header className="text-center mb-10">
          <div className="flex items-center justify-center gap-2 mb-3">
            <Video className="w-6 h-6 text-turquoise" />
            <span className="text-xs font-semibold tracking-wider uppercase text-turquoise">
              {tr('قدرت HeyGen Hyperframes')}
            </span>
          </div>
          <h2 className="text-3xl sm:text-5xl font-black text-text-primary mb-4">
            {L({ fa: 'فریم ویدیویی AI — تولید لحظه‌ای', en: 'AI Video Frames — Instant Render' })}
          </h2>
          <p className="text-text-secondary text-lg max-w-2xl mx-auto leading-relaxed">
            {L({
              fa: 'ایجاد فریم‌های سینمایی با هوش مصنوعی HeyGen برای کلنپ‌های تبلیغاتی، رییلز و محتوای برند.',
              en: 'Generate cinematic AI video frames with HeyGen for ads, reels, and brand content.',
            })}
          </p>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-10">
          <div className="bg-surface-card p-6 rounded-[var(--radius-lg)] border border-border-default">
            <div className="flex items-center gap-3 mb-4">
              <Play className="w-5 h-5 text-turquoise" />
              <h3 className="font-bold text-text-primary">{L({ fa: 'تولید فریم', en: 'Generate Frame' })}</h3>
            </div>
            <Button
              onClick={handleGenerate}
              disabled={isGenerating}
              className="w-full py-4"
              variant={isGenerating ? 'default' : 'primary'}
            >
              {isGenerating
                ? L({ fa: 'در حال تولید...', en: 'Generating…' })
                : L({ fa: 'ایجاد فریم ویدیویی', en: 'Generate Video Frame' })}
            </Button>
          </div>

          <div className="bg-surface-card p-6 rounded-[var(--radius-lg)] border border-border-default">
            <div className="flex items-center gap-3 mb-4">
              <Clock className="w-5 h-5 text-copper" />
              <h3 className="font-bold text-text-primary">{L({ fa: 'زمان infer', en: 'Inference Time' })}</h3>
            </div>
            <p className="text-text-primary font-mono text-sm">{L({ fa: '۴-۸ ثانیه', en: '4–8 sec' })}</p>
          </div>

          <div className="bg-surface-card p-6 rounded-[var(--radius-lg)] border border-border-default">
            <div className="flex items-center gap-3 mb-4">
              <CheckCircle className="w-5 h-5 text-success" />
              <h3 className="font-bold text-text-primary">{L({ fa: 'خروجی آماده', en: 'Output Ready' })}</h3>
            </div>
            <Button
              onClick={() => {
                if (frameUrl) window.open(frameUrl, '_blank');
              }}
              disabled={!hasFrame}
              className="w-full py-4 outline"
            >
              {L({ fa: 'مشاهده فریم', en: 'View Frame' })}
            </Button>
          </div>
        </div>
        {/* Preview area */}
        <div className="bg-surface p-8 rounded-[var(--radius-xl)] border border-border-default shadow-lg">
          <div className="flex flex-col md:flex-row items-center gap-8">
            <div className="w-full md:w-1/2 aspect-video bg-[#0A0D14] rounded-[var(--radius-lg)] relative overflow-hidden flex items-center justify-center group">
              {!hasFrame ? (
                <div className="text-center">
                  <div className="w-20 h-20 rounded-full bg-surface-card border border-border-default flex items-center justify-center mx-auto mb-4">
                    <Maximize2 className="w-10 h-10 text-text-tertiary" />
                  </div>
                  <p className="text-text-secondary">
                    {L({ fa: 'فریم تولید‌شده اینجا نمایش داده می‌شود', en: 'Generated frame appears here' })}
                  </p>
                </div>
              ) : (
                <>
                  <img src={frameUrl} alt="HeyGen frame" className="w-full h-full object-cover" />
                  <button
                    onClick={() => window.open(frameUrl, '_blank')}
                    className="absolute bottom-4 right-4 bg-black/60 px-4 py-2 rounded-full text-xs font-medium hover:bg-black/80 transition"
                  >
                    باز کردن در سرگ�äd
                  </button>
                </>
              )}
            </div>
            <div className="w-full md:w-1/2 space-y-6">
              {error && (
                <div className="bg-error/10 border border-error/20 text-error p-4 rounded-[var(--radius-lg)] flex items-start gap-3">
                  <AlertTriangle className="w-5 h-5 flex-shrink-0 mt-0.5" />
                  <p className="text-sm">{error}</p>
                </div>
              )}
              <div className="space-y-3">
                <div className="flex items-start gap-3">
                  <div className="w-8 h-8 rounded-full bg-turquoise/10 flex items-center justify-center text-turquoise flex-shrink-0">
                    <CheckCircle className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="font-bold text-text-primary">{L({ fa: 'بدون کدنویسی', en: 'No Code' })}</h4>
                    <p className="text-text-secondary text-sm">
                      {L({ fa: 'فریم‌ها بدون نوشتن کد تولید می‌شوند.', en: 'Frames generated without writing code.' })}
                    </p>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <div className="w-8 h-8 rounded-full bg-copper/10 flex items-center justify-center text-copper flex-shrink-0">
                    <Video className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="font-bold text-text-primary">{L({ fa: 'کالينت سینمایی', en: 'Cinematic Quality' })}</h4>
                    <p className="text-text-secondary text-sm">
                      {L({ fa: 'صنعت ویدیویی حرفه‌ای برای برند شما.', en: 'Professional video industry for your brand.' })}
                    </p>
                  </div>
                </div>
                <div className="flex items-start gap-3">
                  <div className="w-8 h-8 rounded-full bg-info/10 flex items-center justify-center text-info flex-shrink-0">
                    <Play className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="font-bold text-text-primary">{L({ fa: 'پیوند به HUB تولید', en: 'Linked to Production HUB' })}</h4>
                    <p className="text-text-secondary text-sm">
                      {L({ fa: 'مستقیماً به بخش تولید ویدیو AI متصل است.', en: 'Directly connected to AI Video Production HUB.' })}
                    </p>
                  </div>
                </div>
              </div>

              <Button
                onClick={() => {
                  (window as any).navigateToProductionHub?.();
                }}
                className="w-full py-4 gradient-text"
              >
                {L({ fa: 'ورود به هاب تولید ویدیو AI', en: 'Enter AI Video Production HUB' })}
                <Maximize2 className="w-4 h-4 ml-2" />
              </Button>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}