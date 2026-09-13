'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useNavigationStore } from '@/stores/navigationStore';
import { Button } from '@/components/ui/Button';
import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { ArrowRight, GraduationCap, BookOpen, Clock, Award, Users } from 'lucide-react';
import { clsx } from 'clsx';

const courses = [
  {
    id: 'course-1',
    title: { fa: 'مسترکلاس پرامپت انجینیرینگ', en: 'Prompt Engineering Masterclass' },
    instructor: 'دکتر علی محمدی',
    duration: '۱۲ ساعت',
    level: 'پیشرفته',
    students: '۱۲۰۰+',
    rating: 4.9,
  },
  {
    id: 'course-2',
    title: { fa: 'تولید ویدیو با Higgsfield', en: 'AI Video with Higgsfield' },
    instructor: 'سارا احمدی',
    duration: '۸ ساعت',
    level: 'متوسط',
    students: '۸۵۰+',
    rating: 4.8,
  },
  {
    id: 'course-3',
    title: { fa: 'استراتژی برند در عصر AI', en: 'Brand Strategy in AI Era' },
    instructor: 'رضا کریمی',
    duration: '۱۰ ساعت',
    level: 'همه سطح‌ها',
    students: '۶۰۰+',
    rating: 4.7,
  },
];

export function AcademyTeaser() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { navigateToWebsiteSection } = useNavigationStore();

  return (
    <section id="academy-teaser" aria-labelledby="academy-teaser-title">
      <div className="container-main">
        <header className="flex items-center justify-between mb-10">
          <div>
            <Badge variant="secondary" className="mb-2" dot>
              آکادمی
            </Badge>
            <h2 id="academy-teaser-title" className="text-3xl sm:text-4xl font-black text-text-primary">
              <span className="gradient-text">X Academy</span> و بانک دانش
            </h2>
          </div>
          <Button variant="outline" onClick={() => navigateToWebsiteSection('ACADEMY')}>
            کاوش دوره‌ها
            <ArrowRight className="w-5 h-5" />
          </Button>
        </header>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
          {courses.map((course) => (
            <article key={course.id} className="group">
              <Card className="h-full p-6 group-hover:border-turquoise/30 transition-all">
                <div className="flex items-center gap-2 mb-4">
                  <div className="w-10 h-10 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center">
                    <GraduationCap className="w-5 h-5 text-copper" />
                  </div>
                  <div>
                    <p className="font-medium text-text-primary">{L(course.title)}</p>
                    <p className="text-xs text-text-muted">{course.instructor}</p>
                  </div>
                </div>

                <div className="flex flex-wrap gap-3 mb-4">
                  <Badge variant="neutral"><Clock className="w-3 h-3 mr-1" /> {course.duration}</Badge>
                  <Badge variant="neutral"><Award className="w-3 h-3 mr-1" /> {course.level}</Badge>
                </div>

                <div className="flex items-center justify-between pt-4 border-t border-border">
                  <div className="flex items-center gap-2 text-sm text-text-secondary">
                    <Users className="w-4 h-4" />
                    <span>{course.students} دانشجو</span>
                  </div>
                  <div className="flex items-center gap-1 text-warning">
                    <span className="font-bold">{course.rating}</span>
                    <svg className="w-4 h-4 fill-current" viewBox="0 0 20 20"><path d="M9.049 2.927c.3-.921 1.603-.921 1.902 0l1.07 3.292a1 1 0 00.95.69h3.462c.969 0 1.371 1.24.588 1.81l-2.8 2.034a1 1 0 00-.364 1.118l1.07 3.292c.3.921-.755 1.688-1.54 1.118l-2.8-2.034a1 1 0 00-1.175 0l-2.8 2.034c-.784.57-1.838-.197-1.539-1.118l1.07-3.292a1 1 0 00-.364-1.118L2.98 8.72c-.783-.57-.38-1.81.588-1.81h3.461a1 1 0 00.951-.69l1.07-3.292z" /></svg>
                  </div>
                </div>
              </Card>
            </article>
          ))}
        </div>

        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mt-10">
          <Card className="p-6 text-center glass-card">
            <BookOpen className="w-12 h-12 mx-auto mb-4 text-turquoise" />
            <h3 className="font-bold text-text-primary mb-2">{tr('کتابخانه SOP')}</h3>
            <p className="text-text-secondary text-sm mb-4">{tr('دسترسی به ۵۰+ SOP استاندارد پروژه')}</p>
            <Badge variant="primary">{tr('مشاهده SOPها')}</Badge>
          </Card>
          <Card className="p-6 text-center glass-card">
            <Award className="w-12 h-12 mx-auto mb-4 text-copper" />
            <h3 className="font-bold text-text-primary mb-2">{tr('گواهینامه‌ها')}</h3>
            <p className="text-text-secondary text-sm mb-4">{tr('گواهینامه‌های معتبر X Studio')}</p>
            <Badge variant="secondary">{tr('دریافت گواهی')}</Badge>
          </Card>
          <Card className="p-6 text-center glass-card">
            <Users className="w-12 h-12 mx-auto mb-4 text-success" />
            <h3 className="font-bold text-text-primary mb-2">{tr('انجمن متخصصان')}</h3>
            <p className="text-text-secondary text-sm mb-4">{tr('عضویت در جامعه X Network')}</p>
            <Badge variant="success">{tr('پیوستن')}</Badge>
          </Card>
        </div>

        <div className="text-center mt-8">
          <Button size="lg" onClick={() => navigateToWebsiteSection('ACADEMY')}>
            ورود به آکادمی
            <ArrowRight className="w-5 h-5" />
          </Button>
        </div>
      </div>
    </section>
  );
}