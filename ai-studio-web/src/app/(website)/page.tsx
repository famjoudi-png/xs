'use client';

import { WebsiteLayout } from '@/components/layout/WebsiteLayout';
import { Reveal } from '@/components/motion/Reveal';
import { HeroSection } from '@/components/website/HeroSection';
import { HubsGrid } from '@/components/website/HubsGrid';
import { PipelineInfographic } from '@/components/website/PipelineInfographic';
import { EcosystemLayers } from '@/components/website/EcosystemLayers';
import { NexusTeaser } from '@/components/website/NexusTeaser';
import { PortfolioTeaser } from '@/components/website/PortfolioTeaser';
import { AcademyTeaser } from '@/components/website/AcademyTeaser';
import { StoreTeaser } from '@/components/website/StoreTeaser';
import { VentureTeaser } from '@/components/website/VentureTeaser';
import { ClientsTeaser } from '@/components/website/ClientsTeaser';
import { NetworkTeaser } from '@/components/website/NetworkTeaser';
import { FAQSection } from '@/components/website/FAQSection';
import { ContactTeaser } from '@/components/website/ContactTeaser';
import { SocialChannels } from '@/components/website/SocialChannels';

export default function OverviewPage() {
  return (
    <WebsiteLayout>
      <div className="space-y-20 pb-20">
        <Reveal>
          <HeroSection />
        </Reveal>
        <Reveal delay={60}>
          <HubsGrid />
        </Reveal>
        <Reveal delay={0}>
          <PipelineInfographic />
        </Reveal>
        <Reveal>
          <EcosystemLayers />
        </Reveal>
        <Reveal>
          <NexusTeaser />
        </Reveal>
        <Reveal>
          <PortfolioTeaser />
        </Reveal>
        <Reveal>
          <AcademyTeaser />
        </Reveal>
        <Reveal>
          <StoreTeaser />
        </Reveal>
        <Reveal>
          <VentureTeaser />
        </Reveal>
        <Reveal>
          <ClientsTeaser />
        </Reveal>
        <Reveal>
          <NetworkTeaser />
        </Reveal>
        <Reveal>
          <FAQSection />
        </Reveal>
        <Reveal>
          <ContactTeaser />
        </Reveal>
        <Reveal>
          <SocialChannels />
        </Reveal>
      </div>
    </WebsiteLayout>
  );
}
