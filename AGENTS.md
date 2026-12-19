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

## 코드리뷰 검토 및 직접 머지

- 사용자가 “코드리뷰 검토”를 요청하면 이 저장소의 열린 PR을 확인합니다. PR 생성이나 단순 상태 조회만으로는 머지하지 않습니다.
- 리뷰 본문, 일반 댓글, 인라인 댓글과 대댓글을 모두 읽고 최신 변경과 대조합니다. 실제 결함, 오탐, 후속 개선을 구분하고 판단 근거와 처리 결과를 해당 PR에 중복 없이 남깁니다.
- 수정이 필요하면 수정·검증 후 해당 브랜치에 push하고 머지하지 않습니다. 새 커밋에 대한 재리뷰를 기다립니다.
- **이슈가 없으면 사용자 확인을 기다리지 않고 직접 머지합니다.** 최신 변경에 대한 리뷰가 완료되고 차단 이슈와 충돌이 없으며 필수 승인과 필수 CI가 모두 통과한 Ready PR만 대상입니다. 검사가 생략되거나 대기 중이면 통과로 간주하지 않습니다. 필수 CI가 없다면 저장소의 검증 절차를 실행하고, 검증할 수 없으면 보류합니다.
- 머지 직전에 새 리뷰·댓글, 대상 브랜치와 최신 커밋을 다시 확인하고 검토한 head SHA를 고정해 머지합니다. 변경이 있으면 다시 검토합니다. 저장소 보호 규칙, 별도 배포 승인 조건 및 사용자의 명시적인 대기 요청을 우회하지 않습니다.
- 의존 PR은 선행 PR부터 처리합니다. 후속 PR이 닫히지 않도록 대상 브랜치와 자동 삭제 설정을 확인하고, 대상 변경 후에는 새 기준으로 리뷰와 검증을 다시 확인합니다. 안전한 순서를 보장할 수 없으면 보류합니다.
- 완료 후 PR별 머지 결과, 보류 사유, 의미 있는 후속 개선을 보고합니다.
