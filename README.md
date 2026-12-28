# 달밤 점방

사주, 관상, 손금을 골라 보는 안드로이드 앱. 모든 풀이는 폰 안에서 하고 인터넷 권한이 없다.

- `app/src/main/java/com/dalbam/jeombang/core`: 만세력(절기, 음력, 대운) 계산과 풀이 글
- `app/src/main/java/com/dalbam/jeombang/ui`: 화면 (Jetpack Compose)
- `art`: 그림 원본과 GPT 요청문. `python3 art/build.py`로 안드로이드 벡터를 만든다
- `store`: Play 스토어 등록 글과 그림
- `docs/privacy.html`: 개인정보처리방침

## 빌드

Android SDK와 JDK 17 이상이 필요하다.

```
./gradlew testDebugUnitTest        # 계산, 화면 테스트 (화면은 app/build/screens에 저장)
./gradlew connectedDebugAndroidTest # 기기를 연결해 얼굴 인식 테스트
./gradlew bundleRelease            # 스토어에 올릴 app-release.aab
```

서명하려면 루트에 `keystore.properties`(storeFile, storePassword, keyAlias, keyPassword)를 둔다. 이 파일과 키는 저장소에 올리지 않는다.

업데이트할 때마다 `app/build.gradle.kts`의 `versionCode`를 1씩 올린다.
