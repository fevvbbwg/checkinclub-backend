<p align="center"><img src="docs/portfolio/readme-banner.svg" alt="CheckInClub 백엔드 소개 배너" width="100%" /></p>

<p align="center"><strong>사용자 앱과 관리자 웹이 함께 쓰는 데이터와 운영 로직</strong></p>

<p align="center">
  <a href="https://github.com/fevvbbwg/checkinclub-portfolio">전체 프로젝트</a> ·
  <a href="https://github.com/fevvbbwg/checkinclub-app">사용자 앱</a> ·
  <strong>백엔드</strong> ·
  <a href="https://github.com/fevvbbwg/checkinclub-admin">관리자 웹</a>
</p>

# CheckInClub · 백엔드

**목표·체크인·크루 활동을 저장하고, 관리자 운영 화면에 필요한 API를 제공하는 서버**

CheckInClub은 사용자가 목표를 작은 행동으로 나누어 체크인하고, 크루와 함께 진행 상황을 공유하는 서비스입니다. 이 서버는 [사용자 앱](https://github.com/fevvbbwg/checkinclub-app)과 [관리자 웹](https://github.com/fevvbbwg/checkinclub-admin)이 함께 사용합니다.

## 한눈에 보는 데이터 흐름

```mermaid
flowchart LR
    U[Expo 사용자 앱] -->|인증·목표·체크인·신고| API[Spring Boot API]
    A[Next.js 관리자 웹] -->|조회·검토·조치| API
    API --> DB[(PostgreSQL)]
    API -->|변경 알림 SSE| A
    A -->|알림 후 최신 데이터 재조회| API
```

사용자 활동과 관리자 조치가 같은 원본 데이터를 사용합니다. 예를 들어 앱에서 체크인이나 신고가 저장되면 관리자는 체크인 목록 또는 처리함에서 해당 기록을 확인합니다. 서버는 변경을 SSE로 알리고 관리자 웹은 조회 API를 다시 호출합니다. SSE는 전체 데이터 복제 채널이 아니라 화면 갱신 신호입니다.

## 주요 구현 영역

| 영역 | 서버 책임 |
| --- | --- |
| 인증·회원 | 로그인, JWT 기반 요청 인증, 회원 상태와 관리자 권한 검사 |
| 목표·체크인·크루 | 목표와 수행 기록, 반응과 크루 활동 저장 및 조회 |
| 신고·운영 기록 | 신고와 회원 요청 접수, 관리자 조치와 감사 이력 기록 |
| 관리자 API | 대시보드, 회원·크루·체크인 상세, 운영 통계 제공 |
| 변경 알림 | 관리자 웹의 SSE 구독과 변경 이벤트 전달 |
| 알림·AI 연동 | 사용자 알림과 리포트, 외부 AI 서비스 연동 코드 |

관리자 기능은 `/api/admin` 아래에서 제공하며, 사용자 요청과 분리해 권한을 검사합니다. 개발 환경의 API 문서는 서버 실행 후 `/swagger-ui.html`에서 볼 수 있습니다.

기간별 운영 통계는 `GET /api/admin/stats/operations?from=YYYY-MM-DD&to=YYYY-MM-DD`로 조회하며 최대 90일 범위를 받습니다. 체크인, 목표, 신고, 회원 데이터 요청은 실제 저장된 기록으로 집계합니다. 신고 완료 시각은 별도로 저장되지 않아 처리 시간 평균은 제공하지 않고, 과거 크루 멤버십 기록도 없어 크루별 참여율은 응답에서 비워 둡니다.

## 코드 읽는 순서

| 확인할 질문 | 구현 위치 |
| --- | --- |
| 앱의 체크인이 어디로 들어오는가? | [CheckInController](src/main/java/com/checkinclub/checkinclub_back/api/CheckInController.java) |
| 관리자는 어떤 운영 정보를 조회하는가? | [AdminDashboardController](src/main/java/com/checkinclub/checkinclub_back/api/AdminDashboardController.java), [AdminStatsController](src/main/java/com/checkinclub/checkinclub_back/api/AdminStatsController.java) |
| 변경을 어떻게 관리자 웹에 알리는가? | [AdminConsoleRecordController](src/main/java/com/checkinclub/checkinclub_back/api/AdminConsoleRecordController.java), [AdminRecordRealtimeService](src/main/java/com/checkinclub/checkinclub_back/domain/adminconsole/service/AdminRecordRealtimeService.java) |

**설계 선택:** SSE에는 화면을 다시 읽어야 한다는 신호를 담고, 실제 목록·상세·통계는 권한 검사를 거치는 API로 조회합니다.

## AI 코칭에서 분리한 역할

| 단계 | 서버에서 하는 일 | 코드 |
| --- | --- | --- |
| 판단 | 오늘의 할 일과 우선순위를 규칙으로 계산 | [BriefingService](src/main/java/com/checkinclub/checkinclub_back/domain/ai/coach/briefing/BriefingService.java) |
| 설명 | AI가 작성한 문장을 검증하고, 실패하면 규칙 문장으로 대체 | [BriefingService](src/main/java/com/checkinclub/checkinclub_back/domain/ai/coach/briefing/BriefingService.java) |
| 호출 | 설정된 외부 모델을 우선 호출하고 실패 시 대체 경로 사용 | [CloudLlmClient](src/main/java/com/checkinclub/checkinclub_back/infra/ai/client/CloudLlmClient.java) |

브리핑은 같은 판단 결과에 저장된 문장을 재사용합니다. 실제 호출 모델은 실행 환경에 설정된 키와 서비스 상태에 따라 달라집니다.

## 기술 구성

Java 21 · Spring Boot 3.2 · Spring Security · Spring Data JPA · PostgreSQL · Gradle

## 로컬 실행

1. Java 21과 PostgreSQL을 준비하고 `check_in_club` DB를 만듭니다.
2. 환경 변수 또는 로컬 비공개 설정 파일에 DB 비밀번호와 JWT 비밀값 등 필요한 설정을 넣습니다. 비공개 값은 Git에 올리지 않습니다.
3. 아래 명령으로 실행합니다.

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

기본 포트는 `8082`입니다. 이미지 저장은 설정에 따라 로컬 파일 또는 MinIO를 사용합니다. OAuth, 메일, 외부 AI, 푸시 기능은 해당 서비스의 별도 자격 증명이 필요합니다.

## 확인 명령

```powershell
.\gradlew.bat test
.\gradlew.bat bootJar
```

이 저장소의 README는 구조와 실행 방법을 소개합니다. 실제 운영 데이터나 성능 수치는 포함하지 않았습니다. 앱 화면과 운영 화면은 [전체 프로젝트 포트폴리오](https://github.com/fevvbbwg/checkinclub-portfolio)에서 볼 수 있습니다.

### PostgreSQL 운영 프로필 점검

GitHub Actions는 배포 스키마를 임시 PostgreSQL에 적용하고 `prod` 프로필을 실행해 회원가입·로그인, 관리자 권한 차단과 통계 조회, Swagger 비활성화, 테스트 이미지의 MinIO 저장과 프록시 조회를 확인합니다. 테스트 계정과 데이터는 시연용입니다. 실제 운영 서버, HTTPS, 외부 AI·OAuth·메일과 실제 운영 MinIO 연결 검증은 별도입니다.

초기 관리자 아이디가 기존 일반 사용자와 같으면 서버가 시작을 중단합니다. 일반 사용자를 자동으로 관리자 승격하지 않으므로, 별도의 관리자 아이디를 지정하거나 권한 충돌을 먼저 확인하세요.
