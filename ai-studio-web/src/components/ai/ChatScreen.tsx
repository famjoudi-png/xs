'use client';
import { FA_EN } from '@/lib/faEn';
import { useLang } from '@/lib/i18n';

import { useState, useEffect, useRef } from 'react';
import { Card } from '@/components/ui/Card';
import { Button } from '@/components/ui/Button';
import { Input } from '@/components/ui/Input';
import { Badge } from '@/components/ui/Badge';
import { useAIStore } from '@/stores/aiStore';
import { clsx } from 'clsx';
import {
  Send, Bot, User, Copy, Edit, Trash2, MoreVertical,
  ChevronDown, Sparkles, Brain, Settings, Plus, Search,
  Loader2, CheckCircle2, MessageSquare
} from 'lucide-react';

export function ChatScreen() {
  const lang = useLang((s) => s.lang);
  const tr = (s: string) => (lang === 'en' ? (FA_EN[s] ?? s) : s);
  const L = (o: { fa?: string; en?: string } | null | undefined) => o?.[lang] ?? o?.fa ?? o?.en ?? '';
  const { conversations, currentConversation, addConversation, setCurrentConversation, deleteConversation, updateConversation, addMessage, updateMessage, isGenerating, setGenerating, selectedModel, temperature, maxTokens, incrementUsage, promptTemplates } = useAIStore();
  const [inputMessage, setInputMessage] = useState('');
  const [showNewChat, setShowNewChat] = useState(false);
  const [newChatTitle, setNewChatTitle] = useState('');
  const [showTemplates, setShowTemplates] = useState(false);
  const messagesEndRef = useRef<HTMLDivElement>(null);
  const messagesContainerRef = useRef<HTMLDivElement>(null);

  const [searchQuery, setSearchQuery] = useState('');
  const [editingConvId, setEditingConvId] = useState<string | null>(null);
  const [editingTitle, setEditingTitle] = useState('');

  useEffect(() => {
    if (!currentConversation && conversations.length > 0) {
      setCurrentConversation(conversations[0]);
    }
  }, [conversations, currentConversation, setCurrentConversation]);

  useEffect(() => {
    if (currentConversation && currentConversation.messages.length === 0) {
      setInputMessage('');
      setShowTemplates(true);
    }
  }, [currentConversation]);

  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: 'smooth' });
  };

  useEffect(() => {
    scrollToBottom();
  }, [currentConversation?.messages]);

  const handleSendMessage = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!inputMessage.trim() || isGenerating) return;

    const userMessage = inputMessage;
    setInputMessage('');

    // Add user message
    addMessage({
      id: `msg-${Date.now()}`,
      role: 'user',
      content: userMessage,
      timestamp: Date.now(),
    });

    // Create the assistant bubble placeholder (its content is filled in
    // by updateMessage once the real model response arrives).
    const aiMessageId = `msg-${Date.now() + 1}`;
    addMessage({
      id: aiMessageId,
      role: 'assistant',
      content: '',
      timestamp: Date.now(),
    });

    // Real AI call: ChatScreen → POST /api/ai/ → LiteLLM (:4000) → Ollama (:11434) → qwen3:8b
    setGenerating(true);

    try {
      // Build the conversation history in the format expected by /api/ai
      // ({ role, content }) and include the new user message. Empty
      // placeholder bubbles (content === '') are skipped.
      const history = [
        ...(currentConversation?.messages ?? []),
        { role: 'user' as const, content: userMessage },
      ]
        .filter((m) => typeof m.content === 'string' && m.content.trim().length > 0)
        .map((m) => ({ role: m.role, content: m.content }));

      const response = await fetch('/api/ai/', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({
          messages: history,
        }),
      });

      if (!response.ok) {
        const errorText = await response.text().catch(() => '');
        throw new Error(`API error ${response.status}: ${errorText || response.statusText}`);
      }

      const data = await response.json();

      // Put the model answer into the (previously empty) assistant bubble.
      updateMessage(aiMessageId, {
        content: data.content,
        model: 'qwen3:8b',
      });

      incrementUsage(data?.content?.length ?? 0);
    } catch (err) {
      console.error('[ChatScreen] Failed to fetch AI response:', err);

      // Never crash the UI – surface a clear error inside the same bubble.
      updateMessage(aiMessageId, {
        content:
          'متأسفانه در دریافت پاسخ از مدل محلی خطایی رخ داد. لطفاً مطمئن شوید Ollama و LiteLLM در حال اجرا هستند و دوباره تلاش کنید.',
        model: 'qwen3:8b',
      });
    } finally {
      setGenerating(false);
    }
  };

  const startNewChat = () => {
    const newConv = {
      id: `conv-${Date.now()}`,
      title: newChatTitle || 'گفتگوی جدید',
      messages: [],
      createdAt: Date.now(),
      updatedAt: Date.now(),
      totalTokens: 0,
    };
    addConversation(newConv);
    setCurrentConversation(newConv);
    setShowNewChat(false);
    setNewChatTitle('');
  };

  const renderEmptyState = () => (
    <div className="flex flex-col items-center justify-center h-full text-center">
      <div className="w-20 h-20 rounded-full bg-turquoise/15 flex items-center justify-center mb-6">
        <Brain className="w-10 h-10 text-turquoise" />
      </div>
      <h2 className="text-xl font-bold text-text-primary mb-2">{tr('به چت X Studio خوش آمدید')}</h2>
      <p className="text-text-secondary mb-6 max-w-md">
        از Gemini 1.5 Flash برای پاسخ به سوالات، نوشتن کد، تحلیل داده، و بسیاری کارهای دیگر استفاده کنید.
      </p>
      <div className="flex flex-wrap gap-3 justify-center">
        {[
          { label: 'نوشتن کد', prompt: 'یک کامپوننت React برای داشبورد تحلیلی بنویس' },
          { label: 'تحلیل داده', prompt: 'چگونه داده‌های فروش را تحلیل کنم؟' },
          { label: 'استراتژی محتوا', prompt: 'استراتژی محتوای ماهانه برای برند فشن' },
          { label: 'یادگیری', prompt: 'تفاوت Between useState و useReducer در React' },
        ].map((suggestion, i) => (
          <Button key={i} variant="outline" size="sm" onClick={() => {
            setInputMessage(suggestion.prompt);
            handleSendMessage(new Event('submit'));
          }}>
            {suggestion.label}
          </Button>
        ))}
      </div>
    </div>
  );

  const renderMessages = () => (
    <>
      {currentConversation?.messages.map((message, index) => (
        <div
          key={`${message.id}-${index}`}
          className={clsx(
            'flex gap-3 max-w-3xl',
            message.role === 'user' ? 'flex-row-reverse' : 'flex-row'
          )}
        >
          <div
            className={clsx(
              'w-8 h-8 rounded-full flex items-center justify-center flex-shrink-0',
              message.role === 'user' ? 'bg-turquoise/15 text-turquoise' : 'bg-copper/15 text-copper'
            )}
          >
            {message.role === 'user' ? <User className="w-5 h-5" /> : <Bot className="w-5 h-5" />}
          </div>
          <div className={clsx(
            'max-w-[70%] space-y-2',
            message.role === 'user' ? 'text-right' : 'text-left'
          )}>
            <div className={clsx(
              'px-4 py-3 rounded-[var(--radius-xl)]',
              message.role === 'user'
                ? 'bg-turquoise/10 text-text-primary rounded-bl-sm'
                : 'bg-surface text-text-primary rounded-br-sm border border-border'
            )}
            >
              <div className="whitespace-pre-wrap text-sm leading-relaxed">{message.content}</div>
            </div>
            <div className="flex items-center gap-2 mt-1 opacity-0 group-hover:opacity-100 transition-opacity">
              <span className="text-xs text-text-muted">
                {new Date(message.timestamp).toLocaleTimeString('fa-IR')}
              </span>
              <Button variant="ghost" size="sm" className="p-1" onClick={() => navigator.clipboard.writeText(message.content)}>
                <Copy className="w-4 h-4" />
              </Button>
            </div>
          </div>
        </div>
      ))}
    </>
  );

  return (
    <div className="h-full flex flex-col">
      {/* Header */}
      <header className="flex items-center justify-between p-4 border-b border-border glass-strong sticky top-16 z-30">
        <div className="flex items-center gap-4">
          <div className="w-10 h-10 rounded-[var(--radius-lg)] bg-turquoise/15 flex items-center justify-center">
            <MessageSquare className="w-5 h-5 text-turquoise" />
          </div>
          <div>
            <h1 className="text-xl font-black text-text-primary">{tr('چت جمینای')}</h1>
            <p className="text-xs text-text-muted">{currentConversation?.messages.length || 0} پیام • {selectedModel}</p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          <Badge variant="outline" className="gap-1">
            <Brain className="w-3 h-3" />
            {selectedModel}
          </Badge>
          <Badge variant="outline" className="gap-1">
            <Sparkles className="w-3 h-3" />
            دما: {temperature}
          </Badge>
        </div>
      </header>

      {/* Main Chat Area */}
      <div className="flex-1 flex overflow-hidden">
        {/* Sidebar - Conversations */}
        <aside className="w-72 lg:w-80 border-l border-border glass-strong flex flex-col hidden lg:flex">
          <div className="p-4 border-b border-border flex items-center justify-between">
            <h2 className="font-semibold text-text-primary">{tr('گفتگوها')}</h2>
            <Button variant="ghost" size="sm" onClick={() => setShowNewChat(true)}>
              <Plus className="w-4 h-4" />
            </Button>
          </div>

          <div className="px-4 pb-2">
            <Input
              placeholder={tr('جستجوی گفتگوها...')}
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full"
            />
          </div>

          {showNewChat && (
            <div className="p-4 border-b border-border">
              <Input
                label="عنوان گفتگو"
                placeholder={tr('مثال: پرسش درباره استراتژی برند')}
                value={newChatTitle}
                onChange={(e) => setNewChatTitle(e.target.value)}
                className="mb-2"
              />
              <div className="flex gap-2">
                <Button variant="primary" size="sm" fullWidth onClick={startNewChat} disabled={!newChatTitle.trim()}>
                  ایجاد
                </Button>
                <Button variant="ghost" size="sm" fullWidth onClick={() => { setShowNewChat(false); setNewChatTitle(''); }}>
                  لغو
                </Button>
              </div>
            </div>
          )}

          <div className="flex-1 overflow-y-auto p-2 space-y-1">
            {conversations.filter(c => c.title.toLowerCase().includes(searchQuery.toLowerCase())).length === 0 ? (
              <div className="p-4 text-center text-text-muted">
                <MessageSquare className="w-12 h-12 mx-auto mb-2 opacity-30" />
                <p className="text-sm">{tr('گفتگویی یافت نشد')}</p>
              </div>
            ) : null}

            <div className="space-y-1">
              {conversations
                .filter(c => c.title.toLowerCase().includes(searchQuery.toLowerCase()))
                .map(conv => (
                  <button
                    key={conv.id}
                    onClick={() => setCurrentConversation(conv)}
                    className={clsx(
                      'w-full p-3 rounded-[var(--radius-md)] text-right transition-all group',
                      'hover:bg-surface hover:border-border-light',
                      currentConversation?.id === conv.id && 'bg-turquoise/10 border-turquoise text-turquoise'
                    )}
                  >
                    {editingConvId === conv.id ? (
                      <div className="flex items-center gap-2">
                        <Input value={editingTitle} onChange={(e) => setEditingTitle(e.target.value)} className="h-8" />
                        <Button size="sm" onClick={(e) => { e.stopPropagation(); updateConversation(conv.id, { title: editingTitle }); setEditingConvId(null); }}>ثبت</Button>
                      </div>
                    ) : (
                      <div className="flex items-start justify-between gap-2">
                        <div className="flex-1 min-w-0">
                          <p className="font-medium text-sm truncate">{conv.title}</p>
                          <p className="text-xs text-text-muted truncate mt-1">
                            {new Date(conv.updatedAt).toLocaleDateString('fa-IR')} • {conv.messages.length} پیام
                          </p>
                        </div>
                        <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                          <button className="p-1 rounded hover:bg-surface" onClick={(e) => { e.stopPropagation(); setEditingConvId(conv.id); setEditingTitle(conv.title); }}>
                            <Edit className="w-4 h-4" />
                          </button>
                          <button className="p-1 rounded hover:bg-error/10 text-error" onClick={(e) => { e.stopPropagation(); deleteConversation(conv.id); }}>
                            <Trash2 className="w-4 h-4" />
                          </button>
                        </div>
                      </div>
                    )}
                  </button>
                ))}
            </div>
          </div>
        </aside>

        {/* Chat Messages */}
        <div className="flex-1 flex flex-col min-w-0">
          <div
            ref={messagesContainerRef}
            className="flex-1 overflow-y-auto p-6 space-y-6"
            role="log"
            aria-live="polite"
          >
            {currentConversation?.messages.length === 0 ? (
              renderEmptyState()
            ) : (
              renderMessages()
            )}

            {isGenerating && (
              <div className="flex gap-3 max-w-3xl" role="status" aria-live="polite">
                <div className="w-8 h-8 rounded-full bg-copper/15 flex items-center justify-center flex-shrink-0">
                  <Bot className="w-5 h-5 text-copper" />
                </div>
                <div className="bg-surface border border-border p-4 rounded-[var(--radius-xl)] rounded-br-sm max-w-[70%]">
                  <div className="flex items-center gap-2 text-text-muted">
                    <Loader2 className="w-5 h-5 animate-spin text-turquoise" />
                    <span>{tr('در حال تایپ...')}</span>
                  </div>
                </div>
              </div>
            )}

            <div ref={messagesEndRef} />
          </div>

          {/* Input Area */}
          <div className="p-4 border-t border-border glass-strong">
            <form onSubmit={handleSendMessage} className="flex items-end gap-3">
              <div className="flex-1 relative">
                <textarea
                  value={inputMessage}
                  onChange={(e) => setInputMessage(e.target.value)}
                  onKeyDown={(e) => { if (e.key === 'Enter' && !e.shiftKey) { e.preventDefault(); handleSendMessage(e); } }}
                  placeholder={tr('پیام خود را تایپ کنید... (Enter برای ارسال، Shift+Enter برای خط جدید)')}
                  rows={1}
                  className="input resize-none pr-12"
                  style={{ minHeight: '48px', maxHeight: '150px' }}
                  disabled={isGenerating}
                />
                <div className="absolute bottom-2 left-2 flex items-center gap-1">
                  <Button variant="ghost" size="sm" className="p-1" onClick={() => setShowTemplates(!showTemplates)} title={tr('قالب‌ها')}>
                    <Search className="w-4 h-4" />
                  </Button>
                </div>
              </div>

              {showTemplates && (
                <div className="absolute bottom-full left-0 mb-2 w-64 glass-strong rounded-[var(--radius-lg)] p-2 shadow-lg border border-border z-10 animate-slide-up">
                  <p className="text-xs font-medium text-text-muted mb-2 px-2">{tr('قالب‌های سریع')}</p>
                  {promptTemplates.slice(0, 4).map(t => (
                    <button
                      key={t.id}
                      onClick={() => { setInputMessage(t.prompt); setShowTemplates(false); }}
                      className="w-full p-2 rounded-[var(--radius-md)] text-right hover:bg-surface text-sm text-text-secondary transition-colors"
                    >
                      {t.name}
                    </button>
                  ))}
                  <Button variant="outline" size="sm" fullWidth className="mt-1" onClick={() => setShowTemplates(false)}>
                    بستن
                  </Button>
                </div>
              )}

              <Button
                type="submit"
                variant="primary"
                size="lg"
                disabled={!inputMessage.trim() || isGenerating}
                className="h-12"
              >
                {isGenerating ? <Loader2 className="w-5 h-5 animate-spin" /> : <Send className="w-5 h-5" />}
              </Button>
            </form>

            <div className="flex items-center justify-between mt-2 text-xs text-text-muted">
              <span>مدل: {selectedModel} • دما: {temperature} • ماکس توکن: {maxTokens.toLocaleString()}</span>
              <span>{currentConversation?.messages.length || 0} پیام در این گفتگو</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}