# PhotoFlow AI v0.4.0 — 갤럭시 개인용 사진 정리

Android 11 이상 ARM64 갤럭시 S24용 개발 APK. 기존 v0.1과 동일한 패키지 및 개발 서명.

## 사용자 동작
1. 이전 버전이 설치되어 있다면 APK를 기존 앱 위에 업데이트 설치합니다.
2. **사진 분석 시작** → 사진 전체 접근 허용 → 사진 위치 접근 권한 허용(선택).
3. **이벤트** 탭: 촬영 기간, 위치 및 이미지 내용으로 추천한 앨범을 표시.
4. 앨범 표지를 열어 사진을 확인하고, 원하는 사진/앨범만 체크. 이름 수정 가능.
5. **이동 검토** → OS 권한 승인. 먼저 1~3장으로 테스트.
6. 기타 탭: 스크린샷, 음식, 문서 및 이전 버전 PhotoFlow 전용 폴더를 별도 표시.
7. 설정 탭: 기본 폴더 DCIM/Pictures 선택, 직접 이벤트 추가, 기존 사진 이동 복원.

## 자동 분류
- MediaStore의 촬영 시간 및 사진 속 EXIF GPS. 현재 기기 위치는 요청하지 않습니다.
- 평소 촬영 지역(반복 촬영일 기준)을 추정하고, 불충분할 경우 기존 사용자 지역인 서울권을 초기 기준으로 사용합니다.
- 멀리 떨어진 장소의 사진을 촬영 기간과 위치로 묶고, 촬영 기간 안의 GPS 없는 사진도 가능한 경우 함께 묶습니다.
- GeoNames 오프라인 도시 자료 및 명시적인 Maldives/Taipei/Jeju 지역 범위로 여행지 이름 추천. 장소 이름은 도시/지역 수준이며 정확한 관광지·식당 이름을 보장하지 않습니다.
- TinyCLIP 양자화 비전 모델(ONNX Runtime) + 사전 생성한 텍스트 특징 벡터를 통해 생일, 결혼식, 스튜디오, 모임, 관광·휴양지, 음식, 문서 등 이미지 내용을 비교합니다.
- 시간별 사진 묶음에서 최대 40장 샘플 (불확실할 때 최대 100장)을 분석합니다. 다른 날짜의 강한 여행 이미지 후보를 조건부로 합칩니다. 촬영 시간이 없는 사진은 저장 날짜 기반 후보만 제시.
- 확신이 낮으면 확인 필요 후보 또는 원래 위치 유지. 선택하지 않은 사진은 이동하지 않습니다.
- 기존 사용자 지정 이벤트는 우선 적용. 기존의 이미 정리된 DCIM 앨범은 자동 재분류에서 제외합니다.
- 로컬 SQLite 캐시로 반복 분석 단축. 외부로 사진이나 GPS를 전송하지 않으며 INTERNET 권한 없음.
- 새 앨범은 DCIM/<앨범명>/ 기본, Pictures/<앨범명>/ 선택 가능. 이미 같은 이름의 일반 앨범이 있으면 그 경로를 사용. 기존 Pictures/PhotoFlow/ 폴더는 기타 탭에서 선택 후 이동 가능.
- 원본 삭제·복제 없음. MediaStore 쓰기 승인(80장 단위), 대상 충돌 시 건너뜀, 이동 저널 및 복원 유지.

## 확인/제한
개발 환경에서 APK 컴파일·서명 검증, 분류 규칙 및 GPS 이벤트 군집 테스트, ONNX 텍스트/이미지 임베딩 출력 테스트를 수행했습니다. Galaxy S24 실제 사진 전체 분석, 권한 UI, 사진 이동/복원은 단말 검증이 필요합니다. 모델 분류는 확률적이며, 기준이 겹치는 생일·모임·스튜디오 구별이 부정확할 수 있습니다. GPS 없는 장소를 정확히 알아낼 수 없고, 여행명은 후보입니다. 사진 개수가 많으면 첫 분석 시간이 길어질 수 있습니다. 영상/중복 검사/얼굴 인물 식별/장소 POI 및 백그라운드 자동 분석은 미구현. 앱 데이터 삭제 시 이동 기록/캐시가 사라집니다. 실사용 전에 별도 백업을 권장합니다.

## 빌드
Linux Java 21 runtime, curl, unzip, zip, keytool 필요.
```bash
./setup-sdk.sh
./build.sh
```
APK: build/PhotoFlowAI-v0.4.0.apk.
서명 키는 ~/.photoflow-dev.jks 또는 PHOTO_FLOW_KEYSTORE(기존 v0.1과 동일 키 사용). GitHub/소스 ZIP에 키를 포함하지 않습니다.
모델 및 GeoNames 변환 소스는 tools/prepare_model.py 참고. 변환된 assets를 포함하므로 기본 빌드에는 Python이나 모델 다운로드가 추가로 필요하지 않습니다.

## v0.3.0 (2026-12-30)
- 35 scene/activity cues with multi-candidate cosine scores; first pass up to 40 evenly spread photos per event, uncertainty pass up to 100 total. Model weights unchanged; expanded text vocabulary and aggregation.
- Place/time/activity-based album names, approximate Korean neighborhood and selected public landmark naming via GeoNames KR. Landmark names use proximity and context only.
- No automatic "사진 묶음" fallback. Unidentified photos retain existing location. Specific events outrank food and general categories. Weak naming results marked for review.
- Improved nearby session splitting; multi-day travel and user-defined events retain priority.
- Bottom tabs, flat compact settings rows, search, review filter, album cards, append-only pagination and list scroll restoration from detail.
- Existing photo/GPS cache retained; new semantic scores are stored separately and must be computed on first v0.3 scan. Initial v0.3 analysis may be considerably slower; subsequent scans use cached scores. Photo and GPS data stay on device.
- Preserve app package, development key, MediaStore destination path and move journal.
- Unit tests cover event names, food priority, date/GPS clustering and avoiding arbitrary group names; ONNX asset smoke tested on desktop. No Galaxy device or emulator UI test performed.

## v0.4.0
- Completed analysis sessions are archived using a transactional local SQLite database. A new scan only replaces the active session on successful completion; older completed sessions remain in analysis history.
- App startup reopens the active session. Folder moves/restore refresh the existing result by matching current MediaStore URI, original folder, file name, size and capture date; no image inference or GPS scan is performed when reopening.
- Moved/externally changed/unavailable files are excluded; restored files become eligible when original identity and location match. Failed/unprocessed photos remain. Album name edits are persisted in their own run.
- History view (event tab and settings) shows analysis date, count, original recommendations and elapsed time. It is separate from the existing file-movement journal.
- Analysis results from v0.3 existed only in memory; the first completed scan in v0.4 creates the archive. Existing image/GPS caches from v0.3 are still used.
- New manual event rules apply starting on the next new analysis; they do not silently overwrite an archived result.
- Scan elapsed time shown. No ad SDK or internet permission in this private build; a future store release could use a clearly marked anchored banner only during active analysis, with proper test ads, privacy disclosure and approved account/app.
- Validation: Android compilation/signature, prior grouping tests, SQLite schema/independent persisted runs using desktop SQLite, photo reconciliation tests. No physical device test yet.
