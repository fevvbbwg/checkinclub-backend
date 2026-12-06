# CheckInClub Backend

**목표·체크인·크루 활동을 저장하고, 관리자 운영 화면에 필요한 API를 제공하는 서버**

CheckInClub은 사용자가 목표를 작은 행동으로 나누어 체크인하고, 크루와 함께 진행 상황을 공유하는 서비스입니다. 이 서버는 [사용자 앱](https://github.com/fevvbbwg/checkinclub-app)과 [관리자 웹](https://github.com/fevvbbwg/checkinclub-admin)이 함께 사용합니다.

## 서비스 흐름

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

이 저장소의 README는 구조와 실행 방법을 소개합니다. 실제 운영 데이터나 성능 수치는 포함하지 않았습니다.
