# Glyph Launcher

**Glyph** (`lawnchair-void`) is an open-source Android launcher built on top of [Lawnchair](https://github.com/LawnchairLauncher/lawnchair) (based on AOSP Launcher3 for Android 16). It brings a minimalist, dot-matrix-inspired home screen and smart app drawer experience to Android while preserving Lawnchair's open-source foundations.

> [!NOTE]
> **Disclaimer & Project Motive**
> Glyph is a **personal passion project** built out of curiosity and a love for clean, thoughtful mobile interfaces—crafted in collaboration with an AI coding agent to iterate quickly and explore new ideas. It is **not intended to be sold or distributed commercially**.
>
> This project is **inspired by Nothing OS and the Nothing Launcher**, and is not affiliated with, endorsed by, or associated with Nothing Technology Limited. No proprietary Nothing assets are included—all visuals use original or open assets, system fonts, and standard emojis.

---

## Why This Project Exists

The goal behind Glyph is simple:
- **Explore & learn:** Experiment with modern Android launcher internals (Launcher3, Jetpack Compose, Room, and Material 3) alongside an AI coding agent, turning ideas into working features quickly.
- **Minimalist & functional:** Bring a calm, high-contrast aesthetic and smart app organization to any Android device running Lawnchair's Android 16 codebase.
- **Local-first & private:** Keep everything on-device with zero analytics, zero accounts, and no cloud sync.

---

## Features

- **Nothing OS-Inspired Aesthetic:** High-contrast dark and light system-aware surfaces (`#121213` / `#1C191E` dark, `#F3F1EC` light), dot-matrix display accents, and clean pill-shaped UI elements.
- **Monochrome & Themed Icons:** For a Nothing OS-inspired icon pack, you can pair it with **[Nothing-LawnIcons](https://github.com/Jefino9488/Nothing-LawnIcons)**.
- **Smart App Drawer:**
  - **Favourites** at the top with up to 2 pinned categories, 4 quick-launch favourite apps, and an overflow menu (`Edit Favourites`, **A–Z List**, **Hidden Apps**).
  - **Suggestions** card with 8 usage-ranked apps and a refresh button (`↻`) to cycle through more suggestions.
  - 2-column category cards (*Primary, Social, Games, Utilities, Entertainment, Lifestyle*, etc.) ordered by recent usage, with 3 direct-launch icons and a 4-dot folder button to expand the remaining apps.
  - Accessible **Voice** and **Search** action buttons for instant app lookup.
- **Lawnchair Foundations:** Retains Lawnchair's customization options (icon packs, fonts, global search, and Android 16 Launcher3 base).

### Work in Progress (Under Development)

The following features are currently incomplete / not yet working and are actively being developed:
- **Folder Customization & Smart Folders:** Custom workspace folder styles (`dot_matrix`, `large`, `compact`), custom labels, and emoji badges.
- **Styled Widget Picker & Recommendations:** Nothing-style surfaces in the widget sheet and local widget recommendations.

---

## Building from Source

This fork uses a separate application ID (`com.glyph.launcher` / `com.glyph.launcher.debug`) so it can be installed alongside an existing Lawnchair installation without conflicts.

```bash
./gradlew installLawnWithQuickstepGithubDebug
```

---

## Credits, Copyright & License

Glyph is a fork of **[Lawnchair](https://github.com/LawnchairLauncher/lawnchair)**, which is built upon **Android's Launcher3 (AOSP)**.

Upstream copyright notices and licensing terms are preserved in [LICENSE.txt](LICENSE.txt):

```text
Copyright (c) 2005-2008, The Android Open Source Project
Copyright (c) 2024, Lawnchair
```

Licensed under the **Apache License, Version 2.0** (the "License"); you may not use this project except in compliance with the License. You may obtain a copy of the License at:

- [LICENSE.txt](LICENSE.txt)
- http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.

### Upstream Links
- [Lawnchair GitHub Repository](https://github.com/LawnchairLauncher/lawnchair)
- [Lawnchair Website](https://lawnchair.app)
- [Lawnchair Contributing Guidelines](CONTRIBUTING.md)
