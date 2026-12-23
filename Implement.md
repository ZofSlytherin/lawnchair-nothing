# Nothing Launcher — Lawnchair Implementation Plan (`plan.md`)

## 1. Objective & Minimal-Code Rules
Implement 9 Nothing Launcher capabilities in the existing Lawnchair fork while retaining Launcher3/Lawnchair foundations:
1. Nothing-style home screen (OS 5.0 aesthetic)
2. Monochrome icons (dark circular plates + white monochrome glyphs)
3. Large icons & 2×2 / 2×1 widget cards
4. Smart App Drawer (top 4 suggestions pill + 2-column 3+4 category cards + A–Z toggle)
5. Smart folders (3+4 asymmetric layout)
6. Folder customization (sizes, styles, emoji/dot-matrix labels)
7. Widget picker
8. Widget recommendations
9. Hidden apps

**Strict Code Discipline:**
- **Minimal diffs:** Extend/override existing Lawnchair classes; never write parallel pipelines, wrapper layers, or speculative abstractions.
- **Zero new dependencies/network:** Local storage only; no analytics, accounts, or cloud sync.
- **Safe defaults:** Gate disruptive changes behind preferences; keep existing `minSdk`/`targetSdk`; preserve user workspaces on upgrade.
- **Original assets only:** No proprietary Nothing APK assets; use open/original assets and system fonts/emojis.

---

## 2. Visual & Structural Targets
- **Palette:** `#121213` drawer canvas, `#1F2022` card/pill surfaces, `#1B1C1E` dark icon plates (`#F2F2F2` light), `#FFFFFF` foreground glyphs, sparing red highlights.
- **Typography:** Dot-matrix face (bundled/licensed) for clock/display headers only; system font for app labels, settings, and accessibility.
- **Smart Drawer Layout:**
  - **Top:** Rounded pill bar with 4 suggested/recent circular icons.
  - **Body:** 2-column grid of rounded category cards (*Social, Games, Utilities, Entertainment, Lifestyle, Finance*, etc.) using an **asymmetric 3+4 layout**—3 direct-launch large circular icons (top-left, top-right, bottom-left) + a 2×2 cluster of 4 mini icons in the bottom-right that opens the full category overlay.
  - **Bottom:** Pinned rounded search pill (search icon left, 3-dot overflow menu right for A–Z mode & Hidden Apps).

---

## 3. Data Model (Adapt to Existing Room/SQLite Schema)
Add proper DB migrations—never wipe user data:
```text
HiddenApp(packageName: String [PK], userSerial: Long?, hiddenAt: Long)
FolderCustomization(folderId: Long [PK], displayName: String?, style: String, emoji: String?, iconOverride: String?)
SmartFolderRule(folderId: Long [PK], ruleType: String, ruleValue: String?, excludedPackages: Set<String>, includedPackages: Set<String>)
WidgetRecommendationState(providerComponent: String [PK], dismissed: Boolean, lastUsedAt: Long?)