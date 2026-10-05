'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';
import { apiClient } from '@/lib/apiClient';

import { useState } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Badge } from '@/components/ui/Badge';
import { useAIStore } from '@/stores/aiStore';
import { clsx } from 'clsx';
import {
  Zap, Brain, Image, Video, Music, FileText, Settings,
  Copy, Download, RefreshCw, ChevronDown, Sparkles,
  SlidersHorizontal, Palette, Type, Layers
} from 'lucide-react';

const MODES = [
  { id: 'text', label: { fa: 'متن به متن', en: 'Text to Text' }, icon: Type, desc: { fa: 'تولید، بازنویسی، خلاصه‌سازی متن', en: 'Generate, rewrite, summarize text' } },
  { id: 'image', label: { fa: 'متن به تصویر', en: 'Text to Image' }, icon: Image, desc: { fa: 'تولید تصویر با Imagen 3', en: 'Generate images with Imagen 3' } },
  { id: 'video', label: { fa: 'متن به ویدیو', en: 'Text to Video' }, icon: Video, desc: { fa: 'تولید ویدیو با Veo/Higgsfield', en: 'Generate video with Veo' } },
  { id: 'remix', label: { fa: 'ریمیکس محتوا', en: 'Content Remix' }, icon: Layers, desc: { fa: 'تغییر سبک، لحن، فرمت محتوا', en: 'Change style, tone, format' } },
];

const STYLE_PRESETS = [
  { id: 'cinematic', label: { fa: 'سینمایی', en: 'Cinematic' }, icon: Video },
  { id: 'minimal', label: { fa: 'مینیمال', en: 'Minimal' }, icon: Palette },
  { id: 'corporate', label: { fa: 'سازمانی', en: 'Corporate' }, icon: FileText },
  { id: 'creative', label: { fa: 'خلاقانه', en: 'Creative' }, icon: Sparkles },
  { id: 'technical', label: { fa: 'فنی', en: 'Technical' }, icon: Settings },
];

export function AiRemixer() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { promptTemplates, addPromptTemplate, selectedModel, setModel, temperature, setTemperature, maxTokens, setMaxTokens, isGenerating, incrementUsage, currentConversation, setCurrentConversation, addMessage, updateMessage } = useAIStore();
  const [activeMode, setActiveMode] = useState('text');
  const [prompt, setPrompt] = useState('');
  const [inputContent, setInputContent] = useState('');
  const [selectedStyle, setSelectedStyle] = useState('cinematic');
  const [output, setOutput] = useState('');
  const [showTemplates, setShowTemplates] = useState(false);
  const [showSettings, setShowSettings] = useState(false);

  const handleGenerate = async () => {
    const userPrompt = prompt.trim() || inputContent.trim();
    if (!userPrompt) return;

    setOutput('در حال تولید...');
    incrementUsage(1000);

    // Real backend call — /api/ai (Query Router + RAG + Hybrid Web + Qwen)
    const systemByMode: Record<string, string> = {
      text: 'You are X Studio AI content generator. Produce high-quality, well-structured content based on the user prompt. Answer in Persian.',
      image: 'You are an expert prompt engineer for image generation (Imagen). Given the user idea, produce a detailed vivid image-generation prompt in English, then a short Persian description.',
      video: 'You are an expert prompt engineer for cinematic video generation (Veo / Higgsfield). Given the user idea, produce a detailed video-generation prompt in English, then a short Persian description.',
      remix: 'You are X Studio content remixer. Rewrite the user content in the requested style while keeping the core meaning. Answer in Persian.',
    };

    try {
      // Unified client (Phase 18): parses JSON and normalizes both response
      // shapes — non-2xx statuses throw ApiError with the backend message.
      const result = await apiClient.request<any>('/ai/', {
        method: 'POST',
        body: JSON.stringify({
          messages: [
            {
              role: 'system',
              content: `${systemByMode[activeMode] ?? systemByMode.text} Style preset: ${selectedStyle}. Temperature: ${temperature}. Max tokens: ${maxTokens}.`,
            },
            { role: 'user', content: userPrompt },
          ],
        }),
      });
      const data = result.data;
      if (data?.error) {
        setOutput(`خطا در تولید: ${data.error}`);
        return;
      }
      setOutput(typeof data.content === 'string' && data.content ? data.content : 'پاسخی از مدل دریافت نشد.');
    } catch (err) {
      setOutput(`خطا در اتصال به سرویس هوش مصنوعی: ${err instanceof Error ? err.message : String(err)}`);
    }
  };

  return (
    <div className="space-y-6 max-w-5xl mx-auto">
      <header className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <div className="w-12 h-12 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center">
            <Brain className="w-6 h-6 text-turquoise" />
          </div>
          <div>
            <h1 className="text-2xl font-black text-text-primary">{tr('ریمیکسر AI')}</h1>
            <p className="text-text-secondary">{tr('تولید و تبدیل محتوا با Gemini 1.5 Flash و Vertex AI')}</p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Badge variant="outline" className="gap-1">
            <Brain className="w-3 h-3" />
            {selectedModel}
          </Badge>
<Badge variant="outline" className="gap-1">
              <SlidersHorizontal className="w-3 h-3" />
              دما: {temperature}
            </Badge>
        </div>
      </header>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Left Panel - Mode Selection & Input */}
        <div className="lg:col-span-1 space-y-6">
          {/* Mode Selector */}
          <Card className="p-4">
            <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
              <Zap className="w-5 h-5 text-turquoise" />
              حالت تولید
            </h3>
            <div className="space-y-2" role="radiogroup">
              {MODES.map(mode => (
                <button
                  key={mode.id}
                  onClick={() => setActiveMode(mode.id)}
                  role="radio"
                  aria-checked={activeMode === mode.id}
                  className={clsx(
                    'w-full p-4 rounded-[var(--radius-lg)] text-right transition-all border-2',
                    activeMode === mode.id
                      ? 'border-turquoise bg-turquoise/10 text-text-primary'
                      : 'border-border hover:border-border-light hover:bg-surface'
                  )}
                >
                  <div className="flex items-center gap-3">
                    <div className="w-10 h-10 rounded-[var(--radius-md)] flex items-center justify-center" style={{ backgroundColor: activeMode === mode.id ? 'var(--color-turquoise)' : 'var(--color-surface)' }}>
                      <mode.icon className="w-5 h-5" style={{ color: activeMode === mode.id ? 'var(--color-midnight)' : 'var(--color-text-secondary)' }} />
                    </div>
                    <div className="flex-1 text-right">
                      <p className="font-medium">{L(mode.label)}</p>
                      <p className="text-xs text-text-muted">{L(mode.desc)}</p>
                    </div>
                  </div>
                </button>
              ))}
            </div>
          </Card>

          {/* Style Presets */}
          <Card className="p-4">
            <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
              <Palette className="w-5 h-5 text-copper" />
              پیش‌تنظیم سبک
            </h3>
            <div className="grid grid-cols-2 gap-2">
              {STYLE_PRESETS.map(style => (
                <button
                  key={style.id}
                  onClick={() => setSelectedStyle(style.id)}
                  className={clsx(
                    'p-3 rounded-[var(--radius-md)] text-right transition-all border-2',
                    selectedStyle === style.id
                      ? 'border-copper bg-copper/10 text-copper'
                      : 'border-border hover:border-border-light hover:bg-surface'
                  )}
                >
                  <div className="flex items-center gap-2">
                    <style.icon className="w-4 h-4" />
                    <span className="font-medium">{L(style.label)}</span>
                  </div>
                </button>
              ))}
            </div>
          </Card>

          {/* Templates */}
          <Card className="p-4">
            <div className="flex items-center justify-between mb-4">
              <h3 className="font-semibold text-text-primary flex items-center gap-2">
                <FileText className="w-5 h-5 text-info" />
                قالب‌های پرامپت
              </h3>
              <Button variant="ghost" size="sm" onClick={() => setShowTemplates(!showTemplates)}>
                <ChevronDown className={clsx('w-4 h-4 transition-transform', showTemplates && 'rotate-180')} />
              </Button>
            </div>

            {showTemplates && (
              <div className="space-y-2">
                {promptTemplates.slice(0, 5).map(template => (
                  <button
                    key={template.id}
                    onClick={() => { setPrompt(template.prompt); setShowTemplates(false); }}
                    className={clsx(
                      'w-full p-3 rounded-[var(--radius-md)] text-right transition-all border',
                      'border-border hover:border-border-light hover:bg-surface'
                    )}
                  >
                    <div className="flex items-center justify-between">
                      <div>
                        <p className="font-medium text-sm">{template.name}</p>
                        <p className="text-xs text-text-muted">{template.category}</p>
                      </div>
                      <Badge variant="neutral" className="text-[10px]">{template.tags.length} برچسب</Badge>
                    </div>
                  </button>
                ))}
                <Button variant="outline" size="sm" fullWidth onClick={() => setShowTemplates(false)}>
                  نمایش همه قالب‌ها
                </Button>
              </div>
            )}
          </Card>
        </div>

        {/* Middle Panel - Input Area */}
        <div className="lg:col-span-1 space-y-4">
          <Card className="p-4">
            <div className="flex items-center justify-between mb-4">
              <h3 className="font-semibold text-text-primary">{tr('ورودی')}</h3>
              <div className="flex items-center gap-2">
                <Button variant="ghost" size="sm" onClick={() => setPrompt('')}>
                  <RefreshCw className="w-4 h-4" />
                  پاک کردن
                </Button>
              </div>
            </div>

            {activeMode === 'remix' ? (
              <Input
                as="textarea"
                label="محتوای اصلی برای ریمیکس"
                placeholder={tr('متنی که می‌خواهید سبک آن را تغییر دهید اینجا قرار دهید...')}
                value={inputContent}
                onChange={(e) => setInputContent(e.target.value)}
                rows={6}
              />
            ) : (
              <>
                <Input
                  as="textarea"
                  label={activeMode === 'image' ? 'توضیح تصویر' : activeMode === 'video' ? 'توضیح ویدیو' : 'پرامپت'}
                  placeholder={activeMode === 'image' ? 'یک منظره شهری آینده‌نما با نورهای نئونی...' : activeMode === 'video' ? 'ویدیو ۱۰ ثانیه‌ای معرفی محصول جدید...' : 'یک مقاله ۵۰۰ کلمه‌ای درباره هوش مصنوعی در بازاریابی بنویسید...'}
                  value={prompt}
                  onChange={(e) => setPrompt(e.target.value)}
                  rows={6}
                />
                {activeMode === 'text' && (
                  <div className="mt-3 pt-3 border-t border-border">
                    <label className="block text-sm font-medium text-text-secondary mb-2">{tr('محتوا برای ریمیکس (اختیاری)')}</label>
                    <textarea
                      value={inputContent}
                      onChange={(e) => setInputContent(e.target.value)}
                      rows={3}
                      className="input resize-none"
                      placeholder={tr('متنی که می‌خواهید خلاصه، بازنویسی یا تغییر سبک دهید...')}
                    />
                  </div>
                )}
              </>
            )}

            <Button
              variant="primary"
              size="lg"
              fullWidth
              leftIcon={<Sparkles className="w-5 h-5" />}
              onClick={handleGenerate}
              disabled={isGenerating || (!prompt.trim() && !inputContent.trim())}
            >
              {isGenerating ? (
                <>
                  <svg className="animate-spin h-5 w-5" viewBox="0 0 24 24"><circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="3" fill="none" /><path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" /></svg>
                  در حال تولید...
                </>
              ) : (
                <>
                  تولید محتوا
                  <Sparkles className="w-5 h-5" />
                </>
              )}
            </Button>
          </Card>

          {/* Settings Panel */}
          <Card className="p-4">
            <h3 className="font-semibold text-text-primary mb-4 flex items-center gap-2">
              <Settings className="w-5 h-5 text-text-secondary" />
              تنظیمات مدل
            </h3>
            <div className="space-y-4">
              <div>
                <label className="block text-sm font-medium text-text-secondary mb-2">{tr('مدل')}</label>
                <select
                  value={selectedModel}
                  onChange={(e) => setModel(e.target.value)}
                  className="input appearance-none"
                >
                  <option value="gemini-1.5-flash">{tr('Gemini 1.5 Flash (سریع، رایگان)')}</option>
                  <option value="gemini-1.5-pro">{tr('Gemini 1.5 Pro (قدرت‌پذیرتر)')}</option>
                </select>
              </div>
              <div>
                <label className="block text-sm font-medium text-text-secondary mb-2">
                  دما (Temperature): {temperature}
                </label>
                <input
                  type="range"
                  min="0"
                  max="1"
                  step="0.1"
                  value={temperature}
                  onChange={(e) => setTemperature(parseFloat(e.target.value))}
                  className="w-full h-2 bg-surface rounded-lg appearance-none cursor-pointer accent-turquoise"
                />
                <p className="text-xs text-text-muted">{tr('اینجا ۰ = دقیق و تعیین‌گرا، ۱ = خلاقانه و تصادفی')}</p>
              </div>
              <div>
                <label className="block text-sm font-medium text-text-secondary mb-2">
                  حداکثر توکن: {maxTokens.toLocaleString()}
                </label>
                <input
                  type="range"
                  min="1024"
                  max="8192"
                  step="512"
                  value={maxTokens}
                  onChange={(e) => setMaxTokens(parseInt(e.target.value))}
                  className="w-full h-2 bg-surface rounded-lg appearance-none cursor-pointer accent-copper"
                />
              </div>
            </div>
          </Card>
        </div>

        {/* Right Panel - Output */}
        <div className="lg:col-span-1 space-y-4">
          <Card className="p-4 h-full flex flex-col">
            <div className="flex items-center justify-between mb-4">
              <h3 className="font-semibold text-text-primary flex items-center gap-2">
                <Sparkles className="w-5 h-5 text-success" />
                خروجی تولید شده
              </h3>
              <div className="flex items-center gap-2">
                <Button variant="ghost" size="sm" onClick={() => navigator.clipboard.writeText(output)}>
                  <Copy className="w-4 h-4" />
                </Button>
                <Button variant="ghost" size="sm" onClick={() => {
                  const blob = new Blob([output], { type: 'text/plain' });
                  const url = URL.createObjectURL(blob);
                  const a = document.createElement('a');
                  a.href = url;
                  a.download = `ai-output-${Date.now()}.txt`;
                  a.click();
                }}>
                  <Download className="w-4 h-4" />
                </Button>
                <Button variant="ghost" size="sm" onClick={() => setOutput('')}>
                  <RefreshCw className="w-4 h-4" />
                </Button>
              </div>
            </div>

            <div className="flex-1 min-h-[400px] p-4 bg-surface rounded-[var(--radius-lg)] border border-border font-mono text-sm leading-relaxed whitespace-pre-wrap overflow-y-auto text-text-secondary">
              {output || (
                <div className="flex flex-col items-center justify-center h-full text-text-muted">
                  <Sparkles className="w-16 h-16 mb-4 opacity-30" />
                  <p className="text-center">{tr('خروجی اینجا نمایش داده می‌شود')}</p>
                  <p className="text-xs text-center mt-2">{tr('پرامپت خود را وارد کرده و دکمه تولید را بزنید')}</p>
                </div>
              )}
            </div>

            {output && (
              <div className="mt-4 pt-4 border-t border-border flex items-center justify-between text-sm text-text-muted">
                <span>تقریباً {output.split(' ').length} کلمه • {Math.ceil(output.length / 4)} توکن</span>
                <Badge variant="outline" className="gap-1">
                  <Brain className="w-3 h-3" />
                  {selectedModel}
                </Badge>
              </div>
            )}
          </Card>
        </div>
      </div>
    </div>
  );
}