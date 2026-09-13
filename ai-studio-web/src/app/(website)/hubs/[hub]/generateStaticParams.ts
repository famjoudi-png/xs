import { STUDIO_HUB_LABELS, type StudioHub } from '@/types';

export async function generateStaticParams() {
  return Object.keys(STUDIO_HUB_LABELS).map((hub) => ({
    hub: hub as StudioHub,
  }));
}