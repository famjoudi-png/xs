import LangDirection from '@/components/layout/LangDirection';
import type { Metadata, Viewport } from 'next';
import './globals.css';
import { NavigationBridge } from '@/components/layout/NavigationBridge';
import { AuthStateBridge } from '@/components/layout/AuthStateBridge';

export const metadata: Metadata = {
  title: {
    default: 'X Studio | Universal Content OS & Ecosystem',
    template: '%s | X Studio',
  },
  description: 'پلتفرم جامع مدیریت پروژه، تولید محتوا با هوش مصنوعی، و اکوسیستم برندینگ برای استودیوهای خلاق | Universal Content OS, AI-powered content production and branding ecosystem for creative studios',
  keywords: ['X Studio', 'ایکس استودیو', 'AI Studio', 'Content Management', 'مدیریت محتوا', 'Project Management', 'Brand Strategy', 'Generative AI', 'Universal Content OS'],
  authors: [{ name: 'X Studio' }],
  creator: 'X Studio',
  publisher: 'X Studio',
  robots: 'index, follow',
  metadataBase: new URL('https://joudipeyman-cmd.github.io'),
  openGraph: {
    type: 'website',
    locale: 'fa_IR',
    url: 'https://joudipeyman-cmd.github.io',
    siteName: 'X Studio',
    title: 'X Studio | Universal Content OS',
    description: 'پلتفرم جامع مدیریت پروژه و تولید محتوا با هوش مصنوعی',
    images: [{ url: '/og-image.png', width: 1200, height: 630, alt: 'X Studio' }],
  },
  twitter: {
    card: 'summary_large_image',
    title: 'X Studio',
    description: 'Universal Content OS & Ecosystem',
    images: ['/og-image.png'],
  },
  verification: {
    google: 'google-site-verification-code',
  },
};

export const viewport: Viewport = {
  themeColor: '#0B0F19',
  width: 'device-width',
  initialScale: 1,
  maximumScale: 5,
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fa" dir="rtl" className="h-full antialiased">
      <head>
        <link rel="preconnect" href="https://fonts.googleapis.com" />
        <link rel="preconnect" href="https://fonts.gstatic.com" crossOrigin="anonymous" />
        <link rel="dns-prefetch" href="https://firebase.googleapis.com" />
      </head>
      <body className="min-h-full flex flex-col bg-midnight text-text-primary">
      <LangDirection />
        <NavigationBridge />
        <AuthStateBridge />
        {children}
      </body>
    </html>
  );
}