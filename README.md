# 空模様 (Soramoyou)

Kotlin + Jetpack Compose で作られた、日本向けの天気予報 Android アプリです。日本国内は気象庁の予報、海外は Open-Meteo の予報を表示します。

## 機能

- 現在地の天気表示（位置情報権限を許可した場合）
- 現在の天気（Lottie アニメーション）、気温、体感温度、最高/最低気温、降水確率
- 時間ごとの予報（24時間）と週間予報（7日間）
- 風速・風向（16方位）、湿度、日の出・日の入りの表示
- 地名検索によるお気に入り地点の追加・削除
- 前回表示した地点の記憶
- 引っ張って更新（Pull to Refresh）
- ホーム画面ウィジェット（地点名・天気・気温、更新ボタン）

## 技術スタック

- Kotlin 2.0.21 / Jetpack Compose（BOM 2024.12.01）/ Material 3
- AGP 8.7.3 / Gradle 8.9 / JDK 17 / minSdk 26 / targetSdk・compileSdk 35
- Lottie Compose 6.6.0
- Coil 2.7.0（coil-compose, coil-svg）
- Google Play Services Location 21.3.0
- Kotlin Coroutines 1.9.0
- HTTP は HttpURLConnection、JSON は org.json
- お気に入り等は SharedPreferences に保存
- ウィジェットは RemoteViews 方式

## ビルド手順

1. リポジトリを clone します。
2. clone したディレクトリで、Gradle Wrapper を一度生成します（wrapper jar は同梱していません）。

   ```
   gradle wrapper --gradle-version 8.9
   ```

3. Android Studio でプロジェクトを開き、Gradle Sync 後に実行します。

   コマンドラインの場合: `./gradlew assembleDebug` / `./gradlew testDebugUnitTest`

## データ出典

- 気象庁 防災情報XML・天気予報データ（https://www.jma.go.jp/）
- Open-Meteo（https://open-meteo.com/）の Forecast API / Geocoding API

## アイコン・アニメーション

天気アイコンおよびアニメーションは Bas Milius 氏による Meteocons（MIT ライセンス）を使用しています。ライセンス文は `app/src/main/assets/LICENSE-Meteocons.txt` に同梱しています。

## 制作について

このアプリは Claude Sonnet 5.5 が Anthropic API 経由で実装し、Muse が検証・push しました。
