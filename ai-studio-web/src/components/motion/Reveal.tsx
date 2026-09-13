'use client';

/**
 * Reveal — zero-dependency scroll-reveal animation wrapper.
 * Uses IntersectionObserver (no framer-motion needed). Respects
 * prefers-reduced-motion. Fades + slides content in when visible.
 */
import { useEffect, useRef, useState } from 'react';

interface RevealProps {
  children: React.ReactNode;
  /** Stagger delay in ms */
  delay?: number;
  /** Initial vertical offset in px */
  y?: number;
  /** Initial horizontal offset in px (negative = from left) */
  x?: number;
  className?: string;
}

export function Reveal({ children, delay = 0, y = 24, x = 0, className = '' }: RevealProps) {
  const ref = useRef<HTMLDivElement>(null);
  const [shown, setShown] = useState(false);

  useEffect(() => {
    const el = ref.current;
    if (!el) return;
    if (window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
      setShown(true);
      return;
    }
    const io = new IntersectionObserver(
      (entries) => {
        if (entries[0].isIntersecting) {
          setShown(true);
          io.disconnect();
        }
      },
      { threshold: 0.1, rootMargin: '0px 0px -6% 0px' }
    );
    io.observe(el);
    return () => io.disconnect();
  }, []);

  const hidden = `translate(${x}px, ${y}px)`;
  return (
    <div
      ref={ref}
      style={{
        transitionDelay: `${delay}ms`,
        transform: shown ? 'translate(0, 0)' : hidden,
      }}
      className={`transition-all duration-700 ease-out will-change-transform ${
        shown ? 'opacity-100' : 'opacity-0'
      } ${className}`}
    >
      {children}
    </div>
  );
}