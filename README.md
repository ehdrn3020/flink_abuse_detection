## 파일 구조
```aiignore
  flink_abuse_detection/
  ├── settings.gradle
  ├── build.gradle
  ├── session-common/
  │   ├── build.gradle
  │   └── src/main/java/com/dgk/session/
  │       ├── model/
  │       ├── parser/
  │       ├── function/
  │       ├── config/
  │       └── filter/
  │
  └── abuse-users-detection/
      ├── build.gradle
      └── src/main/java/com/dgk/abuse/
          └── AbuseUsersDetectionJob.java
```