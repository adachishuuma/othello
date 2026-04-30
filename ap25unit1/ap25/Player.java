package ap25;

// 抽象クラス: 共通のプレイヤー基盤クラス
public abstract class Player {
  String name;
  Color color;
  Board board;

  // コンストラクタで名前と色を設定
  public Player(String name, Color color) {
    this.name = name;
    this.color = color;
  }

  public void setBoard(Board board) {
    this.board = board;
  } // 現在の盤面を設定するメソッド

  public Color getColor() {
    return this.color;
  }  // プレイヤーの色を返す


  public String toString() {
    return this.name;
  }  // プレイヤー名を文字列として返す


  public Move think(Board board) {
    return null;
  }  // 思考処理（プレイヤーが次の手を選ぶ）→サブクラスでオーバーライドする
}
