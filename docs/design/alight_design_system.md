---
name: "Alight — Utilitarian Transit Design System"
description: "High-contrast Material 3 OLED dark design system for Alight, an offline commuter train alarm app with utilitarian FOSS clarity."
---

## Overview

Alight is an offline-first Android commuter rail alarm built for daily riders who need reliable wake-up alerts before their destination station. The interface embodies a **utilitarian FOSS aesthetic** grounded in **Material 3** structure: zero decorative clutter, immediate scannability in dim train cabins, and high-contrast OLED dark surfaces that preserve battery life.

Every element earns its place on screen. Station codes use crisp monospace badges, transit lines use unmistakable color-coded dot indicators, and system-critical alerts—such as battery optimization warnings—surface in a dedicated amber container so alarms never fail silently.

## Colors

The palette pairs an OLED-friendly deep neutral dark surface (`#080B0E`) with a high-visibility sky-cyan primary accent (`#8ED5FF`) for active selection states, starred favorites, and interactive controls. Semantic amber (`#FFB960` / `#2A1A04`) is reserved strictly for system reliability warnings such as battery optimization. Transit line colors remain constant across modes for instant route recognition.

- **Primary:** Sky-cyan (`#8ED5FF` in dark mode) highlights active filter chips, search focus, and starred station states.
- **Warning:** Amber-tinted container (`#2A1A04` with `#FFDDB8` text and `#FFB960` icon) communicates battery optimization risks without visual panic.
- **Line Indicators:** Bogor Line (`#EF4444`), Cikarang Line (`#3B82F6`), and Rangkasbitung Line (`#22C55E`) stay fixed for rapid transit identification.

```yaml
colors:
  line-bogor: "#EF4444"
  line-cikarang: "#3B82F6"
  line-rangkasbitung: "#22C55E"
  warning-accent: "#FFB960"
  warning-container: "#2A1A04"
  on-warning-container: "#FFDDB8"
  warning-border: "#653E00"
  light:
    primary: "#00668A"
    on-primary: "#FFFFFF"
    primary-container: "#38BDF8"
    on-primary-container: "#004965"
    secondary: "#3B6379"
    on-secondary: "#FFFFFF"
    secondary-container: "#BDE5FF"
    on-secondary-container: "#40677E"
    tertiary: "#855300"
    on-tertiary: "#FFFFFF"
    tertiary-container: "#F1A02B"
    on-tertiary-container: "#613B00"
    error: "#BA1A1A"
    on-error: "#FFFFFF"
    error-container: "#FFDAD6"
    on-error-container: "#93000A"
    background: "#F5FAFF"
    on-background: "#171C20"
    surface: "#F5FAFF"
    surface-dim: "#D6DBDF"
    surface-bright: "#F5FAFF"
    surface-container-lowest: "#FFFFFF"
    surface-container-low: "#EFF4F9"
    surface-container: "#EAEEF3"
    surface-container-high: "#E4E9EE"
    surface-container-highest: "#DEE3E8"
    on-surface: "#171C20"
    surface-variant: "#D9E4ED"
    on-surface-variant: "#3E484F"
    outline: "#6E7980"
    outline-variant: "#BDC8D1"
    inverse-surface: "#2C3135"
    inverse-on-surface: "#EDF1F6"
    inverse-primary: "#7BD0FF"
  dark:
    primary: "#8ED5FF"
    on-primary: "#00354A"
    primary-container: "#004C69"
    on-primary-container: "#C4E7FF"
    secondary: "#A4CCE6"
    on-secondary: "#023449"
    secondary-container: "#214B61"
    on-secondary-container: "#C4E7FF"
    tertiary: "#FFC176"
    on-tertiary: "#472A00"
    tertiary-container: "#653E00"
    on-tertiary-container: "#FFDDB8"
    error: "#FFB4AB"
    on-error: "#690005"
    error-container: "#93000A"
    on-error-container: "#FFDAD6"
    background: "#080B0E"
    on-background: "#E6EBF0"
    surface: "#080B0E"
    surface-dim: "#050709"
    surface-bright: "#252B2E"
    surface-container-lowest: "#050709"
    surface-container-low: "#101418"
    surface-container: "#161B20"
    surface-container-high: "#1E242A"
    surface-container-highest: "#282F36"
    on-surface: "#E6EBF0"
    surface-variant: "#282F36"
    on-surface-variant: "#B4BEC6"
    outline: "#7E8890"
    outline-variant: "#2C333A"
    inverse-surface: "#E6EBF0"
    inverse-on-surface: "#171C20"
    inverse-primary: "#00668A"
```

## Typography

Alight uses a three-role font system tuned for mobile legibility and technical precision. **Alata** anchors the app title and section headers with clean geometric clarity. **Instrument Sans** handles station names, search input, and UI controls at high legibility even under motion. **Spline Sans Mono** renders 3-letter station code badges (`DPK`, `POC`, `MRI`, `UI`) with uniform character width so lists align vertically without jitter.

```yaml
typography:
  headline-lg:
    fontFamily: "Alata"
    fontSize: 24px
    fontWeight: 400
    lineHeight: 32px
    letterSpacing: -0.25px
  headline-md:
    fontFamily: "Alata"
    fontSize: 20px
    fontWeight: 400
    lineHeight: 28px
    letterSpacing: 0px
  title-lg:
    fontFamily: "Instrument Sans"
    fontSize: 18px
    fontWeight: 600
    lineHeight: 24px
    letterSpacing: 0px
  title-md:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0.1px
  title-sm:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 600
    lineHeight: 20px
    letterSpacing: 0.1px
  body-lg:
    fontFamily: "Instrument Sans"
    fontSize: 16px
    fontWeight: 400
    lineHeight: 24px
    letterSpacing: 0.15px
  body-md:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0.15px
  body-sm:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 400
    lineHeight: 16px
    letterSpacing: 0.2px
  label-lg:
    fontFamily: "Instrument Sans"
    fontSize: 14px
    fontWeight: 500
    lineHeight: 20px
    letterSpacing: 0.1px
  label-md:
    fontFamily: "Instrument Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0.25px
  label-sm:
    fontFamily: "Instrument Sans"
    fontSize: 11px
    fontWeight: 500
    lineHeight: 14px
    letterSpacing: 0.3px
  mono-code:
    fontFamily: "Spline Sans Mono"
    fontSize: 13px
    fontWeight: 700
    lineHeight: 16px
    letterSpacing: 0.5px
```

## Layout & Spacing

Alight uses a single-column **Fluid Grid** tailored for 390px Android mobile viewports, with 16px horizontal page margins and a strict 4px/8px spacing rhythm. Interactive touch targets—station rows, filter chips, favorite cards, and icon buttons—maintain a minimum 48px height for reliable one-handed operation on moving trains.

```yaml
spacing:
  gutter-xs: 4px
  gutter-sm: 8px
  gutter-md: 12px
  gutter-lg: 16px
  gutter-xl: 24px
  section: 20px
  page-margin: 16px
```

## Elevation & Depth

On an OLED dark canvas, depth is communicated strictly through **tonal surface layering** and subtle 1px `outline-variant` hairlines rather than drop shadows. The base canvas sits at `#080B0E` (`surface`), interactive cards and search bars step up to `#161B20` (`surface-container`), and pressed or selected states step to `#1E242A` (`surface-container-high`). No backdrop blur or glassmorphism is used.

## Shapes

Material 3 rounded geometry gives touch targets clear affordance without softness: pill shapes (`full`) for the search bar and filter chips, medium-large corners (`16px`) for warning banners and favorite quick-select cards, and crisp `8px` corners for 3-letter station code badges.

```yaml
rounded:
  xs: 4px
  sm: 8px
  DEFAULT: 12px
  md: 16px
  lg: 20px
  xl: 28px
  full: 9999px
```

## Motion & Micro-interaction

Interactions are immediate and mechanical. Chip selection, favorite toggles, and row press states respond within 100ms using `ease-out` color and opacity transitions. Nothing loops or animates purely for decoration, and all transitions respect `prefers-reduced-motion`.

```yaml
motion:
  state-change:
    duration: 100ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 200ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 150ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```

## Voice & Content Strategy

Copy is **concise, direct, and utilitarian**. Sentence case is used for all headings, banners, and labels (`Battery optimization is active`, `Search destination station...`). Station names pair their official 3-letter code with the full station name (`UI - Universitas Indonesia`). System alerts state the problem and the tap action in a single line without filler words.

## Components

Component implementations live as individual HTML sticker sheet files in
`components/`. Each file contains the canonical, styled HTML components with
`<!-- COMPONENT: name -->` comment markers. Read each file before use.

- **Banner** → `@components/banner.html` — `banner-info`, `banner-with-action`, `banner-dismissible`
- **Chip** → `@components/chip.html` — `chip-action`, `chip-input`, `chip-with-icon`
- **List** → `@components/list.html` — `list-single`, `list-two-line`, `list-leading-icon`, `list-trailing-action`, `list-interactive`, `list-interactive-2`
- **Searchbar** → `@components/searchbar.html` — `searchbar-standard`, `searchbar-with-suggestions`
- **Typography** → `@components/typography.html` — `typography-display`, `typography-body`, `typography-label`
