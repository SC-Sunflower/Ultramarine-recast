"""Language and Patchouli resources shipped by every independent Fabric port."""
from __future__ import annotations

import json
import re
import unittest
from collections import Counter
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
VERSIONS = sorted(
    (path for path in (ROOT / "versions").iterdir() if path.is_dir()),
    key=lambda path: tuple(map(int, path.name.split("."))),
)
LOCALES = (
    "en_us",
    "zh_cn",
    "ja_jp",
    "ko_kr",
    "zh_tw",
    "de_de",
    "es_es",
    "pt_br",
    "ru_ru",
    "it_it",
    "sv_se",
    "ar_sa",
    "fr_fr",
)
LANGUAGE = Path("src/main/resources/assets/ultramarine/lang")
PATCHOULI = Path(
    "src/main/resources/assets/ultramarine/patchouli_books/tiangong_kaiwu"
)
FORMAT_SPECIFIER = re.compile(r"%[0-9]*(?:\$)?[sd]")
PATCHOULI_MARKUP = re.compile(r"\$\((?:item|thing|br2?|bold|n)\)")
PATCHOULI_TEXT_FIELDS = {"name", "description", "title", "text"}


def read_json(path: Path):
    def reject_duplicate_keys(pairs):
        result = {}
        for key, value in pairs:
            if key in result:
                raise ValueError(f"duplicate JSON key {key!r} in {path}")
            result[key] = value
        return result

    return json.loads(
        path.read_text(encoding="utf-8"), object_pairs_hook=reject_duplicate_keys
    )


def walk_string_pairs(reference, localized, path, field=None, alternate=None):
    if type(reference) is not type(localized):
        raise AssertionError(f"{path}: JSON value type changed")
    if isinstance(reference, dict):
        if list(reference) != list(localized):
            raise AssertionError(f"{path}: JSON object keys or order changed")
        for key in reference:
            yield from walk_string_pairs(
                reference[key],
                localized[key],
                f"{path}.{key}",
                key,
                alternate[key],
            )
    elif isinstance(reference, list):
        if len(reference) != len(localized):
            raise AssertionError(f"{path}: JSON list length changed")
        for index, (source_item, translated_item) in enumerate(zip(reference, localized)):
            yield from walk_string_pairs(
                source_item,
                translated_item,
                f"{path}[{index}]",
                field,
                alternate[index],
            )
    elif isinstance(reference, str) and field in PATCHOULI_TEXT_FIELDS:
        yield reference, localized, path, alternate
    elif isinstance(reference, str) and reference != localized:
        raise AssertionError(f"{path}: Patchouli resource identifier or static value changed")


class LocalizedResourceTests(unittest.TestCase):
    def test_each_version_ships_the_same_locale_keys(self):
        self.assertEqual(28, len(VERSIONS))
        for version in VERSIONS:
            with self.subTest(version=version.name):
                english = read_json(version / LANGUAGE / "en_us.json")
                chinese = read_json(version / LANGUAGE / "zh_cn.json")
                self.assertEqual(list(english), list(chinese))
                for locale in LOCALES:
                    with self.subTest(locale=locale):
                        translated = read_json(version / LANGUAGE / f"{locale}.json")
                        self.assertEqual(list(chinese), list(translated))
                        for key in english:
                            self.assertIsInstance(translated[key], str, key)
                            if english[key]:
                                self.assertTrue(translated[key], key)
                            self.assertEqual(
                                FORMAT_SPECIFIER.findall(english[key]),
                                FORMAT_SPECIFIER.findall(translated[key]),
                                key,
                            )
                            if key.startswith("block."):
                                item_key = f"item.{key[6:]}"
                                if item_key in translated:
                                    self.assertEqual(
                                        translated[key], translated[item_key], key
                                    )

    def test_each_version_ships_each_patchouli_locale(self):
        for version in VERSIONS:
            with self.subTest(version=version.name):
                english_dir = version / PATCHOULI / "en_us"
                chinese_dir = version / PATCHOULI / "zh_cn"
                source = {
                    path.relative_to(chinese_dir).as_posix(): read_json(path)
                    for path in chinese_dir.rglob("*.json")
                }
                english = {
                    path.relative_to(english_dir).as_posix(): read_json(path)
                    for path in english_dir.rglob("*.json")
                }
                self.assertEqual(26, len(source))
                self.assertEqual(list(source), list(english))
                for locale in LOCALES:
                    with self.subTest(locale=locale):
                        locale_dir = version / PATCHOULI / locale
                        localized = {
                            path.relative_to(locale_dir).as_posix(): read_json(path)
                            for path in locale_dir.rglob("*.json")
                        }
                        self.assertEqual(list(source), list(localized))
                        for relative_path, reference in english.items():
                            for (
                                source_text,
                                translated_text,
                                field,
                                alternate_text,
                            ) in walk_string_pairs(
                                reference,
                                localized[relative_path],
                                relative_path,
                                alternate=source[relative_path],
                            ):
                                self.assertEqual(
                                    FORMAT_SPECIFIER.findall(source_text),
                                    FORMAT_SPECIFIER.findall(translated_text),
                                    field,
                                )
                                self.assertIn(
                                    Counter(PATCHOULI_MARKUP.findall(translated_text)),
                                    (
                                        Counter(PATCHOULI_MARKUP.findall(source_text)),
                                        Counter(PATCHOULI_MARKUP.findall(alternate_text)),
                                    ),
                                    field,
                                )


if __name__ == "__main__":
    unittest.main()
