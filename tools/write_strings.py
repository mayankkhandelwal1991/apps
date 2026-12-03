#!/usr/bin/env python3
"""Writes res/values/strings.xml and res/values-hi/strings.xml from one table.

    from write_strings import write
    write(app_dir, {"key": ("English", "हिंदी"), ...}, plurals={"key": (("one en", "other en"), ("one hi", "other hi"))})
"""
import pathlib


def _esc(v: str) -> str:
    return v.replace("&", "&amp;").replace("<", "&lt;").replace("'", "\\'").replace('"', '\\"')


def write(app_dir, strings: dict, plurals=None):
    plurals = plurals or {}
    for i, folder in ((0, "values"), (1, "values-hi")):
        out = ['<?xml version="1.0" encoding="utf-8"?>', "<!-- Generated from strings.py; edit there. Shared texts: strings_common.xml -->", "<resources>"]
        for k, v in strings.items():
            if k == "app_name":
                if i == 0: out.append(f'    <string name="app_name" translatable="false">{_esc(v[0])}</string>')
                continue
            extra = ""
            out.append(f'    <string name="{k}"{extra}>{_esc(v[i])}</string>')
        for k, v in plurals.items():
            one, other = v[i]
            out.append(f'    <plurals name="{k}">\n        <item quantity="one">{_esc(one)}</item>\n        <item quantity="other">{_esc(other)}</item>\n    </plurals>')
        out.append("</resources>\n")
        p = pathlib.Path(app_dir) / "app/src/main/res" / folder / "strings.xml"
        p.parent.mkdir(parents=True, exist_ok=True)
        p.write_text("\n".join(out), encoding="utf-8")
