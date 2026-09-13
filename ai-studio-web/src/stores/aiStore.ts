import { create } from 'zustand';
import { persist } from 'zustand/middleware';

export interface ChatMessage {
  id: string;
  role: 'user' | 'assistant' | 'system';
  content: string;
  timestamp: number;
  status?: 'pending' | 'streaming' | 'completed' | 'error' | 'cancelled';
  sources?: Array<{ title: string; source: string; score?: number }>;
  toolsUsed?: Array<{ toolId: string; result?: any }>;
  route?: string;
  provider?: string;
  model?: string;
  tokensUsed?: number;
}

export interface Conversation {
  id: string;
  title: string;
  messages: ChatMessage[];
  createdAt: number;
  updatedAt: number;
  projectId?: string;
  workspaceId?: string;
  userId?: string;
  totalTokens: number;
  schemaVersion?: number;
}

export interface PromptTemplate {
  id: string;
  name: string;
  description: string;
  prompt: string;
  category: string;
  tags: string[];
  isFavorite: boolean;
  createdAt: number;
  updatedAt: number;
}

interface AIState {
  conversations: Conversation[];
  currentConversation: Conversation | null;
  promptTemplates: PromptTemplate[];
  isGenerating: boolean;
  selectedModel: string;
  temperature: number;
  maxTokens: number;
  usageStats: { requestsToday: number; tokensToday: number; lastReset: number };
  setConversations: (conversations: Conversation[]) => void;
  addConversation: (conversation: Conversation) => void;
  updateConversation: (id: string, data: Partial<Conversation>) => void;
  deleteConversation: (id: string) => void;
  setCurrentConversation: (conversation: Conversation | null) => void;
  addMessage: (message: ChatMessage) => void;
  updateMessage: (messageId: string, data: Partial<ChatMessage>) => void;
  setPromptTemplates: (templates: PromptTemplate[]) => void;
  addPromptTemplate: (template: PromptTemplate) => void;
  updatePromptTemplate: (id: string, data: Partial<PromptTemplate>) => void;
  deletePromptTemplate: (id: string) => void;
  setGenerating: (generating: boolean) => void;
  setModel: (model: string) => void;
  setTemperature: (temp: number) => void;
  setMaxTokens: (tokens: number) => void;
  incrementUsage: (tokens: number) => void;
}

const defaultTemplates: PromptTemplate[] = [
  {
    id: 'strategy-brief',
    name: 'Strategic Brief Generator',
    description: 'Generates a comprehensive strategic brief from client input',
    category: 'Strategy',
    prompt: `Act as a Senior Brand Strategist. Create a comprehensive strategic brief based on the following client information:

Client: {clientName}
Industry: {industry}
Problem: {problem}
Target Audience: {audience}
Primary KPI: {kpi}
Budget Tier: {budget}

Output a structured brief with:
1. Business Context & Problem Statement
2. Target Audience Persona
3. Strategic Positioning Recommendation
4. Content Pillars (3-4)
5. Funnel Stage Focus
6. Media Architecture Blueprint
7. Success Metrics & KPIs
8. Recommended Next Steps`,
    tags: ['strategy', 'brief', 'positioning'],
    isFavorite: true,
    createdAt: Date.now(),
    updatedAt: Date.now(),
  },
  {
    id: 'creative-script',
    name: 'AI Video Script Writer',
    description: 'Writes cinematic 6-frame storyboard scripts for AI video generation',
    category: 'Creative',
    prompt: `Act as an award-winning Creative Director. Write a cinematic 6-frame storyboard script for AI video generation (Higgsfield/Veo).

Brand: {brandName}
Campaign Goal: {goal}
Tone: {tone}
Key Message: {message}
Duration: {duration} seconds

Structure:
Frame 1 - HOOK (0-3s): Visual + Audio + Text Overlay
Frame 2 - WORLD BUILDING (3-8s): Atmosphere + Environment
Frame 3 - CONFLICT (8-15s): Tension + Problem Visualization
Frame 4 - CLIMAX (15-22s): Solution Reveal + Emotional Peak
Frame 5 - RESOLUTION (22-28s): Brand Integration + Benefit
Frame 6 - CTA (28-30s): Clear Action + Logo + Tagline

For each frame provide:
- Camera angle/movement
- Lighting style
- Color palette
- AI Prompt for generation
- Audio/SFX cues`,
    tags: ['video', 'storyboard', 'higgsfield', 'cinematic'],
    isFavorite: true,
    createdAt: Date.now(),
    updatedAt: Date.now(),
  },
  {
    id: 'cost-estimator',
    name: 'Project Cost Estimator',
    description: 'Estimates project cost based on scope, quality, and timeline',
    category: 'Business',
    prompt: `Act as a Production Estimator for an AI Creative Studio. Calculate project investment based on:

Project Type: {projectType}
Hub: {hub}
Scale: {scale} (Starter/Enterprise/Cinematic)
Quality: {quality} (1080p/4K/8K)
Timeline: {timeline} weeks
Team Size: {teamSize}

Provide:
1. Base Investment (USD)
2. Breakdown: Strategy (%), AI Production (%), QA (%), Delivery (%)
3. SLA Delivery Timeline
4. Recommended Tier (Essential/Professional/Retainer/Enterprise)
5. Risk Factors & Buffer Recommendation`,
    tags: ['cost', 'estimation', 'budget', 'pricing'],
    isFavorite: false,
    createdAt: Date.now(),
    updatedAt: Date.now(),
  },
];

export const useAIStore = create<AIState>()(
  persist(
    (set) => ({
      conversations: [],
      currentConversation: null,
      promptTemplates: defaultTemplates,
      isGenerating: false,
      selectedModel: 'gemini-1.5-flash',
      temperature: 0.7,
      maxTokens: 8192,
      usageStats: { requestsToday: 0, tokensToday: 0, lastReset: Date.now() },
      setConversations: (conversations) => set({ conversations }),
      addConversation: (conversation) => set((state) => ({ conversations: [conversation, ...state.conversations] })),
      updateConversation: (id, data) => set((state) => ({
        conversations: state.conversations.map((c) => (c.id === id ? { ...c, ...data } : c)),
        currentConversation: state.currentConversation?.id === id ? { ...state.currentConversation, ...data } : state.currentConversation,
      })),
      deleteConversation: (id) => set((state) => ({
        conversations: state.conversations.filter((c) => c.id !== id),
        currentConversation: state.currentConversation?.id === id ? null : state.currentConversation,
      })),
      setCurrentConversation: (currentConversation) => set({ currentConversation }),
      addMessage: (message) => set((state) => {
        if (!state.currentConversation) return {};
        const messages = [...state.currentConversation.messages, message];
        let title = state.currentConversation.title;
        if (state.currentConversation.title === 'گفتگوی جدید' && message.role === 'user' && message.content.trim()) {
          const t = message.content.trim();
          title = t.length > 55 ? t.substring(0, 55) + '...' : t;
        }
        const updatedConv = {
          ...state.currentConversation,
          messages,
          title,
          updatedAt: Date.now(),
        };
        const updatedConversations = state.conversations.map((c) =>
          c.id === updatedConv.id ? updatedConv : c
        );
        // If it's not already in conversations list (newly lazily created), prepend it
        const exists = state.conversations.some((c) => c.id === updatedConv.id);
        const finalConversations = exists ? updatedConversations : [updatedConv, ...state.conversations];
        return {
          currentConversation: updatedConv,
          conversations: finalConversations,
        };
      }),
      updateMessage: (messageId, data) => set((state) => {
        if (!state.currentConversation) return {};
        const messages = state.currentConversation.messages.map((m) =>
          m.id === messageId ? { ...m, ...data } : m
        );
        const updatedConv = {
          ...state.currentConversation,
          messages,
          updatedAt: Date.now(),
        };
        return {
          currentConversation: updatedConv,
          conversations: state.conversations.map((c) =>
            c.id === updatedConv.id ? updatedConv : c
          ),
        };
      }),
      setPromptTemplates: (promptTemplates) => set({ promptTemplates }),
      addPromptTemplate: (template) => set((state) => ({ promptTemplates: [template, ...state.promptTemplates] })),
      updatePromptTemplate: (id, data) => set((state) => ({
        promptTemplates: state.promptTemplates.map((t) => (t.id === id ? { ...t, ...data } : t)),
      })),
      deletePromptTemplate: (id) => set((state) => ({
        promptTemplates: state.promptTemplates.filter((t) => t.id !== id),
      })),
      setGenerating: (isGenerating) => set({ isGenerating }),
      setModel: (selectedModel) => set({ selectedModel }),
      setTemperature: (temperature) => set({ temperature }),
      setMaxTokens: (maxTokens) => set({ maxTokens }),
      incrementUsage: (tokens) => set((state) => ({
        usageStats: {
          ...state.usageStats,
          requestsToday: state.usageStats.requestsToday + 1,
          tokensToday: state.usageStats.tokensToday + tokens,
        },
      })),
    }),
    {
      name: 'ai-storage',
    }
  )
);