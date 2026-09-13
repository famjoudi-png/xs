import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { Screen, StudioHub, ThemeMode } from '@/types';
import { WEBSITE_SECTIONS } from '@/types';

interface AppRouter {
  push: (href: string) => void;
}

let _router: AppRouter | null = null;
export function setNavigationRouter(r: AppRouter) {
  _router = r;
}

const SCREEN_ROUTES: Record<string, string> = {
  HOME: '/dashboard',
  MAIN_WEBSITE: '/',
  AI_REMIXER: '/remixer',
  CHAT: '/chat',
  PROFILE: '/dashboard/profile',
  PHASE0: '/dashboard/phase0',
  ERP: '/dashboard/erp',
  PROJECTS: '/dashboard/projects',
  ROOM_PROJECTS: '/dashboard/projects',
  PROJECT_EDITOR: '/dashboard/projects',
};

function resolveRoute(id: string): string | undefined {
  if (SCREEN_ROUTES[id]) return SCREEN_ROUTES[id];
  const section = WEBSITE_SECTIONS.find((s) => s.id === id);
  return section?.route;
}

export type WebsiteSectionId = string;

interface NavigationState {
  currentScreen: Screen;
  currentWebsiteSection: WebsiteSectionId;
  selectedHub: StudioHub | null;
  selectedProjectId: string | null;
  sidebarOpen: boolean;
  sidebarCollapsed: boolean;
  themeMode: ThemeMode;
  isPersian: boolean;
  setCurrentScreen: (screen: Screen) => void;
  setCurrentWebsiteSection: (section: WebsiteSectionId) => void;
  setSelectedHub: (hub: StudioHub | null) => void;
  setSelectedProjectId: (id: string | null) => void;
  toggleSidebar: () => void;
  setSidebarOpen: (open: boolean) => void;
  toggleSidebarCollapsed: () => void;
  setSidebarCollapsed: (collapsed: boolean) => void;
  setThemeMode: (mode: ThemeMode) => void;
  setLanguagePersian: (value: boolean) => void;
  navigateTo: (screen: string) => void;
  navigateToWebsiteSection: (sectionId: WebsiteSectionId, hub?: StudioHub | null) => void;
  reset: () => void;
}

const initialState = {
  currentScreen: 'HOME' as Screen,
  currentWebsiteSection: 'OVERVIEW',
  selectedHub: null,
  selectedProjectId: null,
  sidebarOpen: false,
  sidebarCollapsed: false,
  themeMode: 'DARK' as ThemeMode,
  isPersian: true,
};

export const useNavigationStore = create<NavigationState>()(
  persist(
    (set) => ({
      ...initialState,
      setCurrentScreen: (currentScreen) => set({ currentScreen }),
      setCurrentWebsiteSection: (currentWebsiteSection) => set({ currentWebsiteSection }),
      setSelectedHub: (selectedHub) => set({ selectedHub }),
      setSelectedProjectId: (selectedProjectId) => set({ selectedProjectId }),
      toggleSidebar: () => set((state) => ({ sidebarOpen: !state.sidebarOpen })),
      setSidebarOpen: (sidebarOpen) => set({ sidebarOpen }),
      toggleSidebarCollapsed: () => set((state) => ({ sidebarCollapsed: !state.sidebarCollapsed })),
      setSidebarCollapsed: (sidebarCollapsed) => set({ sidebarCollapsed }),
      setThemeMode: (themeMode) => set({ themeMode }),
      setLanguagePersian: (isPersian) => set({ isPersian }),
      navigateTo: (screen) => {
        const route = resolveRoute(screen);
        set({ currentScreen: screen as Screen });
        if (route && _router) _router.push(route);
      },
      navigateToWebsiteSection: (sectionId, hub = null) => {
        const section = WEBSITE_SECTIONS.find((s) => s.id === sectionId);
        set({ currentWebsiteSection: sectionId, selectedHub: hub });
        if (section && _router) _router.push(section.route);
      },
      reset: () => set(initialState),
    }),
    {
      name: 'navigation-storage',
    }
  )
);
