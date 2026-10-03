/**
 * X Studio — Hubs Hook (Phase 18)
 *
 * Single source of truth for hub data. Uses apiClient (auto-auth).
 */

import { useEffect, useState } from 'react';
import { apiClient } from '@/lib/apiClient';

export function useHubs() {
  const [hubs, setHubs] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setLoading(true);
      setError(null);
      const { data } = await apiClient.getHubs();
      setHubs(Array.isArray(data) ? data : []);
    } catch (err: any) {
      setError(err?.message || 'Failed to load hubs');
      setHubs([]);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  return { hubs, loading, error, refresh: load };
}