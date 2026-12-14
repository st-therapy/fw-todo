# DB設計書

## 1. 文書の目的

この文書は、やること管理アプリがデータを保存する方法を定めます。DB（データを保存・検索する仕組み）には MySQL を使い、テーブル（データを行ごとに保存する場所）は `todos` の1つだけにします。

## 2. テーブル一覧

| テーブル名 | 役割 |
|---|---|
| `todos` | やること1件ごとの内容と、登録・更新日時を保存する |

1行がやること1件を表します。利用者は1人で、ログインや利用者情報の保存はありません。

## 3. `todos` テーブル定義

| カラム名 | 型 | NULL | 既定値・自動設定 | 内容 |
|---|---|---|---|---|
| `id` | `BIGINT` | 不可 | 1から自動採番 | 1件を区別する番号。主キー（行を一意に見分ける列） |
| `title` | `VARCHAR(255)` | 不可 | なし | やること |
| `detail` | `VARCHAR(255)` | 可 | なし | メモ |
| `category` | `VARCHAR(255)` | 不可 | なし | ジャンル。指定された5種類のいずれか |
| `priority` | `INT` | 不可 | `2` | 優先度。`1`＝高、`2`＝中、`3`＝低 |
| `due_date` | `DATE` | 可 | なし | 期限 |
| `completed` | `BOOLEAN` | 不可 | `FALSE`（未完了） | 済みかどうか。`TRUE`＝完了、`FALSE`＝未完了 |
| `created_at` | `DATETIME` | 不可 | 登録時の日時を自動設定 | 登録した日時 |
| `updated_at` | `DATETIME` | 不可 | 登録時と更新時に自動設定 | 最後に直した日時 |

`id`、`created_at`、`updated_at` は利用者の入力対象ではありません。

### 3.1 ジャンルの値

`category` に保存できる値は次の5つです。自由入力にはせず、アプリ側で選択肢を制限します。

- デザイン
- マーケティング
- プログラミング
- 資格
- 就職活動

### 3.2 優先度・完了状態の値

| カラム | 保存値 | 表示する言葉 |
|---|---:|---|
| `priority` | `1` / `2` / `3` | 高 / 中 / 低 |
| `completed` | `TRUE` / `FALSE`（MySQLではそれぞれ `1` / `0` として扱われる） | 完了 / 未完了 |

## 4. 要件とカラムの対応

| 要件・機能 | 対応するカラム | 使い方 |
|---|---|---|
| やることを登録・一覧表示・編集 | `title` | やることの名前を保存・表示する |
| メモを登録・編集 | `detail` | 任意のメモを保存する |
| ジャンルで表示・絞り込み | `category` | 5種類から選んだ値を保存し、選択値と完全一致で絞り込む |
| 優先度を表示 | `priority` | `1`／`2`／`3` を高／中／低に対応させる |
| 期限を表示・期限順に並び替え | `due_date` | 期限を保存し、近い順または遠い順に並べ替える。未入力は `NULL`（値なし） |
| 完了状態を表示・編集 | `completed` | 未完了を既定値とし、完了／未完了を保存する |
| 登録データを識別し、編集・削除対象を指定 | `id` | 各行に重複しない番号を付ける |
| 登録・最終更新の日時を保持 | `created_at`, `updated_at` | MySQLが日時を自動で設定・更新する |
| 名前の一部を含むデータで検索 | `title` | 検索語を含む `title` を抽出する |

登録・編集・削除の操作記録は、要件上、操作の種類と対象 `id` のみを1行ずつ記録します。`title` と `detail` は記録しません。この記録はアプリのログ（処理の記録）として扱い、テーブルは `todos` の1つだけとします。

## 5. テーブル作成SQL（DDL）

DDL（テーブルの形を作るSQL）は次のとおりです。

```sql
CREATE TABLE todos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    detail VARCHAR(255) NULL,
    category VARCHAR(255) NOT NULL,
    priority INT NOT NULL DEFAULT 2,
    due_date DATE NULL,
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT chk_todos_category CHECK (category IN (
        'デザイン',
        'マーケティング',
        'プログラミング',
        '資格',
        '就職活動'
    )),
    CONSTRAINT chk_todos_priority CHECK (priority IN (1, 2, 3))
);
```

`NOT NULL` は「空の値を許さない」、`AUTO_INCREMENT` は「番号を自動で1ずつ増やす」、`DEFAULT` は「値を指定しないときの初期値」です。`CHECK` は指定した値だけを許す制約（データの範囲を守る決まり）です。アプリの入力画面でも必須項目とジャンルをチェックします。

## 6. 設計上の補足

- `title` と `detail` の最大長は仕様どおり255文字です。空白だけの入力を空欄として扱うルールはアプリ側の入力チェックで適用します。
- `due_date` は任意なので、期限なしは `NULL` で表します。
- ページ分け、削除データの復元、完了日時、ログイン・利用者情報、添付ファイル用のカラムやテーブルは設けません。
- 画面ごとの配置や見た目は、このDB設計書の対象外です。
