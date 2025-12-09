# VSCode Android 개발 환경 설정 가이드

## 1. 개요

VSCode에서 Android 앱을 개발하고 에뮬레이터를 실행하는 방법을 안내합니다.

> **참고**: Android Studio를 주 IDE로 사용하고, VSCode는 보조 개발 환경으로 활용합니다.

---

## 2. 사전 요구사항

### 2.1 필수 설치 항목

| 항목 | 버전 | 다운로드 |
|------|------|----------|
| JDK | 17 이상 | [Adoptium](https://adoptium.net/) |
| Android Studio | 2023.1.1+ | [다운로드](https://developer.android.com/studio) |
| VSCode | 최신 | [다운로드](https://code.visualstudio.com/) |

### 2.2 Android Studio에서 설정 (최초 1회)

Android Studio가 설치되어 있어야 SDK와 에뮬레이터를 사용할 수 있습니다.

```
1. Android Studio 실행
ㅇ3. SDK Platforms 탭:
   - Android 14.0 (API 34) 설치
   - Android 8.0 (API 26) 설치

4. SDK Tools 탭:
   - Android SDK Build-Tools
   - Android Emulator
   - Android SDK Platform-Tools
   - Google Play services

5. AVD Manager로 에뮬레이터 생성 (Tools > Device Manager)
   - Pixel 6 또는 유사 디바이스 선택
   - System Image: API 34 선택
```

---

## 3. 환경 변수 설정

### 3.1 Windows

```powershell
# 시스템 환경 변수 추가 (관리자 권한)

# ANDROID_HOME 설정
setx ANDROID_HOME "C:\Users\{사용자명}\AppData\Local\Android\Sdk" /M

# Path에 추가
setx PATH "%PATH%;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\emulator" /M

# JAVA_HOME 설정
setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot" /M
```

### 3.2 환경 변수 확인

PowerShell에서 확인:
```powershell
echo $env:ANDROID_HOME
echo $env:JAVA_HOME
adb version
emulator -list-avds
```

---

## 4. VSCode 확장 프로그램 설치

### 4.1 필수 확장

| 확장 | 설명 |
|------|------|
| **Extension Pack for Java** | Java 개발 필수 |
| **Gradle for Java** | Gradle 빌드 지원 |
| **Android** | Android 개발 지원 |
| **Android iOS Emulator** | 에뮬레이터 실행 |

### 4.2 설치 명령

```bash
# 터미널에서 설치
code --install-extension vscjava.vscode-java-pack
code --install-extension vscjava.vscode-gradle
code --install-extension nickmillerdev.android-studio
code --install-extension nickmillerdev.android-ios-emulator
```

### 4.3 추가 권장 확장

| 확장 | 설명 |
|------|------|
| XML | XML 편집 지원 |
| XML Tools | XML 포맷팅 |
| Material Icon Theme | 파일 아이콘 |
| GitLens | Git 히스토리 |

---

## 5. VSCode 설정

### 5.1 settings.json 설정

`Ctrl + Shift + P` > `Preferences: Open Settings (JSON)` 선택 후 추가:

```json
{
    // Java 설정
    "java.configuration.runtimes": [
        {
            "name": "JavaSE-17",
            "path": "C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.x-hotspot",
            "default": true
        }
    ],
    "java.jdt.ls.java.home": "C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.x-hotspot",

    // Android 설정
    "android.androidHome": "C:\\Users\\{사용자명}\\AppData\\Local\\Android\\Sdk",

    // Gradle 설정
    "java.import.gradle.java.home": "C:\\Program Files\\Eclipse Adoptium\\jdk-17.0.x-hotspot",
    "java.import.gradle.wrapper.enabled": true,

    // 에디터 설정
    "editor.formatOnSave": true,
    "files.autoSave": "afterDelay",

    // XML 포맷팅
    "xml.format.enabled": true
}
```

### 5.2 프로젝트별 설정 (.vscode/settings.json)

프로젝트 루트에 `.vscode` 폴더를 만들고 `settings.json` 생성:

```json
{
    "java.project.sourcePaths": [
        "app/src/main/java"
    ],
    "java.project.outputPath": "app/build",
    "java.configuration.updateBuildConfiguration": "automatic"
}
```

---

## 6. 에뮬레이터 실행

### 6.1 명령줄에서 실행

```bash
# 사용 가능한 에뮬레이터 목록 확인
emulator -list-avds

# 에뮬레이터 실행
emulator -avd Pixel_6_API_34

# 백그라운드 실행
emulator -avd Pixel_6_API_34 -no-snapshot-load &
```

### 6.2 VSCode에서 실행

1. `Ctrl + Shift + P` 입력
2. `Emulator: Launch Android Emulator` 선택
3. 실행할 에뮬레이터 선택

### 6.3 연결된 디바이스 확인

```bash
adb devices
```

---

## 7. 앱 빌드 및 설치

### 7.1 Gradle 빌드 (터미널)

```bash
# 프로젝트 디렉토리로 이동
cd client/parent-app

# 디버그 빌드
./gradlew assembleDebug

# 릴리즈 빌드
./gradlew assembleRelease

# 클린 후 빌드
./gradlew clean assembleDebug
```

### 7.2 앱 설치

```bash
# APK 설치
adb install app/build/outputs/apk/debug/app-debug.apk

# 기존 앱 덮어쓰기 설치
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### 7.3 VSCode Tasks 설정

`.vscode/tasks.json` 생성:

```json
{
    "version": "2.0.0",
    "tasks": [
        {
            "label": "Build Debug APK",
            "type": "shell",
            "command": "./gradlew assembleDebug",
            "group": {
                "kind": "build",
                "isDefault": true
            },
            "problemMatcher": []
        },
        {
            "label": "Install Debug APK",
            "type": "shell",
            "command": "adb install -r app/build/outputs/apk/debug/app-debug.apk",
            "dependsOn": "Build Debug APK",
            "problemMatcher": []
        },
        {
            "label": "Clean Project",
            "type": "shell",
            "command": "./gradlew clean",
            "problemMatcher": []
        },
        {
            "label": "Run Emulator",
            "type": "shell",
            "command": "emulator -avd Pixel_6_API_34",
            "isBackground": true,
            "problemMatcher": []
        }
    ]
}
```

사용 방법:
- `Ctrl + Shift + B`: 기본 빌드 실행
- `Ctrl + Shift + P` > `Tasks: Run Task` > 원하는 작업 선택

---

## 8. 디버깅

### 8.1 launch.json 설정

`.vscode/launch.json` 생성:

```json
{
    "version": "0.2.0",
    "configurations": [
        {
            "type": "android",
            "request": "launch",
            "name": "Android Debug",
            "appSrcRoot": "${workspaceFolder}/app/src/main",
            "apkFile": "${workspaceFolder}/app/build/outputs/apk/debug/app-debug.apk",
            "adbPort": 5037
        },
        {
            "type": "android",
            "request": "attach",
            "name": "Android Attach",
            "appSrcRoot": "${workspaceFolder}/app/src/main",
            "adbPort": 5037,
            "processId": "${command:PickAndroidProcess}"
        }
    ]
}
```

### 8.2 Logcat 확인

```bash
# 모든 로그 확인
adb logcat

# 앱 로그만 필터링
adb logcat | grep "com.seniorcare"

# 특정 태그 필터링
adb logcat -s "SeniorCare"

# 에러만 표시
adb logcat *:E
```

---

## 9. 자주 사용하는 ADB 명령어

### 9.1 디바이스 관리

```bash
# 연결된 디바이스 목록
adb devices

# 특정 디바이스 지정
adb -s emulator-5554 shell

# 에뮬레이터 종료
adb emu kill
```

### 9.2 앱 관리

```bash
# 앱 설치
adb install app.apk

# 앱 삭제
adb uninstall com.seniorcare.parent

# 앱 데이터 삭제
adb shell pm clear com.seniorcare.parent

# 실행 중인 앱 강제 종료
adb shell am force-stop com.seniorcare.parent
```

### 9.3 파일 전송

```bash
# PC → 디바이스
adb push local_file.txt /sdcard/

# 디바이스 → PC
adb pull /sdcard/remote_file.txt ./
```

### 9.4 스크린샷/화면 녹화

```bash
# 스크린샷
adb shell screencap /sdcard/screenshot.png
adb pull /sdcard/screenshot.png ./

# 화면 녹화 (최대 3분)
adb shell screenrecord /sdcard/recording.mp4
```

---

## 10. 문제 해결

### 10.1 Gradle Sync 실패

```bash
# Gradle 캐시 삭제
./gradlew --stop
rm -rf ~/.gradle/caches

# Wrapper 재다운로드
./gradlew wrapper --gradle-version 8.4
```

### 10.2 에뮬레이터가 시작되지 않음

```bash
# 에뮬레이터 상태 확인
emulator -list-avds

# 콜드 부팅 시도
emulator -avd Pixel_6_API_34 -no-snapshot

# GPU 모드 변경
emulator -avd Pixel_6_API_34 -gpu swiftshader_indirect
```

### 10.3 ADB 연결 문제

```bash
# ADB 서버 재시작
adb kill-server
adb start-server

# 특정 포트로 재시작
adb -P 5038 start-server
```

### 10.4 Java 버전 충돌

```powershell
# 현재 Java 버전 확인
java -version

# JAVA_HOME 확인
echo $env:JAVA_HOME

# Gradle이 사용하는 Java 확인
./gradlew --version
```

---

## 11. 유용한 단축키

### VSCode 단축키

| 단축키 | 기능 |
|--------|------|
| `Ctrl + Shift + B` | 빌드 |
| `F5` | 디버그 시작 |
| `Ctrl + Shift + P` | 명령 팔레트 |
| `Ctrl + `` ` | 터미널 열기 |
| `Ctrl + Shift + F` | 전체 검색 |
| `Ctrl + P` | 파일 검색 |

---

## 12. 추천 워크플로우

```
1. Android Studio에서 프로젝트 생성/초기 설정
2. VSCode로 프로젝트 열기
3. 터미널에서 에뮬레이터 실행
4. VSCode에서 코드 작성
5. Ctrl + Shift + B로 빌드
6. Tasks로 APK 설치
7. Logcat으로 디버깅
```

---

## 13. 참고 자료

- [Android 개발자 문서](https://developer.android.com/docs)
- [Gradle 사용자 가이드](https://docs.gradle.org/current/userguide/userguide.html)
- [ADB 명령어 레퍼런스](https://developer.android.com/studio/command-line/adb)
