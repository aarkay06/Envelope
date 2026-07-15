# Envelope

Envelope is a physical envelope budgeting application brought into a digital, event-driven payment flow. It serves as a secure, local-first budgeting tool modeled after ledger books and cash envelopes.

## Architecture & Module Map

The project is structured as a multi-module Gradle project to enforce clean architecture boundaries, isolate features, and optimize build speeds.

```
                  ┌────────────── :app ──────────────┐
                  │                                  │
                  ▼                                  ▼
      ┌─── :feature-* ───┐                     ┌── :widget ──┐
      │   (onboarding,   │                     │   (Glance)  │
      │    payment,      │                     └─────┬───────┘
      │    budget, etc.) │                           │
      └───────┬──────────┘                           │
              │                                      │
              ▼                                      ▼
      ┌─────────────────────── :core-ui ─────────────────────┐
      │          (Themes, colors, typography, cards)         │
      └───────────────────────┬──────────────────────────────┘
                              │
         ┌────────────────────┼────────────────────┐
         ▼                    ▼                    ▼
┌── :core-database ──┐ ┌── :core-security ──┐ ┌── :core-domain ──┐
│   (Room, DAOs)     │ │ (Encryption, Auth) │ │  (Pure Kotlin)   │
└────────────────────┘ └────────────────────┘ └──────────────────┘
```

*   **`:app`**: Application entry point, base Hilt application configuration, main activity, application-wide navigation.
*   **`:core-domain`**: Pure Kotlin/JVM library containing primitive value types (`Money`, custom IDs, result wrappers) and business logic interfaces. No Android dependencies.
*   **`:core-database`**: Android library encapsulating local Room databases, tables, type converters, and DAOs.
*   **`:core-security`**: Android library handling Android Keystore configurations, file encryption (`EncryptedFile`), and biometric locking.
*   **`:core-ui`**: Shared Jetpack Compose design system. Contains Material 3 theme configurations (light/dark modes), typographical tokens, custom vector icons, and components (e.g. `EnvelopeCard`, `AmountText`).
*   **`:feature-*`**: Scoped UI screens and ViewModels for single user scenarios:
    *   `:feature-onboarding`: Initial bank balance entry and zero-based allocation.
    *   `:feature-payment`: QR code scanning and payment router.
    *   `:feature-budget`: Envelope allocation adjustments and borrow tracking.
    *   `:feature-categories`: CRUD operations for budgeting envelopes.
    *   `:feature-analytics`: Forecasting and historical data analytics.
    *   `:feature-settings`: Theme selection and preferences.
*   **`:widget`**: Android Glance library providing home screen widgets (transaction review and scan launcher).
*   **`:detekt-rules`**: Local JVM Kotlin module implementing custom detekt linting rules.

## Local Setup

### Requirements
*   **JDK 17** (or newer)
*   **Android SDK 35**
*   **Gradle 8.5.0** (wrapper included)

### Build Commands
To compile and assemble the debug build, run:
```bash
./gradlew assembleDebug
```

To run formatting and static analysis checks:
```bash
./gradlew detekt
```

## Commit and Coding Conventions
*   **Commit Format**: Follow [Conventional Commits](https://www.conventionalcommits.org/). Example: `feat(payment): implement VPA resolving`.
*   **Security logging rule**: Do NOT log money figures, user account balances, or SMS content. The build pipeline will fail on calls to `Log.*` containing terms like `Money`, `balance`, or `sms`.
