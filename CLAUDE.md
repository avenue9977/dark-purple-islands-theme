@AGENTS.md

## Gotchas

- **IntelliJ flattens the `ui` block.** The theme loader (`UIThemeBean.readFlatMapFromJson`) turns every leaf into a dotted key, and the last value wins. So `"Popup": {"Header.activeBackground": …}` and `"Popup": {"Header": {"activeBackground": …}}` are the same key. Never add a second top-level block for a component that's already there (`"EditorTabs": {…}` twice), and never add a flat `"X.y"` key next to an existing `"X": {…}` object. Search the file for the component and edit it in place. The validation check below catches literal duplicates.
- **The version lives in two places**: `version` in `build.gradle.kts` and `<version>` in `plugin.xml`. Bump both, and add a matching `<change-notes>` entry.
- **Compatibility is only set in `build.gradle.kts` (`sinceBuild`).** Don't put `<idea-version>` back into `plugin.xml`.
- **Icon palette checkbox keys don't take a `.Dark` suffix.** The parent theme is based on the new UI, so `Checkbox.*.Dark` keys are deprecated and stripped. Supported keys: `Checkbox.{Background,Border}.Default`, `Checkbox.{Foreground,Background,Border}.Selected`, `Checkbox.Focus.Wide`, `Checkbox.{Foreground,Background,Border}.Disabled`. `Focus.Thin.*` is ignored.
- **Hex format differs by file.** The theme JSON uses `#RRGGBB` or `#RRGGBBAA`, or a `dp*` color name. A value without `#` still works but logs a warning. The scheme XML uses bare `RRGGBB` with no `#`.
- **Hex case in `ui` is lowercase** (`#4e4b61`). The `colors` block and `icons.ColorPalette` currently mix cases, so match the surrounding block.
- **`icons.ColorPalette` values are literal hex, not `dp*` names**, because `dp*` names aren't verified to resolve there. Keep them in sync by hand, e.g. `Checkbox.Background.Disabled` `#2C2C3B` is `dpBg`.
- **The editor scheme must use `parent_scheme="Darcula"`, not `"Islands Dark"`.** "Islands Dark" is a bundled scheme rather than a default one, so it may not be loaded yet when plugin schemes resolve their parent. On IU-263 that throws `InvalidDataException: Islands Dark` and fails the Marketplace verification. JetBrains' own High Contrast theme (parent theme Islands Dark) also bases its scheme on Darcula. The Islands Dark entries we don't override are copied into the scheme under an "Inherited from Islands Dark" comment.
- **The scheme XML mirrors some theme JSON values by hand**: editor bg `222130`, raised popup `3D364D`, secondary text `A6A3BB`, and the focus/selection purples. When you change the matching `dp*` token, update the scheme too.
- `ui` values that are colors should use a `dp*` name from `colors` where one exists. Add a new `dp*` name if a hex value repeats.
- `.gitignore` excludes `*.jar` but re-includes `gradle/wrapper/gradle-wrapper.jar`, and the wrapper needs that jar. Build output (`*.zip`) and IDE module files (`*.iml`) are ignored, so don't commit them.

## Validating changes

```bash
# JSON parses and has no duplicate keys
python3 -c "import json,collections;json.load(open('resources/theme/darkpurpleislands.theme.json'),object_pairs_hook=lambda p:[print('dup',k) for k,n in collections.Counter(k for k,_ in p).items() if n>1] and dict(p) or dict(p))"
# Scheme XML is well-formed
xmllint --noout resources/theme/darkPurpleScheme.xml
# Package / try it
./gradlew buildPlugin   # -> build/distributions/*.zip
./gradlew runIde
```
