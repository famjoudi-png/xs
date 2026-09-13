'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Badge } from '@/components/ui/Badge';
import { clsx } from 'clsx';
import { GraduationCap, BookOpen, Clock, Award, Users, Star, Play, CheckCircle, ArrowRight, Download, Video, FileText, Target, Brain, TrendingUp, Sparkles, Calendar } from 'lucide-react';

const courses = [
  {
    id: 'course-1',
    title: { fa: 'مسترکلاس پرامپت انجینیرینگ پیشرفته', en: 'Advanced Prompt Engineering Masterclass' },
    instructor: 'دکتر علی محمدی',
    role: 'رهبر AI در X Studio',
    duration: '۱۲ ساعت',
    level: 'پیشرفته',
    students: '۱۲۰۰+',
    rating: 4.9,
    price: 299,
    image: '/course-1.jpg',
    tags: ['Prompt Engineering', 'Gemini', 'Vertex AI'],
    modules: ['مبانی پرامپت', 'تکنیک‌های پیشرفته', 'Chain of Thought', 'Function Calling', 'بهینه‌سازی', 'پروژه عملی'],
    outcomes: ['نوشتن پرامپت‌های کارآمد', 'کاهش ۷۰٪ توکن', 'اتوماسیون تسک‌ها'],
  },
  {
    id: 'course-2',
    title: { fa: 'تولید ویدیو با Higgsfield و Veo', en: 'AI Video Production with Higgsfield & Veo' },
    instructor: 'سارا احمدی',
    role: 'تولیدکننده ویدیو AI ارشد',
    duration: '۸ ساعت',
    level: 'متوسط',
    students: '۸۵۰+',
    rating: 4.8,
    price: 199,
    image: '/course-2.jpg',
    tags: ['AI Video', 'Higgsfield', 'Veo', 'Motion'],
    modules: ['مقدمه AI ویدیو', 'Higgsfield Camera', 'Veo Prompting', 'موشن کنترل', 'پست‌پردازش', 'پروژه نهایی'],
    outcomes: ['تولید ویدیو ۴K', 'کنترل دوربین', 'استایل سینمایی'],
  },
  {
    id: 'course-3',
    title: { fa: 'استراتژی برند در عصر هوش مصنوعی', en: 'Brand Strategy in the AI Era' },
    instructor: 'رضا کریمی',
    role: 'معمار برند ارشد',
    duration: '۱۰ ساعت',
    level: 'همه سطح‌ها',
    students: '۶۰۰+',
    rating: 4.7,
    price: 249,
    image: '/course-3.jpg',
    tags: ['Brand Strategy', 'AI', 'Positioning'],
    modules: ['برند در عصر AI', 'بررسی رقبا با AI', 'پرسونا با AI', 'موقعیت‌یابی', 'مسیجینگ', 'کارگاه عملی'],
    outcomes: ['استراتژی برند کامل', 'مسیجینگ ماتریس', 'برندبوک'],
  },
  {
    id: 'course-4',
    title: { fa: 'موشن‌گرافیک و انیمیشن برای برندها', en: 'Motion Graphics for Brands' },
    instructor: 'فاطمه رضایی',
    role: 'موشن دیزاینر ارشد',
    duration: '۱۵ ساعت',
    level: 'متوسط تا پیشرفته',
    students: '۴۰۰+',
    rating: 4.9,
    price: 349,
    image: '/course-4.jpg',
    tags: ['After Effects', 'Motion', 'Brand Animation'],
    modules: ['مبانی موشن', 'انیمیشن لوگو', 'ترنزیشن‌ها', 'تایپوگرافی متحرک', 'صوت‌سازی', 'پروژه برند'],
    outcomes: ['پورتفولیو موشن', 'مهارت After Effects', 'استایل برند'],
  },
];

const certifications = [
  { id: 'cert-1', title: { fa: 'متخصص پرامپت انجینیرینگ معتمد', en: 'Certified Prompt Engineer' }, issuer: 'X Studio Academy', duration: '۴ هفته', level: 'پیشرفته', badge: '🏆' },
  { id: 'cert-2', title: { fa: 'معمار برند معتمد X Studio', en: 'X Studio Certified Brand Architect' }, issuer: 'X Studio Academy', duration: '۶ هفته', level: 'ارشد', badge: '🎓' },
  { id: 'cert-3', title: { fa: 'تولیدکننده محتوای AI معتمد', en: 'Certified AI Content Producer' }, issuer: 'X Studio Academy', duration: '۳ هفته', level: 'متوسط', badge: '🤖' },
];

export function AcademyPage() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const [filter, setFilter] = useState('all');
  const tabs = ['دوره‌ها', 'گواهینامه‌ها', 'مسترکلاس‌ها', 'کتابخانه SOP'];

  return (
    <div className="space-y-20 pb-20">
      {/* Hero */}
      <section className="relative min-h-[50vh] flex items-center">
        <div className="absolute inset-0 opacity-10" aria-hidden="true">
          <div className="absolute inset-0 bg-gradient-to-br from-copper/20 via-transparent to-turquoise/20" />
        </div>
        <div className="relative container-main py-16 text-center">
          <Badge variant="secondary" className="mb-4" dot>{tr('آکادمی و آموزش')}</Badge>
          <h1 className="text-4xl sm:text-5xl font-black text-text-primary mb-4">
            <span className="gradient-text">X Academy</span> و بانک دانش
          </h1>
          <p className="text-xl text-text-secondary max-w-2xl mx-auto">
            مسترکلاس‌های هوش مصنوعی، گواهینامه‌های معتبر، و کتابخانه SOP برای تیم‌های حرفه‌ای
          </p>
        </div>
      </section>

      {/* Tabs */}
      <section className="container-main">
        <div className="flex flex-wrap gap-2 mb-10 justify-center" role="tablist">
          {tabs.map((tab, i) => (
            <button
              key={tab}
              role="tab"
              aria-selected={filter === tab.toLowerCase().replace('‌', '') || (i === 0 && filter === 'all')}
              onClick={() => setFilter(tab)}
              className={clsx(
                'px-6 py-3 rounded-[var(--radius-lg)] font-medium transition-all',
                (filter === tab || (i === 0 && filter === 'all'))
                  ? 'bg-turquoise text-midnight font-semibold shadow-[var(--shadow-glow-turquoise)]'
                  : 'bg-surface border border-border text-text-secondary hover:bg-surface-hover'
              )}
            >
              {tab}
            </button>
          ))}
        </div>

        {/* Courses */}
        {filter === 'دوره‌ها' || filter === 'all' ? (
          <section aria-labelledby="courses-title">
            <header className="flex items-center justify-between mb-8">
              <h2 id="courses-title" className="text-2xl font-bold text-text-primary">{tr('دوره‌های آموزشی')}</h2>
              <Badge variant="primary" dot>{courses.length} دوره فعال</Badge>
            </header>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              {courses.map((course) => (
                <article key={course.id} className="group">
                  <Card className="h-full flex flex-col group-hover:border-turquoise/30 transition-all">
                    <div className="relative aspect-video overflow-hidden">
                      <div className="absolute inset-0 bg-gradient-to-br from-copper/10 to-turquoise/10 flex items-center justify-center">
                        <Video className="w-12 h-12 text-copper opacity-50" />
                      </div>
                      <Badge variant="secondary" className="absolute top-3 right-3">{course.level}</Badge>
                    </div>
                    <div className="p-5 flex-1 flex flex-col">
                      <div className="flex items-center gap-2 mb-3">
                        {course.tags.slice(0, 2).map(tag => (
                          <Badge key={tag} variant="outline" className="text-xs">{tag}</Badge>
                        ))}
                      </div>
                      <h3 className="font-bold text-text-primary mb-2 group-hover:text-turquoise transition-colors">{L(course.title)}</h3>
                      <p className="text-sm text-text-secondary mb-3">{course.instructor} • {course.role}</p>
                      <div className="flex flex-wrap gap-2 mb-4">
                        <Badge variant="neutral"><Clock className="w-3 h-3 mr-1" /> {course.duration}</Badge>
                        <Badge variant="neutral"><Users className="w-3 h-3 mr-1" /> {course.students}</Badge>
                      </div>
                      <div className="flex items-center justify-between pt-4 border-t border-border mt-auto">
                        <div className="flex items-center gap-1 text-warning">
                          <Star className="w-4 h-4 fill-current" />
                          <span className="font-bold">{course.rating}</span>
                        </div>
                        <span className="font-bold gradient-text">${course.price}</span>
                      </div>
                    </div>
                    <div className="px-5 pb-5">
                      <Button variant="outline" fullWidth className="mb-2" onClick={() => alert('صفحه جزئیات دوره')}>
                        مشاهده برنامه
                        <ArrowRight className="w-4 h-4" />
                      </Button>
                      <Button variant="primary" fullWidth>
                        ثبت‌نام
                        <ArrowRight className="w-4 h-4" />
                      </Button>
                    </div>
                  </Card>
                </article>
              ))}
            </div>
          </section>
        ) : null}

        {/* Certifications */}
        {filter === 'گواهینامه‌ها' ? (
          <section aria-labelledby="certs-title">
            <header className="flex items-center justify-between mb-8">
              <h2 id="certs-title" className="text-2xl font-bold text-text-primary">{tr('گواهینامه‌های معتبر')}</h2>
              <Badge variant="secondary" dot>{tr('معتبر در بازار کار')}</Badge>
            </header>
            <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
              {certifications.map((cert) => (
                <article key={cert.id}>
                  <Card className="h-full p-6 text-center glass-card hover:border-turquoise/30 transition-all">
                    <div className="text-4xl mb-4">{cert.badge}</div>
                    <h3 className="text-xl font-bold text-text-primary mb-2">{L(cert.title)}</h3>
                    <p className="text-text-secondary mb-2">{cert.issuer}</p>
                    <div className="flex items-center justify-center gap-4 mb-4 text-sm text-text-muted">
                      <span><Clock className="w-4 h-4 mr-1" /> {cert.duration}</span>
                      <span><Award className="w-4 h-4 mr-1" /> {cert.level}</span>
                    </div>
                    <Button variant="primary" fullWidth>
                      ثبت‌نام
                      <ArrowRight className="w-4 h-4" />
                    </Button>
                  </Card>
                </article>
              ))}
            </div>
          </section>
        ) : null}

        {/* SOP Library */}
        {filter === 'کتابخانه SOP' ? (
          <section aria-labelledby="sop-title">
            <header className="flex items-center justify-between mb-8">
              <h2 id="sop-title" className="text-2xl font-bold text-text-primary">{tr('کتابخانه SOP و دانش')}</h2>
              <Badge variant="primary" dot>{tr('۵۰+ SOP')}</Badge>
            </header>
            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
              {[
                { title: 'SOP تولید ویدیو AI', desc: 'از پرامپت تا رندر نهایی', icon: Video },
                { title: 'SOP استراتژی برند', desc: 'مراحل کاشفی تا برندبوک', icon: Target },
                { title: 'SOP مدیریت پروژه', desc: 'روش X Studio برای PM', icon: FileText },
                { title: 'SOP پرامپت انجینیرینگ', desc: 'الگوها و بهترین شیوه‌ها', icon: Brain },
                { title: 'SOP خرید مدیا', desc: 'برنامه‌ریزی و بهینه‌سازی', icon: TrendingUp },
                { title: 'SOP رویداد و تجربه', desc: 'از ایده تا اجرا', icon: Users },
              ].map((sop, i) => (
                <Card key={i} className="p-6 glass-card hover:border-turquoise/30 transition-all group">
                  <div className="flex items-start gap-4">
                    <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center group-hover:scale-110 transition-transform">
                      <sop.icon className="w-6 h-6 text-copper" />
                    </div>
                    <div>
                      <h3 className="font-bold text-text-primary mb-1">{sop.title}</h3>
                      <p className="text-sm text-text-secondary">{sop.desc}</p>
                    </div>
                  </div>
                  <div className="mt-4 pt-4 border-t border-border flex items-center justify-between">
                    <Badge variant="outline">{tr('دانلود PDF')}</Badge>
                    <Button variant="ghost" size="sm">
                      پیش‌نمایش
                      <ArrowRight className="w-4 h-4" />
                    </Button>
                  </div>
                </Card>
              ))}
            </div>
          </section>
        ) : null}

        {/* Masterclasses */}
        {filter === 'مسترکلاس‌ها' ? (
          <section aria-labelledby="masterclass-title">
            <header className="flex items-center justify-between mb-8">
              <h2 id="masterclass-title" className="text-2xl font-bold text-text-primary">{tr('مسترکلاس‌های زنده')}</h2>
              <Badge variant="outline">{tr('این هفته')}</Badge>
            </header>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              {[
                { title: 'پرامپت‌های پیشرفته برای ویدیو', instructor: 'سارا احمدی', date: 'پنج‌شنبه ۱۴ آذر، ۱۹:۰۰', duration: '۲ ساعت', seats: '۱۵ جا مانده', icon: Video },
                { title: 'استراتژی برند با AI', instructor: 'رضا کریمی', date: 'شنبه ۱۶ آذر، ۱۰:۰۰', duration: '۳ ساعت', seats: '۸ جا مانده', icon: Target },
                { title: 'موشن‌گرافیک برای استارتاپ', instructor: 'فاطمه رضایی', date: 'دوشنبه ۱۸ آذر، ۱۴:۰۰', duration: '۲.۵ ساعت', seats: 'کامل', icon: Sparkles },
              ].map((mc, i) => (
                <Card key={i} className="p-6 glass-card">
                  <div className="flex items-start gap-4">
                    <div className="w-14 h-14 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center">
                      <mc.icon className="w-7 h-7 text-copper" />
                    </div>
                    <div className="flex-1">
                      <h3 className="font-bold text-text-primary mb-1">{mc.title}</h3>
                      <p className="text-sm text-text-secondary mb-2">{mc.instructor}</p>
                      <div className="flex flex-wrap gap-4 text-sm text-text-muted">
                        <span><Clock className="w-4 h-4 mr-1" /> {mc.duration}</span>
                        <span><Calendar className="w-4 h-4 mr-1" /> {mc.date}</span>
                        <span className={mc.seats === 'کامل' ? 'text-error' : 'text-success'}>{mc.seats}</span>
                      </div>
                    </div>
                    <Button variant={mc.seats === 'کامل' ? 'outline' : 'primary'} disabled={mc.seats === 'کامل'}>
                      {mc.seats === 'کامل' ? 'تکمیل شده' : 'ثبت‌نام'}
                    </Button>
                  </div>
                </Card>
              ))}
            </div>
          </section>
        ) : null}
      </section>

      {/* CTA */}
      <section className="container-main text-center">
        <Card className="p-8 lg:p-12 max-w-2xl mx-auto glass-strong border-2 border-turquoise/30">
          <GraduationCap className="w-16 h-16 mx-auto mb-4 text-turquoise" />
          <h2 className="text-3xl font-black text-text-primary mb-4">{tr('آماده‌ید مهارت‌های AI خود را ارتقا دهید؟')}</h2>
          <p className="text-lg text-text-secondary mb-8">{tr('به بیش از ۳۰۰۰+ حرفه‌ای بپیوندید که با X Academy مهارت‌های آینده را یاد گرفته‌اند')}</p>
          <div className="flex flex-col sm:flex-row items-center justify-center gap-4">
            <Button size="lg" variant="primary">
              کاوش تمام دوره‌ها
              <ArrowRight className="w-5 h-5" />
            </Button>
            <Button variant="outline" size="lg">
              دانلود کاتالوگ
              <Download className="w-5 h-5" />
            </Button>
          </div>
        </Card>
      </section>
    </div>
  );
}