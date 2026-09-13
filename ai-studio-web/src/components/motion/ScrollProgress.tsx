'use client';

/**
 * ScrollProgress — slim gradient progress bar pinned to the top edge.
 * Zero-dependency scroll indicator matching the X Studio brand gradient.
 */
import { useEffect, useState } from 'react';

export function ScrollProgress() {
  const [p, setP] = useState(0);

  useEffect(() => {
    const on = () => {
      const h = document.documentElement;
      const max = h.scrollHeight - h.clientHeight;
      setP(max > 0 ? (h.scrollTop / max) * 100 : 0);
    };
    on();
    window.addEventListener('scroll', on, { passive: true });
    window.addEventListener('resize', on);
    return () => {
      window.removeEventListener('scroll', on);
      window.removeEventListener('resize', on);
    };
  }, []);

  return (
    <div className="pointer-events-none fixed inset-x-0 top-0 z-[60] h-0.5" aria-hidden>
      <div
        className="h-full bg-gradient-to-r from-turquoise via-purple to-orange shadow-[0_0_10px_rgba(45,212,191,0.6)] transition-[width] duration-150 ease-out"
        style={{ width: `${p}%` }}
      />
    </div>
  );
}