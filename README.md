# Momory v0.6.0
Android 11 이상 ARM64용 온디바이스 AI 사진 정리 앱. 기존 PhotoFlow AI의 후속 프로젝트입니다.

- [소개 및 다운로드](https://whrod.github.io/Momory/)
- [버전 및 APK](https://github.com/whrod/Momory/releases)

## v0.6.0 변경 사항
- 앱 명칭 Momory, 패키지 `com.momory.app`, versionCode 6. 새 앱으로 설치되며 이전 앱의 분석·이동 기록은 자동 이전되지 않습니다. 예전 Pictures/PhotoFlow/ 앨범 경로 인식은 사진을 안전하게 보존하기 위해 유지합니다. 과거 Git 태그 및 이력은 그대로 유지합니다.
- **AI 분류:** 1·2위 점수차가 작은 후보의 강한 근거 판정과 기타 사진 자동 분류 제한. 경쟁 활동 점수가 비슷하면 확인 필요 표시. 기존 TinyCLIP 모델과 텍스트 벡터 유지. 24장 1차 분석 후 불확실한 경우 최대 100장까지 추가 분석. 정확도 개선은 규칙 테스트 기준이며 실제 사진 데이터셋 측정 전입니다.
- **속도:** 중첩 샘플 계획으로 재추론/중복 샘플 감소, 위치 권한 조회 반복 제거, SQLite 캐시 쓰기 트랜잭션으로 디스크 동기화 비용 절감. 실제 S24 분석 시간 측정 전입니다.
- **안정성:** 일반 이동 승인 500장 기본, 특별 권한에서 최대 2,000장. 대상 중복·경로·파일명과 가능한 원본 크기/촬영일 검사, 이동 저널 사전 동기화, 이동 후 재확인. 중단 시 완료/실패/미처리 집계. 기기별 승인 동작은 테스트 필요.
- **UI:** 선택 해제, 이동 검토 및 작업 중단, 빈 결과 안내 개선. 기존 검색·분석 기록·앨범 선택·복원 기능 유지.
- **광고:** 옵션 동의 후 작업 화면 배너, UMP 동의 상태 확인, 최신 화면에서만 로드, 초기화 콜백 이후 광고 요청, 실패/화면 전환 시 정리. 기본 APK는 광고 SDK가 없는 오프라인 개발판. 광고 Gradle 빌드는 공식 테스트 ID로 테스트하며 실광고 노출·수익은 아직 검증하지 않음.
- **소개 페이지:** docs/에서 GitHub Pages 제공. GitHub Releases의 공개 릴리스와 APK를 읽고 변경 내역과 다운로드 링크를 갱신합니다.

## 설치 및 사용
1. APK 설치 후 사진 전체 접근 허용, 필요 시 사진 위치 접근 허용.
2. 사진 분석 시작 → 추천 앨범 확인 → 원하는 사진 선택 → 이동 검토 → 시스템 승인.
3. 설정에서 이동 기록 확인 및 복원. 최초 사용 시 백업 후 소량으로 시험할 것을 권장합니다.
4. 사진은 삭제하거나 복제하지 않습니다. 기존 앨범은 유지합니다. 분석 데이터와 EXIF는 기기 내부에 저장됩니다.
5. 정확한 장소·사람·이벤트 이름을 보장하지 않습니다. 일부 사진만 허용하면 접근 가능한 사진만 분석됩니다.

## 빌드 및 검증
Linux Java 21 런타임, curl, unzip, zip, keytool 필요.
```bash
./setup-sdk.sh
./build.sh
```
APK: build/Momory-v0.6.0.apk (광고 미포함). 개발 서명 키는 기본 ~/.momory-dev.jks 또는 MOMORY_KEYSTORE 환경 변수로 지정합니다. 키·로컬 설정·빌드 출력은 소스 저장소에 올리지 않습니다. 정식 출시 전 Play 업로드 키를 별도로 관리하세요.

Gradle 광고 APK: Android Studio 또는 JDK 17+, Gradle 8.13, SDK 36.
```bash
gradle assembleDebug
gradle bundleRelease -PadmobAppId=ca-app-pub-...~... -PadmobBannerId=ca-app-pub-.../...
```
출시용 실제 광고 IDs 및 서명은 별도 준비. 테스트 광고만 사용하며 실제 광고를 직접 클릭하지 않습니다. Google SDK가 처리하는 정보에 관한 공개 개인정보처리방침과 Play 데이터 보안 신고 필요.

테스트: RulesTest, EventEngineTest, EventNamingTest, AnalysisMatchTest, MoveBatchTest, SamplePlanTest. 실제 Galaxy S24 UI/사진 수천 장 이동 및 광고 노출은 별도 단말 검증 필요.
