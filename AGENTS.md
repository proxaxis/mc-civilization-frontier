# AGENTS.md

## Markdown 記述ルール

このリポジトリ内の Markdown ファイルを書く・編集する時は、以下のルールに従うこと.

* 太字 `**` は基本使わない
* 中黒 `・` は `、` や `または` で代用する
* 句点 `。` は使用せず `. ` を使う(後ろに空白)
* 鉤括弧 `「」` は使用せず ` "" ` を使う(前後に空白)
* 括弧は `()`、句読点は `、` で統一する

### 構成

* クライアント側: BCN mod (`bcn-0.1.0.jar`) がクライアント起動時に HTTP 制御エンドポイントを `0.0.0.0:25580` で待受する (`POST /call` に `{"tool": ..., "args": ...}` を投げる. `GET /ping` で疎通確認). サーバー側では動作しない
* ブリッジ: `/ws/tools/mc_bridge.py` が stdio MCP サーバーとして `.devin/mcp_config.local.json` に登録済み. 各ツール呼出を `http://192.168.2.248:25580/call` へ転送する
* 対象ホストは環境変数 `MC_HOST`, `MC_PORT` で変更可. `MC_TOKEN` とクライアント側 JVM 引数 `-Dbcn.mcp.token` を一致させれば簡易認証も可
* 無効化はクライアント側 JVM 引数 `-Dbcn.mcp=false`

### 利用可能ツール

* `status`: 座標, 視点, HP, 視線先ブロックまたはエンティティ, gamemode, 接続先サーバーを返す
* `screenshot`: 現在の視点を PNG で返す. 見た目確認の主手段
* `say`: チャット送信. `/` 始まりならコマンドとして実行される (`/give`, `/tp`, `/gamemode` 等)
* `look`: `yaw` (0=南, 90=西, -90=東, ±180=北) と `pitch` (-90=上, 90=下) で視点を設定
* `press`: キーを `ms` ミリ秒押して離す. 対象は `forward`, `back`, `left`, `right`, `jump`, `sneak`, `sprint`, `use`, `attack`, `drop`, `swap_offhand`, `pick_block`
* `key`: キーの押下状態を `down` 真偽値で明示制御. 連続移動向き
* `hotbar`: ホットバースロット 0 から 8 を選択
* `inventory`: インベントリ内容と選択スロットを返す

### 使い方の注意

* クライアントが未起動または未接続だとツールは `client unreachable` を返す
* ブロック設置は `hotbar` で対象を選び, `look` で狙い, `press` で `use` を押す手順
* 採掘は `attack` を長め (`ms` 数百以上) に押す
* GUI 操作 (チェストの中身を開く等) は未対応. コマンドは `say` で代替する
* 前提としてユーザー側で Windows ファイアウォールの受信 TCP 25580 許可が必要

### スペル巻物の使い方

* 巻物を右クリすると直接発動するのではなく, 専用スペルスロットに登録される
* 発動は武器 (杖など) を持った状態でキー `2` を押す
* 検証時に「右クリしても何も起きない」のは正常動作で, スロット登録完了を意味する

## ビルド・検証環境 (このホスト)

* BCN mod のビルド: `cd app && JAVA_HOME=/home/ubuntu/jdk25 /home/ubuntu/gradle-9.8.0/bin/gradle build` (Loom 1.19.3 は Gradle 9.8+ と JVM 25 必須. 出力は `app/build/libs/bcn-0.1.0.jar` → `resources/mods/bcn-0.1.0.jar` へコピーして反映)
* テストサーバ: `docker compose -f docker-compose.development.yml up -d testserver` (itzg/minecraft-server, RCON `docker exec mc_civilization_frontier_testserver rcon-cli ...` パスワード devpassword, MC ポート 25566)
* `resources/config/` は `/config` (COPY_CONFIG_SRC) へ、`resources/datapacks/` は `/dp` へ ro マウントし entrypoint で `/data` 配下へコピーする構成 (`/data` 直下への bind mount は中間 dir が root 所有になり起動失敗するため禁止)
* リソース共有ファイルへの追記は `tools/fragments/task-*.json` に書き `python3 tools/merge_fragments.py` で本体へ merge (lang/tags/processing)
