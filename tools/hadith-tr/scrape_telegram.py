#!/usr/bin/env python3
"""Telegram kanalının açıq veb önizləməsini (t.me/s/<kanal>) JSON-a çəkir.

İstifadə: python3 -I tools/hadith-tr/scrape_telegram.py muminlerinyolu tools/hadith-tr/out/muminlerinyolu.json
Kanal sahibinin icazəsi ilə. Yalnız mətn və media növü gəlir, fayllar endirilmir.
"""
import html, json, sys, time, urllib.request
from html.parser import HTMLParser

UA = "Mozilla/5.0 (Macintosh) AppleWebKit/537.36"


class Page(HTMLParser):
    def __init__(self):
        super().__init__(convert_charrefs=True)
        self.posts, self.cur = [], None
        self.text_depth = 0   # mesaj mətni div-inin içindəyik
        self.div_depth = 0

    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        cls = a.get("class", "") or ""
        if tag == "div":
            self.div_depth += 1
            if "tgme_widget_message " in cls + " " and a.get("data-post"):
                self.cur = {"id": int(a["data-post"].rsplit("/", 1)[1]), "date": None,
                            "text": "", "media": [], "forwarded_from": None}
                self.posts.append(self.cur)
            elif self.cur is not None and "tgme_widget_message_text" in cls and not self.text_depth:
                self.text_depth = self.div_depth
                if self.cur["text"]:
                    self.cur["text"] += "\n\n"
            elif self.cur is not None and "tgme_widget_message_document" in cls:
                self.cur["media"].append("document")
        if self.cur is None:
            return
        if tag == "br" and self.text_depth:
            self.cur["text"] += "\n"
        elif tag == "time" and a.get("datetime") and not self.cur["date"]:
            self.cur["date"] = a["datetime"]
        elif tag == "a" and "tgme_widget_message_photo_wrap" in cls:
            self.cur["media"].append("photo")
        elif tag in ("video",) or (tag == "a" and "tgme_widget_message_video_player" in cls):
            if "video" not in self.cur["media"]:
                self.cur["media"].append("video")
        elif tag == "audio" or "tgme_widget_message_voice" in cls:
            self.cur["media"].append("audio")
        elif tag == "a" and "tgme_widget_message_forwarded_from_name" in cls:
            self.cur["forwarded_from"] = a.get("href")

    def handle_endtag(self, tag):
        if tag == "div":
            if self.text_depth == self.div_depth:
                self.text_depth = 0
            self.div_depth -= 1

    def handle_data(self, data):
        if self.text_depth and self.cur is not None:
            self.cur["text"] += data


def fetch(channel, before=None):
    url = f"https://t.me/s/{channel}" + (f"?before={before}" if before else "")
    for attempt in range(4):
        try:
            req = urllib.request.Request(url, headers={"User-Agent": UA})
            with urllib.request.urlopen(req, timeout=30) as r:
                return r.read().decode("utf-8")
        except Exception as e:
            print(f"  xəta ({e}), yenidən {attempt + 1}", file=sys.stderr)
            time.sleep(5 * (attempt + 1))
    raise SystemExit(f"alınmadı: {url}")


def main(channel, out):
    seen, before = {}, None
    while True:
        p = Page()
        p.feed(fetch(channel, before))
        new = [x for x in p.posts if x["id"] not in seen]
        if not new:
            break
        for x in new:
            x["text"] = x["text"].strip()
            seen[x["id"]] = x
        before = min(x["id"] for x in new)
        print(f"{len(seen)} yazı, ən köhnə id {before}", file=sys.stderr)
        if before <= 1:
            break
        time.sleep(1.2)
    posts = sorted(seen.values(), key=lambda x: x["id"])
    with open(out, "w", encoding="utf-8") as f:
        json.dump({"channel": channel, "count": len(posts), "posts": posts}, f, ensure_ascii=False, indent=1)
    print(f"yazıldı: {out} ({len(posts)} yazı)", file=sys.stderr)


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
