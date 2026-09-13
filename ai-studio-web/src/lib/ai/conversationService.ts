import { Conversation, ChatMessage } from '@/stores/aiStore';

export const CONVERSATION_SCHEMA_VERSION = 1;

export class ConversationService {
  private key = 'ai-storage';

  private getState() {
    if (typeof window === 'undefined') return { conversations: [], currentConversation: null };
    try {
      const raw = localStorage.getItem(this.key);
      if (!raw) return { conversations: [], currentConversation: null };
      const parsed = JSON.parse(raw);
      const state = parsed.state || parsed;
      const rawConvs = Array.isArray(state.conversations) ? state.conversations : [];
      const conversations: Conversation[] = rawConvs.map((c: any) => ({
        id: c.id || `conv-${Date.now()}`,
        title: c.title || 'گفتگوی جدید',
        messages: Array.isArray(c.messages) ? c.messages : [],
        createdAt: c.createdAt || Date.now(),
        updatedAt: c.updatedAt || Date.now(),
        totalTokens: c.totalTokens || 0,
        schemaVersion: c.schemaVersion || CONVERSATION_SCHEMA_VERSION,
        workspaceId: c.workspaceId, projectId: c.projectId, userId: c.userId,
      }));
      return { conversations, currentConversation: conversations[0] || null };
    } catch {
      return { conversations: [], currentConversation: null };
    }
  }

  private saveState(conversations: Conversation[], currentConversation: Conversation | null) {
    if (typeof window === 'undefined') return;
    try {
      const raw = localStorage.getItem(this.key);
      let obj = {};
      if (raw) { try { obj = JSON.parse(raw); } catch {} }
      const updated = {
        ...(typeof obj === 'object' && obj !== null ? obj : {}),
        state: {
          ...(typeof (obj as any)?.state === 'object' && (obj as any)?.state !== null ? (obj as any).state : {}),
          conversations, currentConversation,
        },
      };
      localStorage.setItem(this.key, JSON.stringify(updated));
    } catch {}
  }

  public listConversations(): Conversation[] {
    return [...this.getState().conversations].sort((a, b) => b.updatedAt - a.updatedAt);
  }

  public getConversation(id: string): Conversation | null {
    return this.getState().conversations.find((c) => c.id === id) || null;
  }

  public createConversation(title?: string, workspaceId?: string, projectId?: string): Conversation {
    const { conversations } = this.getState();
    const newConv: Conversation = {
      id: `conv-${Date.now()}-${Math.random().toString(36).substring(2, 7)}`,
      title: title?.trim() || 'گفتگوی جدید',
      messages: [], createdAt: Date.now(), updatedAt: Date.now(),
      totalTokens: 0, schemaVersion: CONVERSATION_SCHEMA_VERSION, workspaceId, projectId,
    };
    this.saveState([newConv, ...conversations], newConv);
    return newConv;
  }

  public updateConversation(id: string, patch: Partial<Conversation>): Conversation | null {
    const { conversations, currentConversation } = this.getState();
    let target: Conversation | null = null;
    const updated = conversations.map((c) => {
      if (c.id === id) { target = { ...c, ...patch, updatedAt: Date.now() }; return target; }
      return c;
    });
    if (!target) return null;
    this.saveState(updated, currentConversation?.id === id ? target : currentConversation);
    return target;
  }

  public deleteConversation(id: string): boolean {
    const { conversations, currentConversation } = this.getState();
    if (!conversations.some((c) => c.id === id)) return false;
    const remaining = conversations.filter((c) => c.id !== id);
    const sorted = [...remaining].sort((a, b) => b.updatedAt - a.updatedAt);
    const nextCurrent = currentConversation?.id === id ? (sorted[0] || null) : currentConversation;
    this.saveState(sorted, nextCurrent);
    return true;
  }

  public addMessage(conversationId: string, message: ChatMessage): Conversation | null {
    const { conversations, currentConversation } = this.getState();
    let target: Conversation | null = null;
    const updated = conversations.map((c) => {
      if (c.id === conversationId) {
        const messages = [...c.messages, message];
        let title = c.title;
        if (c.title === 'گفتگوی جدید' && message.role === 'user' && message.content.trim()) {
          const t = message.content.trim();
          title = t.length > 55 ? t.substring(0, 55) + '...' : t;
        }
        target = { ...c, messages, title, totalTokens: c.totalTokens + (message.tokensUsed || 0), updatedAt: Date.now() };
        return target;
      }
      return c;
    });
    if (!target) return null;
    this.saveState(updated, currentConversation?.id === conversationId ? target : currentConversation);
    return target;
  }

  public getMessages(conversationId: string): ChatMessage[] {
    return this.getConversation(conversationId)?.messages || [];
  }

  public clearConversation(conversationId: string): Conversation | null {
    return this.updateConversation(conversationId, { messages: [], totalTokens: 0 });
  }

  public renameConversation(id: string, title: string): Conversation | null {
    if (!title?.trim()) return null;
    return this.updateConversation(id, { title: title.trim() });
  }

  public searchConversations(query: string): Conversation[] {
    if (!query?.trim()) return this.listConversations();
    const q = query.trim().toLowerCase();
    return this.getState().conversations.filter((c) => c.title.toLowerCase().includes(q) || c.messages.some((m) => m.content.toLowerCase().includes(q)));
  }
}

export const conversationService = new ConversationService();
