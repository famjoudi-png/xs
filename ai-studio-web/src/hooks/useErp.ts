/**
 * X Studio — ERP Hook (Phase 18)
 *
 * Single source of truth for ERP & financials. Uses apiClient (auto-auth).
 */

import { useEffect, useState } from 'react';
import { apiClient } from '@/lib/apiClient';

export function useErp() {
  const [finance, setFinance] = useState<any>(null);
  const [okrs, setOkrs] = useState<any[]>([]);
  const [nexus, setNexus] = useState<any[]>([]);
  const [team, setTeam] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setLoading(true);
      setError(null);
      const [f, o, n, t] = await Promise.all([
        apiClient.getERPFinance(),
        apiClient.getERPOkrs(),
        apiClient.getNexusPartners(),
        apiClient.getTeam(),
      ]);
      setFinance(f.data);
      setOkrs(Array.isArray(o.data) ? o.data : []);
      setNexus(Array.isArray(n.data) ? n.data : []);
      setTeam(Array.isArray(t.data) ? t.data : []);
    } catch (err: any) {
      setError(err?.message || 'Failed to load ERP data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  return { finance, okrs, nexus, team, loading, error, refresh: load };
}