
import asyncio, re, json
from playwright.async_api import async_playwright

async def main():
    async with async_playwright() as p:
        b = await p.chromium.launch(headless=True)
        pg = await b.new_page()
        await pg.goto("https://www.youtube.com/results?search_query=molana+ghazal", timeout=60000, wait_until="domcontentloaded")
        await pg.wait_for_timeout(5000)
        html = await pg.content()
        print("LEN:", len(html))
        print("RENDERER:", "ytd-video-renderer" in html)
        vids = re.findall(r'"videoId":"([A-Za-z0-9_-]{11})"', html)
        print("VIDS:", list(dict.fromkeys(vids))[:6])
        titles = re.findall(r'"title":\{"runs":\[\{"text":"([^"]{5,90})"', html)
        print("TITLES:", titles[:6])
        ch = re.findall(r'"ownerText":\{"runs":\[\{"text":"([^"]+)"', html)
        print("CHANNELS:", ch[:4])
        views = re.findall(r'"viewCountText":\{"simpleText":"([^"]+)"', html)
        print("VIEWS:", views[:6])
        lens = re.findall(r'"lengthText":\{"accessibility":\{"accessibilityData":\{"label":"([^"]+)"', html)
        print("LENGTHS:", lens[:6])
        await b.close()

asyncio.run(main())
