'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { Card } from '@/components/ui/Card';
import { Badge } from '@/components/ui/Badge';
import { useProjectStore } from '@/stores/projectStore';
import { clsx } from 'clsx';
import { DollarSign, TrendingUp, TrendingDown, Users, Clock, Target, Activity, Shield, BarChart, PieChart } from 'lucide-react';
import { STUDIO_HUB_LABELS } from '@/types';

export function ERPDashboard() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { projects } = useProjectStore();

  const activeProjects = projects.filter(p => p.status === 'IN_PROGRESS');
  const totalBudget = projects.reduce((sum, p) => sum + p.erpFinancials.estimatedBudgetUsd, 0);
  const totalSpent = projects.reduce((sum, p) => sum + p.erpFinancials.actualSpentUsd, 0);
  const totalAllocatedHours = projects.reduce((sum, p) => sum + p.erpFinancials.allocatedHours, 0);
  const totalLoggedHours = projects.reduce((sum, p) => sum + p.erpFinancials.loggedHours, 0);
  const avgHealth = projects.length > 0 ? Math.round(projects.reduce((sum, p) => sum + p.healthScore, 0) / projects.length) : 0;
  const avgProgress = projects.length > 0 ? Math.round(projects.reduce((sum, p) => sum + p.completionProgress, 0) / projects.length) : 0;

  const stats = [
    { label: 'مجموع بودجه', value: `$${totalBudget.toLocaleString()}`, icon: DollarSign, color: '#00E5FF', trend: '+12%', trendUp: true },
    { label: 'مصرف شده', value: `$${totalSpent.toLocaleString()}`, icon: TrendingUp, color: '#FF6B00', trend: `${((totalSpent/totalBudget)*100).toFixed(1)}%`, trendUp: false },
    { label: 'مانده بودجه', value: `$${(totalBudget - totalSpent).toLocaleString()}`, icon: DollarSign, color: '#10B981', trend: `${((totalBudget-totalSpent)/totalBudget*100).toFixed(1)}%`, trendUp: true },
    { label: 'ساعات تخصیص', value: `${totalAllocatedHours.toLocaleString()} ساعت`, icon: Clock, color: '#8B5CF6', trend: `${((totalLoggedHours/totalAllocatedHours)*100).toFixed(1)}% استفاده`, trendUp: true },
    { label: 'ساعات ثبت', value: `${totalLoggedHours.toLocaleString()} ساعت`, icon: Activity, color: '#EC4899', trend: '', trendUp: false },
    { label: 'میانگین سلامت', value: `${avgHealth}%`, icon: Shield, color: avgHealth > 80 ? '#10B981' : avgHealth > 50 ? '#F59E0B' : '#EF4444', trend: '', trendUp: true },
    { label: 'میانگین پیشرفت', value: `${avgProgress}%`, icon: Target, color: '#00C8FF', trend: '', trendUp: true },
    { label: 'پروژه‌های فعال', value: `${activeProjects.length} از ${projects.length}`, icon: Users, color: '#6366F1', trend: '', trendUp: true },
  ];

  return (
    <div className="space-y-6 max-w-7xl mx-auto">
      <header className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-copper/15 flex items-center justify-center">
            <BarChart className="w-6 h-6 text-copper" />
          </div>
          <div>
            <h1 className="text-2xl font-black text-text-primary">{tr('مرکز ERP')}</h1>
            <p className="text-text-secondary">{tr('مدیریت مالی، منابع و KPI پروژه‌ها')}</p>
          </div>
        </div>
        <Badge variant="primary" dot>{tr('زنده')}</Badge>
      </header>

      {/* Stats Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        {stats.map((stat, i) => (
          <Card key={i} className="p-5 glass-card hover:border-turquoise/30 transition-all">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-3">
                <div className="w-10 h-10 rounded-[var(--radius-lg)] flex items-center justify-center" style={{ backgroundColor: `${stat.color}15` }}>
                  <stat.icon className="w-5 h-5" style={{ color: stat.color }} />
                </div>
                <div>
                  <p className="text-sm text-text-muted">{stat.label}</p>
                  <p className="text-xl font-black text-text-primary">{stat.value}</p>
                </div>
              </div>
              {stat.trend && (
                <Badge variant={stat.trendUp ? 'success' : 'warning'} className="text-xs">
                  {stat.trend}
                </Badge>
              )}
            </div>
          </Card>
        ))}
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Budget Allocation */}
        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
            <PieChart className="w-5 h-5 text-turquoise" />
            توزیع بودجه بر اساس هاب
          </h3>
          <div className="space-y-3">
            {['X_PRODUCTION', 'X_CREATIVE', 'X_DIGITAL', 'X_ADVERTISING', 'X_AI_LAB', 'سایر'].map((hub, i) => {
              const percentage = [35, 25, 15, 10, 10, 5][i];
              const colors = ['#10B981', '#8B5CF6', '#00E5FF', '#FF6B00', '#00C8FF', '#6D6D6D'];
              return (
                <div key={hub} className="flex items-center gap-4">
                  <div className="w-32 flex items-center gap-2">
                    <div className="w-3 h-3 rounded" style={{ backgroundColor: colors[i] }} />
                    <span className="text-sm text-text-secondary truncate">{hub}</span>
                  </div>
                  <div className="flex-1 h-2 bg-surface rounded-full overflow-hidden">
                    <div className="h-full rounded-full transition-all duration-500" style={{ width: `${percentage}%`, backgroundColor: colors[i] }} />
                  </div>
                  <span className="text-sm font-medium text-text-primary w-12 text-left">{percentage}%</span>
                </div>
              );
            })}
          </div>
        </Card>

        {/* Resource Utilization */}
        <Card className="p-6">
          <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
            <Users className="w-5 h-5 text-turquoise" />
            استفاده از منابع تیم
          </h3>
          <div className="space-y-4">
            {[
              { name: 'معماری برند', role: 'Director', tasks: 5, workload: 85, color: '#00E5FF' },
              { name: 'تولید ویدیو AI', role: 'Producer', tasks: 8, workload: 92, color: '#10B981' },
              { name: 'محصولات دیجیتال', role: 'Developer', tasks: 12, workload: 78, color: '#8B5CF6' },
              { name: 'کمپین تبلیغاتی', role: 'Media Buyer', tasks: 6, workload: 88, color: '#FF6B00' },
              { name: 'آزمایشگاه AI', role: 'Researcher', tasks: 4, workload: 65, color: '#00C8FF' },
            ].map((member, i) => (
              <div key={i} className="space-y-2">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <div className="w-8 h-8 rounded-full flex items-center justify-center text-white text-sm font-bold" style={{ backgroundColor: member.color }}>
                      {member.name.charAt(0)}
                    </div>
                    <div>
                      <p className="font-medium text-text-primary text-sm">{member.name}</p>
                      <p className="text-xs text-text-muted">{member.role}</p>
                    </div>
                  </div>
                  <span className="text-sm font-bold" style={{ color: member.workload > 85 ? '#EF4444' : member.workload > 70 ? '#F59E0B' : '#10B981' }}>
                    {member.workload}%
                  </span>
                </div>
                <div className="h-2 bg-surface rounded-full overflow-hidden">
                  <div className="h-full rounded-full transition-all duration-500" style={{ width: `${member.workload}%`, backgroundColor: member.color }} />
                </div>
                <div className="flex justify-between text-xs text-text-muted">
                  <span>{member.tasks} تسک فعال</span>
                  <span>{member.workload > 85 ? 'بیش از حد' : member.workload > 70 ? 'پر' : 'عادی'}</span>
                </div>
              </div>
            ))}
          </div>
        </Card>
      </div>

      {/* Project Financial Table */}
      <Card className="p-6">
        <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
          <DollarSign className="w-5 h-5 text-turquoise" />
          جزئیات مالی پروژه‌ها
        </h3>
        <div className="overflow-x-auto">
          <table className="w-full text-right">
            <thead>
              <tr className="border-b border-border text-text-muted text-sm">
                <th className="pb-3 text-right">{tr('پروژه')}</th>
                <th className="pb-3 text-left">{tr('هاب')}</th>
                <th className="pb-3 text-left">{tr('بودجه')}</th>
                <th className="pb-3 text-left">{tr('مصرف')}</th>
                <th className="pb-3 text-left">{tr('مانده')}</th>
                <th className="pb-3 text-left">{tr('ساعات (تخصیص/ثبت)')}</th>
                <th className="pb-3 text-left">{tr('سلامت')}</th>
                <th className="pb-3 text-left">{tr('پیشرفت')}</th>
              </tr>
            </thead>
            <tbody>
              {projects.slice(0, 10).map((project) => {
                const hubInfo = STUDIO_HUB_LABELS[project.hub];
                const budget = project.erpFinancials.estimatedBudgetUsd;
                const spent = project.erpFinancials.actualSpentUsd;
                const remaining = budget - spent;
                const hoursPercent = project.erpFinancials.allocatedHours > 0
                  ? Math.round((project.erpFinancials.loggedHours / project.erpFinancials.allocatedHours) * 100)
                  : 0;
                return (
                  <tr key={project.id} className="border-b border-border/50 hover:bg-surface/50 transition-colors">
                    <td className="py-3 font-medium text-text-primary">{project.title}</td>
                    <td className="py-3">
                      <Badge variant="outline" className="text-xs" style={{ borderColor: hubInfo.color, color: hubInfo.color }}>
                        {L(hubInfo)}
                      </Badge>
                    </td>
                    <td className="py-3 text-text-primary">${budget.toLocaleString()}</td>
                    <td className="py-3 text-warning">${spent.toLocaleString()}</td>
                    <td className="py-3 text-success">${remaining.toLocaleString()}</td>
                    <td className="py-3 text-text-secondary">
                      ${project.erpFinancials.allocatedHours.toLocaleString()} / ${project.erpFinancials.loggedHours.toLocaleString()} (${hoursPercent}%)
                    </td>
                    <td className="py-3">
                      <div className="w-20 h-2 bg-surface rounded-full overflow-hidden">
                        <div className="h-full rounded-full" style={{ width: `${project.healthScore}%`, backgroundColor: project.healthScore > 80 ? '#10B981' : project.healthScore > 50 ? '#F59E0B' : '#EF4444' }} />
                      </div>
                    </td>
                    <td className="py-3">
                      <div className="w-20 h-2 bg-surface rounded-full overflow-hidden">
                        <div className="h-full rounded-full bg-turquoise" style={{ width: `${project.completionProgress}%` }} />
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </Card>
    </div>
  );
}