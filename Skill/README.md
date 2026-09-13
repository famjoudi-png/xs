# ui-ux-pro-max-skill for X-Studio

## Overview
This skill provides AI-powered design intelligence for building professional UI/UX interfaces for the X-Studio Android application.

## Installation

### Option 1: Claude Code Marketplace
```
/plugin install ui-ux-pro-max-skill@custom-path
```

### Option 2: Manual Placement
Copy this `Skill` folder to your Claude Code skills directory:
```
C:\Users\Mohan\.claude\skills\ui-ux-pro-max-skill
```

### Option 3: CLI Method
```bash
uipro init --ai claude
```

## Usage with Claude Code

When working with Claude Code on the X-Studio project, you can request:

### Screen Design
> "Create a dashboard screen for X-Studio with dark mode support, using Jetpack Compose and distinctive typography"

### Component Generation
> "Design a floating action button with animated ripple effect for X-Studio's main screen"

### Design System
> "Generate a complete design system for X-Studio including color palette, typography, and component specs"

## Supported Features

- **Jetpack Compose UI generation**
- **Material Design 3** components
- **Dark mode** support
- **Responsive layouts** for various screen sizes
- **Accessibility** optimized designs
- **Color palettes** tailored to X-Studio branding
- **Typography systems** with text styles

## Project Context

This skill is configured specifically for:
- **X-Studio Android application**
- **Jetpack Compose UI framework**
- **Kotlin 1.9.24** programming language
- **Firebase integration** (Auth, Firestore, Crashlytics)
- **Hilt** dependency injection
- **Room database** for local storage
- **Retrofit** networking with Kotlinx Serialization

## Output Examples

The skill can generate:
1. **Compose UI code** with proper modifiers and constraints
2. **Design system JSON** with color tokens and typography scales
3. **Component specifications** with measurements and interactions
4. **Style guides** for brand consistency

## Customization

To adapt this skill for your specific needs:
1. Modify `skill.json` with your project's unique requirements
2. Update `design_guidelines` to match your branding
3. Adjust `example_queries` for your common use cases
4. Add or remove `capabilities` based on your needs