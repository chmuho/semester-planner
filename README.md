# 학기 노트

[포트폴리오](https://chmuho.github.io/#semester)에서 학기별 성적과 일정 관리 과정을 확인할 수 있습니다.

Java와 SQLite로 만든 Android 학사 관리 과제의 공개 개정판입니다. 수업에서 만들었던 1·2학기별 성적표, 과목 등록·수정·삭제, 일정 관리와 채용 사이트 연결을 유지하면서 화면과 데이터 계층을 다시 작성했습니다.

## 달라진 점

- 두 학기의 화면과 테이블을 합치고 학기 번호와 과목명으로 중복 등록을 제한했습니다.
- 기존 과목별 단순 평균을 학점 가중평균으로 바꿨습니다. 4.5점 만점에 1~6학점인 과목을 등록합니다. 전공 과목을 따로 집계하며 대상 과목이 없으면 대시를 표시합니다.
- 날짜별 메모를 여러 개 보관할 수 있습니다. 채용 사이트는 외부 브라우저로 연결합니다.
- 원본 사진과 개인 성적은 포함하지 않았습니다. 이전 과제와 별개 앱이므로 기존 DB를 자동으로 가져오지 않습니다.

## 실행과 테스트

Android Studio에서 이 폴더를 열고 JDK 17, Gradle 8.7, Android SDK 34로 app을 실행합니다. 래퍼 없이 설치된 Gradle을 사용합니다. 최소 API는 23입니다.

```sh
gradle :app:assembleDebug
gradle :app:connectedDebugAndroidTest
```

테스트에는 데이터가 없는 전용 에뮬레이터를 사용하세요. [GitHub Actions](https://github.com/chmuho/semester-planner/actions)에서 APK 빌드와 API 34 에뮬레이터 테스트를 실행하고, 예시 데이터로 채운 화면을 결과물에 저장합니다.

[성적 계산과 저장](app/src/main/java/dev/muho/semester/DBHelper.java) / [앱 화면](app/src/main/java/dev/muho/semester/MainActivity.java) / [테스트 코드](app/src/androidTest/java/dev/muho/semester/PlannerTest.java)
