# PhotoFlow AI v0.1.0 — 개인용 갤럭시 사진 정리

Android 11 이상, ARM64 (Galaxy S24 대상). 인터넷 권한 없이 기기 내부에서 동작합니다. 개발용 APK입니다.

## 설치 및 첫 테스트
APK 다운로드 후 Android 패키지 설치 화면에서 설치합니다. Android가 출처 허용을 요구하면 APK 서명/출처를 확인하고 설치할 앱(파일 관리자)에만 일시적으로 허용합니다.
1. 사진 접근 권한에서 전체 사진을 허용하고 갤러리 분석.
2. 개인별 일정은 이벤트 설정에서 추가합니다.
3. 추천 앨범을 열어 미리보기로 확인하고, 우선 테스트 사진 1~3장만 선택.
4. 이동 검토 후 OS 권한을 승인. 삼성 갤러리에서 Pictures/PhotoFlow/<앨범> 폴더 반영을 확인합니다.
5. 이동 기록에서 복원 기능을 시험합니다. 충분히 확인 후 큰 묶음에 적용하세요.
6. AI 음식 후보 탐지 버튼으로 MobileNet 이미지 분류를 실행할 수 있습니다. 날짜 이벤트 및 스크린샷 분류가 우선이며, 인식 범위가 제한된 음식 레이블만 추천합니다.

## 실제 구현
- MediaStore 이미지 조회(촬영 날짜/파일명/폴더), 날짜 규칙 수정 및 추가, 하루에 카메라 사진 8장 이상이면 모임 후보 제시
- MobileNet V1 quantized 기기 내 이미지 분류, 기본 음식 레이블 기준의 후보 추천
- 앨범별 썸네일/사진 선택/앨범 이름 수정
- Android MediaStore 쓰기 승인(80장씩), relative_path 업데이트, 이름 충돌 건너뜀
- 이동 전에 로컬 저널 기록; 현재 위치가 일치하는 항목만 복원. 사진 삭제 기능 없음
- AI와 갤러리 데이터 외부 전송 없음. 네트워크 권한 없음.

## 제한
실기기 설치, MediaStore 이동/복원, 실제 AI 정확도 테스트는 아직 진행하지 않았습니다. 날짜 그룹은 추천일 뿐 실제 여행/모임 자동 판별은 아닙니다. GPS 군집화, 중복 탐지, 영상, 스튜디오·신혼여행 자동 인식, 새 사진 백그라운드 분석 및 장기 학습은 후속 버전입니다. 갤러리 그룹(중첩 UI)은 삼성 갤러리에서 직접 구성할 수 있습니다. AI는 사진 수에 따라 오래 걸릴 수 있습니다. 앱 삭제/데이터 초기화 시 복원 기록이 지워집니다. 원본은 별도 백업을 권장합니다. 앱은 ARM64용 네이티브 TFLite 라이브러리를 포함합니다.

## 빌드
Linux, Java 21 runtime, curl, unzip, zip, keytool 필요.
```bash
./setup-sdk.sh
./build.sh
```
APK: build/PhotoFlowAI-v0.1.0.apk.
개발용 키: ~/.photoflow-dev.jks (또는 PHOTO_FLOW_KEYSTORE로 지정). 소스에 포함하지 않습니다. 동일 키가 있어야 기존 앱에 업데이트 설치할 수 있습니다.
TensorFlow Lite 2.14.0 및 Google TensorFlow MobileNet V1 quantized 공개 배포 모델 사용. 런타임 Apache 2.0 라이선스는 APK에 포함. 모델 원본: https://storage.googleapis.com/download.tensorflow.org/models/tflite/mobilenet_v1_1.0_224_quant_and_labels.zip
