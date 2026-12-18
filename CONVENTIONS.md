# 작업 컨벤션 (Commit · Branch · PR)

이 문서는 DietDynamite 저장소에서 **사람과 AI 에이전트(Claude Code 등) 모두**가 따르는 규칙입니다.
에이전트는 커밋, 브랜치 생성, PR 작성 전에 이 문서를 읽고 아래 규칙을 그대로 적용합니다.

- 기본 브랜치: `master`
- 규칙 키워드: **반드시(MUST)** 는 예외 없이 지킵니다. **권장(SHOULD)** 은 이유가 있을 때만 벗어나고, 그 이유를 PR 본문에 적습니다.

---

## 1. 핵심 원칙: 설정/인프라 변경과 기능 변경은 분리한다

이 프로젝트는 레거시 Spring MVC 코드를 마이그레이션하는 중입니다. 설정 변경과 기능 변경이 섞이면 리뷰와 롤백이 어려워집니다.

- **반드시**: 설정/인프라 변경과 기능 변경은 **서로 다른 커밋**으로 나눕니다.
- **반드시**: 둘은 **서로 다른 PR**로 올립니다. 기능 PR이 설정 변경에 의존하면, 설정 PR을 먼저 병합하고 기능 PR 본문에 그 PR 번호를 적습니다.
- **반드시**: 한 PR은 한 가지 목적만 가집니다. 리팩터링(동작 변화 없음)도 기능 변경과 섞지 않습니다.

| 구분 | 예시 | 사용하는 타입 |
|---|---|---|
| 설정/인프라 | `pom.xml` 의존성·버전, Spring 설정(XML/Java Config), `*.properties`, DB 연결·자격증명, `.gitignore`, CI/훅, Dockerfile, 서버(Tomcat) 설정 | `build`, `chore`, `ci` |
| 기능 | Controller/Service/DAO 로직, MyBatis 매퍼 SQL, JSP/JS/CSS 화면, 사용자에게 보이는 동작 | `feat`, `fix` |
| 구조 개선 | 동작 변화 없는 코드 정리, 패키지 이동, 죽은 코드 삭제 | `refactor` |
| 문서/테스트 | README, 이 문서, 테스트 코드 | `docs`, `test` |

판단이 애매하면: "이 변경을 되돌렸을 때 사용자에게 보이는 동작이 바뀌는가?" → 바뀌면 기능, 아니면 설정/인프라 또는 구조 개선입니다.

---

## 2. 커밋 메시지

[Conventional Commits](https://www.conventionalcommits.org/ko/v1.0.0/) 형식을 따릅니다.

### 2.1 형식

```
<type>(<scope>): <subject>

<body>

<footer>
```

- `type` **반드시**: 아래 표의 소문자 영어 단어 중 하나
- `scope` 선택: 변경 영역 (아래 2.3 참고). 여러 영역이면 생략
- `subject` **반드시**: 한국어 또는 영어, 50자 이내, 마침표 없음, "무엇을 했는지"를 명령형/명사형으로 (예: `추가`, `수정`, `제거`)
- `body` 권장: 72자 줄바꿈. **왜** 바꿨는지와 영향 범위를 적습니다
- `footer` 선택: 이슈 참조(`Refs: #12`, `Closes: #12`), 호환성이 깨지는 변경(`BREAKING CHANGE: ...`)

### 2.2 타입

| type | 쓰는 경우 |
|---|---|
| `feat` | 새 기능 추가 |
| `fix` | 버그 수정 |
| `refactor` | 동작 변화 없는 코드 구조 개선 |
| `docs` | 문서만 변경 |
| `test` | 테스트 추가·수정 |
| `build` | 빌드 시스템·의존성 변경 (`pom.xml`, Maven, JDK 버전) |
| `chore` | 설정 파일, 자격증명·환경변수 처리, `.gitignore` 등 그 밖의 유지보수 |
| `ci` | CI, Git 훅, 자동화 설정 |
| `style` | 포맷·공백 등 의미 없는 변경 |
| `perf` | 성능 개선 |
| `revert` | 이전 커밋 되돌리기 (`revert: <되돌린 커밋 제목>`) |

기존 히스토리의 `[Fix]`, `[Feat]` 같은 대괄호 표기는 **더 이상 쓰지 않습니다**.

### 2.3 scope (권장 값)

`auth`, `member`, `diary`, `challenge`, `recipe`, `food`, `exercise`, `map`, `reply`, `chat`, `email`, `db`, `config`, `deps`

목록에 없는 영역이 필요하면 짧은 소문자 영어 단어로 새로 써도 됩니다.

### 2.4 예시

```
feat(diary): 다이어리 게시글 임시저장 기능 추가
```

```
fix(challenge): 좋아요 취소 시 카운트가 음수가 되는 문제 수정

like_type 조건 없이 DELETE 하던 쿼리를 사용자·게시글 기준으로 제한한다.

Closes: #23
```

```
chore(config): DB·Gmail 자격증명을 환경변수로 전환

ORACLE_DB_USERNAME, ORACLE_DB_PASSWORD, ORACLE_WALLET_LOCATION,
GMAIL_USERNAME, GMAIL_APP_PASSWORD 를 읽도록 변경한다.
```

```
build(deps): Lombok 1.18.24 → 1.18.36 업그레이드
```

```
refactor(member): MemberDAO 중복 쿼리 메서드 통합
```

### 2.5 커밋 단위

- **반드시**: 한 커밋은 한 가지 논리적 변경만 담습니다.
- **반드시**: 비밀번호·API 키·지갑(wallet) 파일 등 자격증명은 커밋하지 않습니다. 환경변수나 gitignore된 파일을 사용합니다.
- 권장: 각 커밋 시점에 빌드(`mvn -q compile`)가 깨지지 않게 합니다.

---

## 3. 브랜치 이름

### 3.1 형식

```
<prefix>/<짧은-설명>
<prefix>/<이슈번호>-<짧은-설명>
```

- **반드시**: 소문자 영어, 단어 구분은 하이픈(`-`)
- 권장: 이슈가 있으면 번호를 앞에 붙입니다

| prefix | 용도 | 대응 커밋 타입 |
|---|---|---|
| `feature/` | 새 기능 | `feat` |
| `fix/` | 버그 수정 | `fix` |
| `refactor/` | 구조 개선 | `refactor` |
| `chore/` | 설정·인프라·의존성·CI | `chore`, `build`, `ci` |
| `docs/` | 문서 | `docs` |
| `test/` | 테스트 | `test` |
| `hotfix/` | 배포 중 긴급 수정 | `fix` |

예시: `feature/12-diary-draft`, `fix/challenge-like-count`, `chore/env-credentials`, `docs/conventions`

### 3.2 에이전트 브랜치

AI 에이전트 세션이 자동으로 정한 브랜치 이름(예: `claude/...`)은 그대로 써도 됩니다. 단, 그 브랜치의 커밋과 PR 제목은 이 문서의 규칙을 따릅니다.

### 3.3 병합

- **반드시**: `master`에 직접 push하지 않습니다. 항상 PR을 거칩니다.
- 권장: Squash merge를 사용하고, 병합 커밋 제목은 PR 제목과 같게 둡니다.

---

## 4. PR 제목과 본문

### 4.1 제목

PR 제목은 **커밋 메시지 첫 줄과 같은 형식**입니다. Squash merge 시 그대로 커밋 제목이 됩니다.

```
<type>(<scope>): <subject>
```

예시:
- `feat(diary): 다이어리 게시글 임시저장 기능 추가`
- `chore(config): DB·Gmail 자격증명을 환경변수로 전환`
- `docs: 커밋·브랜치·PR 컨벤션 문서 추가`

- **반드시**: 1장의 원칙대로 설정/인프라 PR과 기능 PR의 type이 섞이지 않아야 합니다. 제목에 `feat`와 `chore`를 동시에 붙여야 할 것 같다면 PR을 나눕니다.

### 4.2 본문

> **TODO**: PR 템플릿(`.github/pull_request_template.md`)이 추가되면 이 절에서 그 파일을 참조하도록 갱신합니다.
> 템플릿이 생기기 전까지는 아래 항목을 본문에 적습니다.

- 무엇을, 왜 바꿨는지
- 변경 구분: 설정/인프라 · 기능 · 구조 개선 · 문서 중 하나
- 확인 방법 (빌드, 실행, 테스트 결과)
- 관련 이슈 (`Closes #번호`) 또는 선행 PR 번호

---

## 5. 이슈 제목

> **TODO**: 이슈 템플릿(`.github/ISSUE_TEMPLATE/`)이 추가되면 이 절에서 그 파일을 참조하도록 갱신합니다.

템플릿이 생기기 전까지는 PR 제목과 같은 `type` 접두어를 씁니다.

```
<type>: <요약>
```

예시: `fix: 챌린지 좋아요 취소 시 카운트 음수`, `chore: Lombok 버전 업그레이드 필요`

---

## 6. 에이전트용 체크리스트

커밋 또는 PR을 만들기 전에 아래를 모두 확인합니다.

- [ ] 변경이 설정/인프라와 기능 중 **한쪽만** 포함하는가? 섞였다면 커밋과 PR을 나눈다.
- [ ] 커밋 제목이 `<type>(<scope>): <subject>` 형식이고 type이 2.2 표에 있는가?
- [ ] 브랜치 이름이 3장 형식을 따르는가? (에이전트 자동 브랜치는 예외)
- [ ] PR 제목이 커밋 제목 형식과 같은가?
- [ ] 자격증명이나 비밀 값이 diff에 없는가?
- [ ] `master`에 직접 push하지 않았는가?
