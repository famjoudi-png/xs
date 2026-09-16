/**
 * X Studio — Analytics & Telemetry Foundation Service (Phase 13.1)
 *
 * Operational telemetry, AI request volume, tool usage frequency,
 * and system performance metrics.
 */

export interface AnalyticsEvent {
  id: string;
  timestamp: string;
  eventType: string;
  payload?: Record<string, unknown>;
}

export interface MetricEntry {
  name: string;
  value: number;
  timestamp: string;
  tags?: Record<string, string>;
}

export interface AnalyticsSummary {
  totalEventsCount: number;
  aiRequestsCount: number;
  toolExecutionsCount: number;
  ragRetrievalsCount: number;
  errorRatePercentage: number;
  recentEvents: AnalyticsEvent[];
}

let eventsList: AnalyticsEvent[] = [];
let metricsList: MetricEntry[] = [];

/**
 * Track an operational telemetry event.
 */
export function trackAnalyticsEvent(
  eventType: string,
  payload?: Record<string, unknown>,
): AnalyticsEvent {
  const event: AnalyticsEvent = {
    id: `evt-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`,
    timestamp: new Date().toISOString(),
    eventType,
    payload: payload || {},
  };

  eventsList.unshift(event);
  if (eventsList.length > 500) eventsList.pop();

  return event;
}

/**
 * Track a numerical metric (e.g. latency, token count, score).
 */
export function trackMetric(
  name: string,
  value: number,
  tags?: Record<string, string>,
): MetricEntry {
  const entry: MetricEntry = {
    name,
    value,
    timestamp: new Date().toISOString(),
    tags,
  };

  metricsList.unshift(entry);
  if (metricsList.length > 500) metricsList.pop();

  return entry;
}

/**
 * Returns aggregated telemetry summary.
 */
export function getAnalyticsSummary(): AnalyticsSummary {
  const total = eventsList.length;
  const aiReqs = eventsList.filter((e) => e.eventType.startsWith('ai_') || e.eventType === 'orchestration').length;
  const toolExecs = eventsList.filter((e) => e.eventType.startsWith('tool_')).length;
  const ragCount = eventsList.filter((e) => e.eventType.startsWith('rag_')).length;
  const errors = eventsList.filter((e) => e.eventType.endsWith('_error') || e.eventType === 'error').length;

  const errPct = total > 0 ? (errors / total) * 100 : 0;

  return {
    totalEventsCount: total,
    aiRequestsCount: aiReqs,
    toolExecutionsCount: toolExecs,
    ragRetrievalsCount: ragCount,
    errorRatePercentage: Math.round(errPct * 100) / 100,
    recentEvents: eventsList.slice(0, 20),
  };
}

/**
 * Resets state for testing.
 */
export function clearAnalyticsForTesting(): void {
  eventsList = [];
  metricsList = [];
}
