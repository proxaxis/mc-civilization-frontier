#!/usr/bin/env python3
"""タスクごとのリソース差分フラグメントを本体へ merge する.

各サブタスクは `tools/fragments/task-<N>.json` に以下形式で書く:

{
  "lang_en":   {"item.bcn.foo": "Foo", ...},
  "lang_ja":   {"item.bcn.foo": "フー", ...},
  "block_tags": {"minecraft:mineable/pickaxe": ["bcn:foo"], ...},
  "item_tags":  {"c:ingots/steel": ["bcn:steel_ingot"], ...},
  "processing": {"macerator": [{"in": [["minecraft:iron_ore",1]], "out": ["bcn:iron_dust",2], "ticks":400, "mj_per_tick":4.0}, ...]}
}

merge 先:
- lang_en/lang_ja -> app/src/main/resources/assets/bcn/lang/{en_us,ja_jp}.json (キー上書き追加)
- block_tags      -> app/src/main/resources/data/<ns>/tags/block/<path>.json の values に union
- item_tags       -> app/src/main/resources/data/<ns>/tags/item/<path>.json の values に union
- processing      -> app/src/main/resources/data/bcn/processing/<machine>.json の recipes に append

冪等 (値の重複は追加しない). 実行: python3 tools/merge_fragments.py
"""
import json, os, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "app/src/main/resources")
FRAG_DIR = os.path.join(ROOT, "tools/fragments")


def load(path):
    if not os.path.exists(path):
        return {}
    with open(path) as f:
        return json.load(f)


def save(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        f.write(json.dumps(obj, indent=2, ensure_ascii=False) + "\n")


def merge_lang(lang, frag_map):
    added = 0
    for k, v in frag_map.items():
        if lang.get(k) != v:
            lang[k] = v
            added += 1
    return added


def merge_tag_file(path, ids):
    tag = load(path)
    values = tag.setdefault("values", [])
    existing = set(values)
    added = 0
    for i in ids:
        if i not in existing:
            values.append(i)
            existing.add(i)
            added += 1
    if added:
        save(path, tag)
    return added


def merge_processing(machine, recipes):
    path = os.path.join(RES, "data/bcn/processing", machine + ".json")
    doc = load(path)
    lst = doc.setdefault("recipes", [])
    before = len(lst)
    seen = {json.dumps(r, sort_keys=True, ensure_ascii=False) for r in lst}
    for r in recipes:
        s = json.dumps(r, sort_keys=True, ensure_ascii=False)
        if s not in seen:
            lst.append(r)
            seen.add(s)
    if len(lst) != before:
        save(path, doc)
    return len(lst) - before


def main():
    if not os.path.isdir(FRAG_DIR):
        print("no fragments dir")
        return
    total = 0
    for fn in sorted(os.listdir(FRAG_DIR)):
        if not fn.endswith(".json"):
            continue
        frag = load(os.path.join(FRAG_DIR, fn))
        n = 0
        for lang_key, lang_file in (("lang_en", "en_us"), ("lang_ja", "ja_jp")):
            if frag.get(lang_key):
                path = os.path.join(RES, "assets/bcn/lang", lang_file + ".json")
                lang = load(path)
                n += merge_lang(lang, frag[lang_key])
                save(path, lang)
        for tag_id, ids in frag.get("block_tags", {}).items():
            ns, p = tag_id.split(":", 1)
            n += merge_tag_file(os.path.join(RES, f"data/{ns}/tags/block/{p}.json"), ids)
        for tag_id, ids in frag.get("item_tags", {}).items():
            ns, p = tag_id.split(":", 1)
            n += merge_tag_file(os.path.join(RES, f"data/{ns}/tags/item/{p}.json"), ids)
        for machine, recipes in frag.get("processing", {}).items():
            n += merge_processing(machine, recipes)
        print(f"{fn}: {n} entries merged")
        total += n
    print(f"total: {total}")


if __name__ == "__main__":
    sys.exit(main())
