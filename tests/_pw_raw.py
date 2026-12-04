
import asyncio
from playwright.async_api import async_playwright

async def main():
    async with async_playwright() as p:
        b = await p.chromium.launch(headless=True)
        pg = await b.new_page()
        try:
            resp = await pg.goto("https://www.youtube.com/results?search_query=molana+ghazal", timeout=45000)
            print("STATUS:", resp.status if resp else None)
            html = await pg.content()
            print("LEN:", len(html))
            print("RENDERER:", "ytd-video-renderer" in html)
        except Exception as e:
            print("ERR:", type(e).__name__, str(e)[:600])
        await b.close()

asyncio.run(main())
