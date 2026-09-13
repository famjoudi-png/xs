'use client';

import { DashboardLayout } from '@/components/layout/DashboardLayout';
import { ChatScreen } from '@/components/ai/ChatScreen';

export default function ChatPage() {
  return (
    <DashboardLayout>
      <ChatScreen />
    </DashboardLayout>
  );
}