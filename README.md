# Multi Page Barrel

![Multi Page Barrel storage screen](docs/images/barrel-screen.png)

Multi Page Barrel adds a compact storage barrel with 10 pages, giving you space for up to **1,170 stacks** of items in a single block.

## Features

- **10 storage pages:** Store 117 stacks per page.
- **Sorting:** Organize all pages by Minecraft's internal item ID and combine compatible stacks.
- **Quick transfer:** Shift-click items into the barrel. If the current page is full, the next page is used.
- **Automation:** Pipes and other compatible systems can access all pages.
- **Languages:** English and Japanese.

## Configuration

Set `pages = 10` (1–10, default 10) in `saves/<world>/serverconfig/multipage-server.toml`, or `world/serverconfig/multipage-server.toml` on a dedicated server. Stop the world or server before editing and restart it afterwards. **Reducing the page count permanently deletes items in removed pages as each barrel loads.** They cannot be recovered by increasing the page count again; back up the world first. Barrels in unloaded chunks are processed when those chunks load.

## Crafting

Place four diamond blocks in the corners and four chests on the sides of a crafting table. Leave the center empty.

![Multi Page Barrel crafting recipe](docs/images/recipe.png)

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.248 or newer

Basic functionality has been tested in-game. Some interactions and compatibility with other mods may not yet be fully verified. Back up your world before use.

## Build and license

Build with JDK 21 using `./gradlew build`. The `headlessChecks` task tests storage logic without launching Minecraft.

This mod is licensed under MIT. The NeoForge MDK template is covered by `TEMPLATE_LICENSE.txt`.

Created with AI (OpenAI Codex).

This independent implementation was inspired by [Multi Page Chest](https://www.curseforge.com/minecraft/mc-mods/multi-page-chest). Thank you to CubeX2 for the inspiration!

---

# マルチページバレル

Multi Page Barrelは、1つのブロックに最大**1,170スタック**のアイテムを収納できる、10ページ式の大容量バレルを追加するMODです。

## 主な機能

- **10ページの収納：** 1ページに117スタックを収納できます。
- **整理機能：** 全ページのアイテムをMinecraftの内部ID順に並べ替え、同じアイテムのスタックをまとめます。
- **素早い収納：** Shiftクリックでアイテムを収納。現在のページがいっぱいの場合は次のページを使用します。
- **自動化対応：** パイプなどの対応する搬送システムから、全ページにアクセスできます。
- **言語：** 日本語・英語に対応。

## 設定

`saves/<ワールド名>/serverconfig/multipage-server.toml` の `pages = 10` でページ数を1～10に変更できます（デフォルトは10）。専用サーバーでは `world/serverconfig/multipage-server.toml` を編集します。設定変更後はワールドまたはサーバーを再起動してください。

**ページ数を減らすと、設定数を超えたページのアイテムは各バレルの読み込み時に完全に消去されます。** ページ数を戻しても復元されないため、変更前にワールドをバックアップしてください。未読み込みチャンク内のバレルは、そのチャンクが読み込まれたときに処理されます。編集前にワールドまたはサーバーを停止し、変更後に再起動してください。

## レシピ

作業台の四隅にダイヤモンドブロック、上下左右にチェストを置きます。中央は空けてください。

![マルチページバレルのレシピ](docs/images/recipe.png)

## 必要な環境

- Minecraft 1.21.1
- NeoForge 21.1.248以降

基本的な動作はゲーム内で確認済みです。一部の操作や他MODとの互換性は、まだ十分に確認できていない場合があります。使用前にワールドをバックアップしてください。

## ビルドとライセンス

JDK 21を使い、`./gradlew build` でビルドします。`headlessChecks` タスクはMinecraftを起動せずに収納処理を検証します。

本MODはMITライセンスです。NeoForge MDKのテンプレートには `TEMPLATE_LICENSE.txt` が適用されます。

AI（OpenAI Codex）を使用して作成しました。

このMODは、[Multi Page Chest](https://www.curseforge.com/minecraft/mc-mods/multi-page-chest)に着想を得た独自実装です。素敵なアイデアを生み出してくださったCubeX2さんに感謝します。
