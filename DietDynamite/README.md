# [Dite Dynamite] 다이어트 정보 홈페이지 


## 실행 환경변수

DB와 Gmail 자격증명은 코드에 두지 않고 환경변수(또는 JVM 시스템 프로퍼티 `-DKEY=value`)로 주입합니다.
예시는 [`.env.example`](.env.example)을 참고하세요. 실제 값이 담긴 파일은 커밋하지 마세요.

| 변수 | 필수 | 설명 |
|---|---|---|
| `ORACLE_DB_USERNAME` | 예 | Oracle Autonomous DB 사용자명 |
| `ORACLE_DB_PASSWORD` | 예 | Oracle Autonomous DB 비밀번호 |
| `ORACLE_WALLET_LOCATION` | 아니오 | Wallet 폴더 경로 (`oracle.net.wallet_location`으로 설정됨) |
| `GMAIL_USERNAME` | 예 | 인증 메일 발송용 Gmail 계정 |
| `GMAIL_APP_PASSWORD` | 예 | Gmail 앱 비밀번호 |

필수 값이 없으면 애플리케이션 시작 시 `Could not resolve placeholder 'ORACLE_DB_PASSWORD'` 같은 오류로 바로 실패합니다.

Tomcat에서 실행할 때는 `bin/setenv.sh`(Windows는 `setenv.bat`)에 `export ORACLE_DB_PASSWORD=...` 처럼 넣거나,
IntelliJ Smart Tomcat 실행 구성의 Environment variables / VM options에 지정하면 됩니다.
