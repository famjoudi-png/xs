'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState, useRef, useEffect } from 'react';
import { clsx } from 'clsx';
import { ChevronDown, HelpCircle } from 'lucide-react';

const faqs = [
  {
    q: { fa: 'X Studio دقیقاً چیست و چه خدماتی ارائه می‌دهد؟', en: 'What exactly is X Studio and what services does it offer?' },
    a: { fa: 'X Studio یک سیستم عامل محتوای جامع (Universal Content OS) است که ۸ هاب تخصصی (معماری برند، استراتژی خلاق، رسانه، تولید AI، دیجیتال، تجربه، تبلیغات، آزمایشگاه AI) را تحت یک پلتفرم یکپارچه مدیریت می‌کند. خدمات شامل: استراتژی برند، تولید محتوای AI، تولید ویدیو/عکس، طراحی دیجیتال، خرید مدیا، مدیریت رویداد، و آموزش AI.', en: 'X Studio is a Universal Content OS with 8 specialized hubs...' }
  },
  {
    q: { fa: 'چگونه می‌توانم یک پروژه جدید در X Studio آغاز کنم؟', en: 'How can I start a new project in X Studio?' },
    a: { fa: 'از طریق سامانه X Nexus می‌توانید بریف پروژه خود را ثبت کنید. هوش مصنوعی ما هزینه، زمان و منابع را محاسبه می‌کند و بهترین تیم را به پروژه شما اختصاص می‌دهد. همچنین می‌توانید مستقیماً از داشبورد «پروژه جدید» ایجاد کنید.', en: 'Through X Nexus intake system...' }
  },
  {
    q: { fa: 'هزینه پروژه‌ها چگونه محاسبه می‌شود؟', en: 'How are project costs calculated?' },
    a: { fa: 'محاسبه بر اساس: ۱) هاب تخصصی ۲) مقیاس پروژه (استارتاپ/سازمانی/سینمایی) ۳) کیفیت خروجی (1080p/4K/8K) ۴) زمان‌بندی. فرمول: هزینه پایه × ضریب کیفیت. تفکیک: ۲۰٪ استراتژی، ۵۰٪ تولید AI، ۱۵٪ QA، ۱۵٪ تحویل.', en: 'Cost calculation based on hub, scale, quality...' }
  },
  {
    q: { fa: 'Media OS چیست و چه مراحلی دارد؟', en: 'What is Media OS and what are its stages?' },
    a: { fa: 'Media OS یک خط لوله ۸ مرحله‌ای استاندارد برای مدیریت پروژه‌های رسانه است: ۱) پذیرش و کشف ۲) هوش برند و استراتژی ۳) پیش‌تولید و سناریو ۴) تولید AI ۵) QA ۴ لایه‌ای و گیت‌ها ۶) SLA و تحویل ۷) انتشار و آنالیتیکس ۸) ثبت دانش و IP.', en: 'Media OS is an 8-stage pipeline...' }
  },
  {
    q: { fa: 'آیا X Studio برای کاربران ایرانی بهینه است؟', en: 'Is X Studio optimized for Iranian users?' },
    a: { fa: 'بله، X Studio از نظر RTL، فونت وزیرمتن/IRANYekanX، تقویم جلالی، درگاه‌های پرداخت ایرانی، و هاستینگ در دیتاسنترهای ایران (پارس‌پک) بهینه‌سازی شده. همچنین Gemini API از طریق Firebase Functions پروکسی شده تا بدون نیاز به VPN کار کند.', en: 'Yes, X Studio is fully RTL optimized...' }
  },
  {
    q: { fa: 'چگونه می‌توانم در X Network به عنوان متخصص عضویت بگیرم؟', en: 'How can I join X Network as a specialist?' },
    a: { fa: 'از بخش X Network در وب‌سایت، پروفایل خود را ثبت کنید. تیم ما مهارت‌ها، پورتفولیو و تجربه شما را بررسی می‌کند. پس از تایید، به عنوان متخصص مدرک‌دار X Studio در شبکه قرار می‌گیرید و به پروژه‌های مرتبط دعوت می‌شوید.', en: 'Register your profile on X Network...' }
  },
  {
    q: { fa: 'پشتیبانی و آموزش چگونه در دسترس است؟', en: 'How are support and training available?' },
    a: { fa: 'از طریق: ۱) X Academy با مسترکلاس‌های ثبت‌شده ۲) کتابخانه SOP و پرامپت ۳) چت زنده با تیم پشتیبانی ۴) انجمن X Network ۵) مستندات فنی کامل.Enterprise customers دریافت مدیر حساب اختصاصی می‌کنند.', en: 'Through X Academy, SOP library, live chat...' }
  },
];

export function FAQSection() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [openIndex, setOpenIndex] = useState<number | null>(null);
  const contentRefs = useRef<(HTMLDivElement | null)[]>([]);
  const [contentHeights, setContentHeights] = useState<number[]>([]);

  useEffect(() => {
    const heights = contentRefs.current.map((ref) => ref?.scrollHeight || 0);
    setContentHeights(heights);
  }, []);

  const toggleFaq = (index: number) => {
    setOpenIndex((prev) => (prev === index ? null : index));
  };

  return (
    <section id="faq" aria-labelledby="faq-title" className="relative">
      <div className="absolute inset-0 opacity-5" aria-hidden="true">
        <div className="absolute inset-0 bg-gradient-to-b from-transparent via-turquoise/5 to-transparent" />
      </div>

      <div className="relative container-main">
        <header className="text-center max-w-3xl mx-auto mb-12">
          <div className="inline-flex items-center gap-2 px-4 py-2 rounded-full bg-info/10 border border-info/30 text-info text-sm font-medium mb-4">
            <HelpCircle className="w-4 h-4" />
            پرسش‌های متداول
          </div>
          <h2 id="faq-title" className="text-3xl sm:text-4xl font-black text-text-primary mb-4">
            پاسخ‌های <span className="gradient-text">{tr('سریع')}</span>
          </h2>
          <p className="text-lg text-text-secondary">
            پاسخ‌های رایج به سوالات مشتریان و کاربران
          </p>
        </header>

        <div className="max-w-3xl mx-auto space-y-3">
          {faqs.map((faq, index) => {
            const isOpen = openIndex === index;
            const contentHeight = contentHeights[index] || 0;

            return (
              <div
                key={index}
                className={clsx(
                  'glass-card overflow-hidden transition-all duration-300',
                  isOpen && 'border-turquoise/30 shadow-[var(--shadow-glow-turquoise)]'
                )}
              >
                <button
                  className={clsx(
                    'w-full flex items-center justify-between p-6 cursor-pointer list-none text-right',
                    'focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-turquoise focus-visible:ring-offset-2 focus-visible:ring-offset-midnight'
                  )}
                  onClick={() => toggleFaq(index)}
                  aria-expanded={isOpen}
                  aria-controls={`faq-content-${index}`}
                >
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full bg-turquoise/15 flex items-center justify-center flex-shrink-0">
                      <HelpCircle className="w-5 h-5 text-turquoise" />
                    </div>
                    <span className="font-semibold text-text-primary pr-8">{L(faq.q)}</span>
                  </div>
                  <ChevronDown
                    className={clsx(
                      'w-5 h-5 text-text-muted transition-transform duration-300 flex-shrink-0',
                      isOpen && 'rotate-180'
                    )}
                  />
                </button>
                <div
                  ref={(el) => { contentRefs.current[index] = el; }}
                  id={`faq-content-${index}`}
                  className="overflow-hidden transition-all duration-300 ease-out"
                  style={{
                    maxHeight: isOpen ? `${contentHeight}px` : '0',
                    opacity: isOpen ? 1 : 0,
                    paddingTop: isOpen ? '0' : '0',
                    paddingBottom: isOpen ? '1.5rem' : '0',
                  }}
                  aria-hidden={!isOpen}
                >
                  <div className="px-6 border-t border-border animate-slide-down">
                    <p className="text-text-secondary leading-relaxed">{L(faq.a)}</p>
                  </div>
                </div>
              </div>
            );
          })}
        </div>

        <div className="text-center mt-10 glass-card p-6">
          <p className="text-text-secondary mb-4">{tr('سوال دیگری دارید؟')}</p>
          <div className="flex flex-col sm:flex-row items-center justify-center gap-3">
            <a href="mailto:support@xstudio.xs" className="btn-primary">
              ایمیل پشتیبانی
            </a>
            <a href="https://t.me/xstudio_support" target="_blank" rel="noopener noreferrer" className="btn-outline">
              تلگرام
            </a>
            <a href="https://wa.me/989123456789" target="_blank" rel="noopener noreferrer" className="btn-success">
              واتساپ
            </a>
          </div>
        </div>
      </div>
    </section>
  );
}