import json
import re
import time
import urllib.parse
from collections import deque
from pathlib import Path

import requests

# -------------------- CONFIG --------------------
BASE_DIR = Path("data/raw")
WIKI_DIR = BASE_DIR / "wikipedia"
PAPERS_DIR = BASE_DIR / "papers"
ARCHIVE_DIR = BASE_DIR / "archive"
MANIFEST_DIR = BASE_DIR / "manifests"

for d in (WIKI_DIR, PAPERS_DIR, ARCHIVE_DIR, MANIFEST_DIR):
    d.mkdir(parents=True, exist_ok=True)

TARGETS = {
    "wikipedia": 1_500,
    "papers": 1_500,
    "archive": 1_500,
}

# Set a descriptive User-Agent (Wikipedia & OpenAlex politely require contact info)
USER_AGENT = "PsychMindSearchCorpus/0.1 (mailto:you@example.com)"
SESSION = requests.Session()
SESSION.headers.update({"User-Agent": USER_AGENT})

WIKI_SEED_CATEGORIES = [
    "Category:Psychology",
    "Category:Cognitive science",
    "Category:Philosophy of mind",
    "Category:Psychoanalysis",
    "Category:Psychotherapy",
    "Category:Neuroscience",
    "Category:Behavioral economics",
    "Category:Social psychology",
    "Category:Developmental psychology",
]

OPENALEX_QUERY = (
    "psychology OR cognitive theory OR philosophy of mind OR psychoanalysis "
    "OR consciousness OR behavioral economics OR theory of mind"
)

ARCHIVE_QUERY = (
    'mediatype:texts AND (subject:psychology OR subject:"philosophy of mind" '
    'OR subject:cognition OR subject:psychoanalysis OR subject:consciousness)'
)

DOWNLOAD_PAPER_PDFS = False  # Set True if you also want open-access PDFs where available


# -------------------- HELPERS --------------------
def safe_name(s: str, max_len: int = 120) -> str:
    s = re.sub(r"[^a-zA-Z0-9._-]+", "_", s).strip("_")
    return s[:max_len] or "item"


def load_manifest_ids(path: Path) -> set[str]:
    if not path.exists():
        return set()
    ids = set()
    with path.open("r", encoding="utf-8") as f:
        for line in f:
            try:
                ids.add(str(json.loads(line)["id"]))
            except Exception:
                continue
    return ids


def append_manifest(path: Path, record: dict) -> None:
    with path.open("a", encoding="utf-8") as f:
        f.write(json.dumps(record, ensure_ascii=False) + "\n")


def get_json(url: str, params: dict | None = None, retries: int = 4, timeout: int = 30) -> dict | None:
    for attempt in range(retries):
        try:
            r = SESSION.get(url, params=params, timeout=timeout)
            if r.status_code in (429, 500, 502, 503, 504):
                wait = 2 ** attempt
                time.sleep(wait)
                continue
            r.raise_for_status()
            return r.json()
        except Exception as e:
            if attempt == retries - 1:
                print(f"[WARN] GET failed for {url}: {e}")
                return None
            time.sleep(2 ** attempt)
    return None


def reconstruct_abstract(inv_index: dict | None) -> str:
    if not inv_index:
        return ""
    max_pos = max(pos for positions in inv_index.values() for pos in positions)
    words = [""] * (max_pos + 1)
    for word, positions in inv_index.items():
        for pos in positions:
            words[pos] = word
    return " ".join(w for w in words if w)


# -------------------- 1. WIKIPEDIA --------------------
def fetch_wikipedia(target: int) -> None:
    print(f"\n=== Wikipedia (target: {target}) ===")
    manifest = MANIFEST_DIR / "wikipedia.jsonl"
    done_ids = load_manifest_ids(manifest)
    print(f"Already fetched: {len(done_ids)}")
    if len(done_ids) >= target:
        return

    api_url = "https://en.wikipedia.org/w/api.php"
    seen_cats = set()
    cat_queue = deque(WIKI_SEED_CATEGORIES)
    candidate_titles: deque[str] = deque()
    queued_titles: set[str] = set()

    # Step A: BFS category members to gather titles
    while cat_queue and (len(done_ids) + len(candidate_titles) < target * 1.15):
        cat = cat_queue.popleft()
        if cat in seen_cats:
            continue
        seen_cats.add(cat)

        cmcontinue = None
        while True:
            params = {
                "action": "query",
                "list": "categorymembers",
                "cmtitle": cat,
                "cmtype": "page|subcat",
                "cmlimit": 500,
                "format": "json",
            }
            if cmcontinue:
                params["cmcontinue"] = cmcontinue

            data = get_json(api_url, params=params)
            if not data:
                break

            for member in data.get("query", {}).get("categorymembers", []):
                ns = member.get("ns")
                title = member.get("title", "")
                pageid = str(member.get("pageid", ""))
                if ns == 14 and title not in seen_cats:
                    cat_queue.append(title)
                elif ns == 0 and pageid not in done_ids and title not in queued_titles:
                    queued_titles.add(title)
                    candidate_titles.append(title)

            cmcontinue = data.get("continue", {}).get("cmcontinue")
            if not cmcontinue or (len(done_ids) + len(candidate_titles) >= target * 1.15):
                break
            time.sleep(0.15)

    print(f"Collected {len(candidate_titles)} candidate titles.")

    # Step B: Fetch full plain-text extract per page (exlimit=1 gives complete text)
    while candidate_titles and len(done_ids) < target:
        title = candidate_titles.popleft()
        params = {
            "action": "query",
            "prop": "extracts|info",
            "explaintext": 1,
            "exlimit": 1,
            "inprop": "url",
            "redirects": 1,
            "titles": title,
            "format": "json",
        }
        data = get_json(api_url, params=params)
        if not data:
            continue

        pages = data.get("query", {}).get("pages", {})
        for pageid, page in pages.items():
            if pageid == "-1" or pageid in done_ids:
                continue
            text = page.get("extract", "").strip()
            if len(text) < 200:
                continue

            out_file = WIKI_DIR / f"{pageid}_{safe_name(page.get('title', 'page'))}.json"
            payload = {
                "id": pageid,
                "source": "wikipedia",
                "title": page.get("title", ""),
                "url": page.get("fullurl", f"https://en.wikipedia.org/?curid={pageid}"),
                "text": text,
            }
            out_file.write_text(json.dumps(payload, ensure_ascii=False), encoding="utf-8")
            append_manifest(manifest, {"id": pageid, "title": payload["title"], "file": str(out_file)})
            done_ids.add(pageid)

            if len(done_ids) % 250 == 0:
                print(f"[Wikipedia] {len(done_ids)}/{target}")

        time.sleep(0.1)


# -------------------- 2. RESEARCH PAPERS (OPENALEX) --------------------
def fetch_papers(target: int) -> None:
    print(f"\n=== Research Papers via OpenAlex (target: {target}) ===")
    manifest = MANIFEST_DIR / "papers.jsonl"
    done_ids = load_manifest_ids(manifest)
    print(f"Already fetched: {len(done_ids)}")
    if len(done_ids) >= target:
        return

    api_url = "https://api.openalex.org/works"
    cursor = "*"

    while cursor and len(done_ids) < target:
        params = {
            "search": OPENALEX_QUERY,
            "filter": "has_abstract:true,language:en",
            "per-page": 200,
            "cursor": cursor,
        }
        data = get_json(api_url, params=params)
        if not data:
            break

        results = data.get("results", [])
        if not results:
            break

        for work in results:
            if len(done_ids) >= target:
                break
            wid = work.get("id", "").split("/")[-1]
            if not wid or wid in done_ids:
                continue

            abstract = reconstruct_abstract(work.get("abstract_inverted_index"))
            if not abstract:
                continue

            oa = work.get("open_access") or {}
            pdf_url = oa.get("oa_url")
            payload = {
                "id": wid,
                "source": "openalex",
                "title": work.get("title") or "",
                "year": work.get("publication_year"),
                "doi": work.get("doi"),
                "authors": [
                    a.get("author", {}).get("display_name", "")
                    for a in work.get("authorships", [])
                ],
                "cited_by_count": work.get("cited_by_count", 0),
                "pdf_url": pdf_url,
                "text": abstract,
            }

            out_file = PAPERS_DIR / f"{wid}.json"
            out_file.write_text(json.dumps(payload, ensure_ascii=False), encoding="utf-8")

            if DOWNLOAD_PAPER_PDFS and pdf_url and pdf_url.lower().endswith(".pdf"):
                try:
                    pr = SESSION.get(pdf_url, timeout=25)
                    if pr.ok and b"%PDF" in pr.content[:16]:
                        (PAPERS_DIR / f"{wid}.pdf").write_bytes(pr.content)
                except Exception:
                    pass

            append_manifest(manifest, {"id": wid, "title": payload["title"], "file": str(out_file)})
            done_ids.add(wid)

            if len(done_ids) % 250 == 0:
                print(f"[Papers] {len(done_ids)}/{target}")

        cursor = data.get("meta", {}).get("next_cursor")
        time.sleep(0.2)


# -------------------- 3. INTERNET ARCHIVE --------------------
def pick_archive_text_file(files: list[dict]) -> str | None:
    names = [f.get("name", "") for f in files if f.get("name")]
    # Prefer OCR _djvu.txt, then any .txt
    for n in names:
        if n.endswith("_djvu.txt"):
            return n
    for n in names:
        if n.lower().endswith(".txt"):
            return n
    return None


def fetch_archive(target: int) -> None:
    print(f"\n=== Internet Archive (target: {target}) ===")
    manifest = MANIFEST_DIR / "archive.jsonl"
    done_ids = load_manifest_ids(manifest)
    print(f"Already fetched: {len(done_ids)}")
    if len(done_ids) >= target:
        return

    scrape_url = "https://archive.org/services/search/v1/scrape"
    cursor = None

    while len(done_ids) < target:
        params = {
            "q": ARCHIVE_QUERY,
            "fields": "identifier,title,year,creator",
            "count": 200,
        }
        if cursor:
            params["cursor"] = cursor

        data = get_json(scrape_url, params=params)
        if not data:
            break

        items = data.get("items", [])
        if not items:
            break

        for doc in items:
            if len(done_ids) >= target:
                break
            ident = doc.get("identifier")
            if not ident or ident in done_ids:
                continue

            meta = get_json(f"https://archive.org/metadata/{ident}")
            if not meta:
                continue

            chosen_file = pick_archive_text_file(meta.get("files", []))
            if not chosen_file:
                continue

            dl_url = (
                f"https://archive.org/download/{ident}/"
                f"{urllib.parse.quote(chosen_file)}"
            )
            try:
                r = SESSION.get(dl_url, timeout=45)
                if not r.ok or len(r.content) < 500:
                    continue
                txt_path = ARCHIVE_DIR / f"{safe_name(ident)}.txt"
                txt_path.write_bytes(r.content)

                meta_path = ARCHIVE_DIR / f"{safe_name(ident)}.meta.json"
                meta_path.write_text(
                    json.dumps(
                        {
                            "id": ident,
                            "source": "internet_archive",
                            "title": doc.get("title", ""),
                            "year": doc.get("year"),
                            "creator": doc.get("creator"),
                            "filename": chosen_file,
                            "url": f"https://archive.org/details/{ident}",
                        },
                        ensure_ascii=False,
                    ),
                    encoding="utf-8",
                )
                append_manifest(manifest, {"id": ident, "file": str(txt_path)})
                done_ids.add(ident)

                if len(done_ids) % 100 == 0:
                    print(f"[Archive] {len(done_ids)}/{target}")
            except Exception:
                pass

            time.sleep(0.25)

        cursor = data.get("cursor")
        if not cursor:
            break


if __name__ == "__main__":
    fetch_wikipedia(TARGETS["wikipedia"])
    fetch_papers(TARGETS["papers"])
    fetch_archive(TARGETS["archive"])
    print("\nDone.")
