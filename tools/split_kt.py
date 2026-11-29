#!/usr/bin/env python3
"""Split a large Kotlin file: keep non-private top-level declarations in place and move
private top-level helpers into <Base>Parts<N>.kt siblings (same package, made internal).

Top-level declarations are detected as non-indented lines (the codebase is consistently
formatted). Preceding non-indented comments/annotations stick to the next declaration.
Private names that would collide with another top-level name in the same package stay put.
"""
import os
import re
import sys

MAX_CHUNK = int(os.environ.get("MAX_CHUNK", "550"))


def parse(path):
    lines = open(path, encoding="utf-8").read().split("\n")
    i = 0
    header = []
    while i < len(lines) and (lines[i].startswith(("package ", "import ", "@file:")) or lines[i].strip() == ""):
        header.append(lines[i])
        i += 1
    decls, cur = [], []
    pending = []  # comment/annotation lines waiting for a declaration
    depth_open = False
    for line in lines[i:]:
        col0 = bool(line) and not line[0].isspace()
        if col0 and not depth_open and line[0] not in "})]":
            if line.startswith(("//", "/*", " *", "*", "@")) and not re.match(r"@\w+\s+(private|internal|public|fun|val|class)", line):
                if cur:
                    decls.append(cur)
                    cur = []
                pending.append(line)
                if line.startswith("/*") and "*/" not in line:
                    depth_open = "comment"
                continue
            if cur:
                decls.append(cur)
            cur = pending + [line]
            pending = []
            continue
        if depth_open == "comment":
            pending.append(line)
            if "*/" in line:
                depth_open = False
            continue
        if pending and line.strip() == "":
            pending.append(line)
            continue
        cur.append(line)
    if cur:
        decls.append(cur)
    if pending:
        decls.append(pending)
    return header, decls


NAME_RE = re.compile(r"^(?:@\w+(?:\([^)]*\))?\s+)*(private|internal|public)?\s*(?:inline\s+|data\s+|enum\s+|sealed\s+|const\s+|abstract\s+|open\s+)*(fun|val|var|class|object|interface|typealias)\s+(?:<[^>]+>\s*)?(?:[\w.]+\.)?(\w+)")


def decl_info(d):
    for line in d:
        if line and not line[0].isspace() and not line.startswith(("//", "/*", " *", "*")):
            stripped = re.sub(r"^(@\w+(\([^)]*\))?\s*)+", "", line)
            if not stripped:
                continue
            m = NAME_RE.match(stripped)
            if m:
                return m.group(1) or "public", m.group(3)
            return "public", None
    return "public", None


def package_names(pkg_dir, exclude):
    names = {}
    for f in os.listdir(pkg_dir):
        p = os.path.join(pkg_dir, f)
        if f.endswith(".kt") and p != exclude:
            _, ds = parse(p)
            for d in ds:
                vis, n = decl_info(d)
                if n:
                    names.setdefault(n, []).append(f)
    return names


def main(path):
    header, decls = parse(path)
    base = os.path.splitext(os.path.basename(path))[0]
    others = package_names(os.path.dirname(path), path)
    pinned, movable = [], []
    for d in decls:
        vis, n = decl_info(d)
        (pinned if (vis == "private" and (not n or n in others)) else movable).append(d)
    # Sequential chunks keep related declarations together.
    chunks, cur, size = [], [], 0
    for d in movable:
        if cur and size + len(d) > MAX_CHUNK:
            chunks.append(cur); cur, size = [], 0
        cur.append(d); size += len(d)
    if cur:
        chunks.append(cur)
    if len(chunks) <= 1:
        print(f"{path}: small enough"); return
    chunks[0] = pinned + chunks[0]

    def make_internal(d):
        out, done = [], False
        for line in d:
            if not done and line and not line[0].isspace() and re.match(r"^(@\w+(\([^)]*\))?\s+)*private\b", line):
                vis, n = decl_info(d)
                if n and n not in others:
                    line = re.sub(r"\bprivate\b", "internal", line, count=1)
                done = True
            out.append(line)
        return out

    hdr = "\n".join(header).rstrip() + "\n\n"
    for idx, ch in enumerate(chunks):
        name = f"{base}.kt" if idx == 0 else f"{base}Part{idx + 1}.kt"
        body = "\n".join("\n".join(make_internal(d)).rstrip() + "\n" for d in ch)
        note = "" if idx == 0 else f"// Part {idx + 1} of {base}.kt, split to keep files reviewable.\n\n"
        open(os.path.join(os.path.dirname(path), name), "w", encoding="utf-8").write(hdr + note + body)
    print(f"{path}: split into {len(chunks)} files")


if __name__ == "__main__":
    for p in map(os.path.abspath, sys.argv[1:]):
        main(p)
