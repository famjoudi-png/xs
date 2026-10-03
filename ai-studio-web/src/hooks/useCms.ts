/**
 * X Studio — CMS Hook (Phase 18)
 *
 * Single source of truth for CMS schemas & records. Uses apiClient (auto-auth).
 */

import { useEffect, useState } from 'react';
import { apiClient } from '@/lib/apiClient';

export function useCms() {
  const [schemas, setSchemas] = useState<any[]>([]);
  const [records, setRecords] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const load = async () => {
    try {
      setLoading(true);
      setError(null);
      const [s, r] = await Promise.all([
        apiClient.getCmsSchemas(),
        apiClient.getCmsRecords(),
      ]);
      setSchemas(Array.isArray(s.data) ? s.data : []);
      setRecords(Array.isArray(r.data) ? r.data : []);
    } catch (err: any) {
      setError(err?.message || 'Failed to load CMS data');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { void load(); }, []);

  return { schemas, records, loading, error, refresh: load };
}