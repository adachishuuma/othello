# Othello (Reversi) - Java

Javaで作成したオセロ（リバーシ）ゲームです。  
盤面管理・合法手判定・石の反転処理などの基本機能をクラス設計し、プレイヤー同士の対戦を行えるように実装しました。

本プログラムでは、ランダムに手を選択するプレイヤーだけでなく、自作プレイヤー（AI）を作成して対戦させることも可能です。  
`MyPlayer.java` に戦略を追加することで、より強いAIを実装できます。

---

## 主な機能

- オセロ盤面の管理（石の配置・更新）
- 合法手の判定
- 石をひっくり返す処理
- ターン制のゲーム進行
- ランダムプレイヤーとの対戦
- 自作AIプレイヤーの実装・対戦が可能

---

## 使用技術

- Java

---

## ディレクトリ構成
othello-main/
├── ap25unit1/
│ ├── ap25/
│ │ ├── Board.java
│ │ ├── Color.java
│ │ ├── Move.java
│ │ └── Player.java
│ └── myplayer/
│ ├── MyBoard.java
│ ├── MyBoardFormatter.java
│ ├── MyGame.java
│ ├── MyPlayer.java
│ └── RandomPlayer.java
└── README.md


- `ap25/` : オセロの基本機能（盤面管理、合法手判定、石の反転処理など）
- `myplayer/` : ゲーム実行クラス、ランダムプレイヤー、自作プレイヤー（AI）など

## コンパイル方法

プロジェクト内の `ap25unit1` フォルダに移動し、以下を実行します。

```bash
cd ap25unit1
javac ap25/*.java myplayer/*.java
