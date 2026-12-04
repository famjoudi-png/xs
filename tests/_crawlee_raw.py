
import sys, asyncio, logging
from pathlib import Path
_ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(_ROOT))
from crawlee.crawlers import PlaywrightCrawler
from datetime import timedelta

logging.basicConfig(level=logging.INFO)

async def main():
    crawler = PlaywrightCrawler(
        max_requests_per_crawl=1,
        headless=True,
        browser_type="chromium",
        navigation_timeout=timedelta(seconds=40),
        request_handler_timeout=timedelta(seconds=60),
    )
    @crawler.router.default_handler
    async def h(ctx):
        await ctx.page.wait_for_load_state("domcontentloaded")
        html = await ctx.page.content()
        print("HTML_LEN:", len(html))
        print("HAS_RENDERER:", "ytd-video-renderer" in html)
        print("SNIPPET:", html[:300].replace("\n"," "))
        await ctx.push_data({"len": len(html)})
    await crawler.run(["https://www.youtube.com/results?search_query=molana+ghazal"])

asyncio.run(main())
