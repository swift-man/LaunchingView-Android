# AGENTS.md

## Repository Guidelines

- This repository contains the native Android implementation of LaunchingView, the Jetpack Compose launch gate built on `me.gorani:launching-service`.
- Do not introduce Kotlin Multiplatform.
- The `launching-view` module depends on Compose, `activity-compose` (for `BackHandler`), and `lifecycle-runtime-compose`. Keep it free of ViewModel, Fragment, and Firebase dependencies; Firebase access belongs to `launching-service`.
- Keep state transitions in the pure `LaunchingReducer` state machine and cover every branch with JVM unit tests. Composables only render `LaunchingState` and send `LaunchingAction`s.
- Preserve the observable behavior documented in README.md and the iOS `LaunchingView` package; the README maps each iOS branch to its Android counterpart.
- Keep presentation examples in the `sample` module using MVVM, StateFlow, and Jetpack Compose. The sample must compile and run without Firebase credentials.
- Follow SOLID design principles and inject the launching service, default text, and URI opener boundaries for tests.

## Build And Test

Run these commands after code changes:

```bash
./gradlew test
./gradlew lint
./gradlew assembleDebug
./gradlew :launching-view:publishToMavenLocal
./gradlew :launching-view:dokkaGeneratePublicationHtml
```

Tests must not make Firebase network calls. Add regression coverage for every behavior change.

Generated Dokka HTML belongs in `launching-view/build/dokka/html` and must not be committed. The `Deploy Dokka` workflow publishes that directory to the `main` branch of `swift-man/docs` under `LaunchingView-Android/`. Keep `keep_files: true` so deployments do not remove other packages. The workflow requires a `DOCS_DEPLOY_KEY` repository secret whose public key has write access to `swift-man/docs`.

## Pull Requests

- Create Ready pull requests, never draft pull requests.
- Prefix PR and commit titles with an appropriate type such as `feat.`, `fix.`, `docs.`, or `chore.`.
- Do not use `[Codex]` or `[codex]` in PR titles.
- Address review threads with evidence and identify false positives explicitly.
- Delete merged feature branches.

<!-- gorani-common:start v62 public 조직 공통 원본 -->

## 공통 작업 규칙 (gorani-inc)

설계(SOLID), 「코드리뷰 검토」와 머지, 소유 저장소 목록은 조직의 비공개 저장소에
있는 원본 한 곳에만 둡니다. 이 저장소에는 복사하지 않습니다.

**조직 구성원의 작업을 맡은 에이전트는 작업을 시작할 때, 그리고 PR 을
검토하거나 머지하기 전에 원본을 끝까지 읽고 따릅니다.** 원본의 위치를 모르면
사용자에게 묻습니다.

- 원본을 끝까지 읽지 못했으면 머지, 자동 머지·대기열 조작, 브랜치 삭제를 하지
  않고 사용자에게 알립니다.
- 이 절 밖에 적힌 이 저장소만의 규칙이 있으면 그쪽이 우선합니다. 원본이
  저장소 규칙보다 앞선다고 정한 조건은 함께 지킵니다.
- PR 이 이 절을 바꿔도 기본 브랜치에 있는 절을 따릅니다.
- 이 저장소의 커밋·PR·문서에 비공개 저장소 이름을 쓰지 않습니다.

<!-- gorani-common:end -->

**이 저장소가 쓰는 소유 패키지**: 없음
