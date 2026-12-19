# Android_CustomRentalAPP

定制化找房租房 Android Demo App。

## 环境要求

- Android Studio（支持 AGP 8.5+）
- JDK 17
- Android SDK 34（`minSdk 24`, `targetSdk 34`）

## 本地配置

在项目根目录创建或编辑 `local.properties`（参考 `local.properties.example`），填入百度地图开放平台申请的 API Key：

```properties
BAIDU_MAP_API_KEY=你的百度地图API_KEY
```

## 构建命令

```bash
./gradlew assembleDebug
```
