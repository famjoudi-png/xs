/**
 * X Studio — Leads Hook (Phase 18)
 *
 * Single source of truth for lead data. Uses apiClient (auto-auth).
 * Replaces: raw fetch('/api/leads') in crm/page.tsx.
 */

import { useEffect, useState } from 'react';
import { apiClient } from '@/lib/apiClient';

interface Lead {
  id?: string;
  code?: string;
  clientName?: string;
  contactPerson?: string;
  serviceType?: string;
  brief?: string;
  status?: string;
  phase?: string;
  createdAt?: string;
}

export function useLeads() {
  const [leads, setLeads] = useState<Lead[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setLoading(true);
      setError(null);
      const { data } = await apiClient.getLeads();
      setLeads(Array.isArray(data) ? data : []);
    } catch (err: any) {
      setError(err?.message || 'Failed to load leads');
      setLeads([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  const createLead = async (data: Parameters<typeof apiClient.createLead>[0]) => {
    const result = await apiClient.createLead(data);
    await load();
    return result;
  };

  return { leads, loading, error, createLead, refresh: load };
}