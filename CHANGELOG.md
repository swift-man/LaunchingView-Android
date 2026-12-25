# Changelog

All notable changes to this project will be documented in this file.

## [Unreleased]

## [0.1.1] - 2026-12-25

### Fixed

- A dismissed notice stays closed while the policy keeps returning the same notice. It used to come back on every foreground return, so a notice with a link, whose only button leaves the app, kept users out of the app until the notice ended.
- A postponed optional update stays closed while the policy keeps returning the same update, instead of interrupting the user on every foreground return.

## [0.1.0] - 2026-12-25

### Fixed

- The blocking launch screen keeps its content clear of the system bars in edge-to-edge apps, so the button of a long notice is no longer covered by the navigation bar.
- Re-creating a foreground Activity (rotation, in-app theme change) restores the last policy and the dialogs that were open, no longer reshows a dismissed dialog, and no longer fetches again unless a fetch was running or had failed. An Activity re-created on a foreground return or after process death still fetches.
- The Release workflow fails at its first step with a clear error when any Maven Central or signing secret is missing, and can be re-run manually with `workflow_dispatch`.

### Added

- Added bundled Korean and English default text, matching the iOS package. `LaunchingAlertDefaultText` fields are `null` by default and can be overridden one by one.
- The blocking launch screen tells updates and notices apart by icon, aligns notice text to the start, and exposes its title as a heading to accessibility services, as on iOS.
- Added Robolectric tests for the Compose host: lifecycle driven fetches and saved-state restoration.
- Added the first native Android implementation of LaunchingView: `LaunchingView`, `AsyncLaunchingView`, the blocking launch screen, and the optional-update, notice, and fetch-error dialogs.
- Added `LaunchingAlertDefaultText` for fallback alert text.
- Added a Compose sample that switches between launch policies with a fake `LaunchingServiceClient`.
- Added Android CI, Dokka deployment, and Maven Central publication configuration.
