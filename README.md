# AlarmApp

時刻を選んでボタンを押すだけの、シンプルな Android のアラームアプリです。

## 制作の分担
- **私(作者)**:Android Studio で画面・アラームの予約・通知までを作成し、実機で動作確認
- **生成AI(Claude)**:コードの見直し、テストの追加(6件)、文字の整理、README

## できること
- 24時間表示のホイールで時刻を選び、「アラームをセット」で予約する
- すでに過ぎた時刻を選んだときは、翌日の同じ時刻に予約する
- 時刻になると通知(音とバイブ)でお知らせし、通知を押すとアプリが開く
- 「解除」で予約を取り消す

## 使った技術
| 項目 | 内容 |
|---|---|
| 言語 | Java 11 |
| 画面 | XML レイアウト(TimePicker、Button、TextView) |
| 予約 | `AlarmManager.setExactAndAllowWhileIdle`(省電力中でも指定した時刻に動く) |
| 通知 | `NotificationChannel` と `NotificationCompat`、`BroadcastReceiver` |
| 権限 | `POST_NOTIFICATIONS`(Android 13 以降は起動時に許可を求める)、`USE_EXACT_ALARM`、`VIBRATE` |
| 対応 | Android 8.0(API 26)以上、targetSdk 37 |
| ビルド | Gradle 9.5、Android Gradle Plugin 9.3 |

## ファイル
| ファイル | 役目 |
|---|---|
| `app/src/main/java/com/example/alarmapp/MainActivity.java` | 画面、通知チャンネルの作成、アラームの予約と解除 |
| `app/src/main/java/com/example/alarmapp/AlarmReceiver.java` | 時刻になったときに通知を出す |
| `app/src/main/res/layout/activity_main.xml` | 画面の部品の並び |
| `app/src/main/AndroidManifest.xml` | 権限とレシーバーの登録 |

## テスト
次に鳴らす時刻の計算(`MainActivity.nextTrigger`)を、6つのケースで確かめています。今日のまだ来ていない時刻、過ぎた時刻、ちょうど今の時刻、同じ分の途中、大みそかから元日へのまたぎ、秒をそろえる処理です。

```
./gradlew testDebugUnitTest
```

## 動かし方
1. Android Studio でこのフォルダを開く
2. エミュレーターか実機を選んで「Run」を押す
3. 最初に出る通知の許可で「許可」を押す

## これから足したいこと
- 端末を再起動してもアラームが残るようにする(今は再起動で予約が消える)
- 通知ではなく、全画面とアラーム音で起こす
- 複数のアラームと、曜日ごとの繰り返し
