"""Asks recall questions from the lessons, design pages and open-source studies. Missed and longest-unseen questions come first.

python quiz.py        five questions
python quiz.py 10     ten questions
python quiz.py --list all questions, no answers
"""
import json, re, sys, time
from pathlib import Path

ROOT = Path(__file__).parent
PROGRESS = ROOT / "private" / "quiz-progress.json"   # stays on this machine

def questions():
    for f in sorted([*(ROOT / "lessons").glob("*.md"), *(ROOT / "open-source").glob("*.md"), *(ROOT / "design").glob("*.md")]):
        text = f.read_text(encoding="utf-8")
        for q, a in re.findall(r"\*\*Q:\*\* (.+)\n\*\*A:\*\* (.+)", text):
            yield f.stem, q, a

def main():
    items = list(questions())
    if "--list" in sys.argv:
        for lesson, q, _ in items:
            print(f"{lesson}: {q}")
        print(f"\n{len(items)} questions")
        return
    count = int(sys.argv[1]) if len(sys.argv) > 1 else 5
    seen = json.loads(PROGRESS.read_text(encoding="utf-8")) if PROGRESS.exists() else {}
    # missed first, then never seen, then the ones answered longest ago
    def order(item):
        p = seen.get(item[1])
        return (1, 0) if p is None else (0 if not p["ok"] else 2, p["at"])
    for lesson, q, a in sorted(items, key=order)[:count]:
        print(f"\n[{lesson}]\n{q}")
        input("  Say your answer, then press Enter... ")
        print(f"  {a}")
        ok = input("  Did you have it? (y/n) ").strip().lower().startswith("y")
        seen[q] = {"ok": ok, "at": time.time()}
        PROGRESS.parent.mkdir(exist_ok=True)
        PROGRESS.write_text(json.dumps(seen, indent=1), encoding="utf-8")

if __name__ == "__main__":
    try:
        main()
    except (KeyboardInterrupt, EOFError):
        print("\nStopped. Progress is saved.")
