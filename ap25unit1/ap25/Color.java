package ap25;

import java.util.Map;

public enum Color {
  BLACK(1),
  WHITE(-1),
  NONE(0),
  BLOCK(3);

  static Map<Color, String> SYMBOLS = Map.of(BLACK, "o", WHITE, "x", NONE, " ", BLOCK, "#");
  // 各 Color に対応する文字列を定義しています。

  // BLACK → "o"（黒石）

  // WHITE → "x"（白石）

  // NONE → " "（空白）

  // BLOCK → "#"（ブロックマス）
  private int value; // 色に対応する数値（スコア計算やロジック用）
  //コンストラクタ：列挙型に数値を割り当てる
  private Color(int value) {
    this.value = value;

  }
  // 数値を取得する（スコア計算などに使用）
  public int getValue() {
    return this.value;//色に割り当てられた数値を返す。


  }

  public Color flipped() {
    switch (this) {
      case BLACK:
        return WHITE;
      case WHITE:
        return BLACK;//色を反転（黒↔白）するメソッド。
      default:
        return this;//NONE や BLOCK はそのまま返します。
    }
  }

  public String toString() {
    return SYMBOLS.get(this);//Color を文字（"o", "x", " ", "#"）に変換。
  }

  public Color parse(String str) {
    return Map.of("o", BLACK, "x", WHITE).getOrDefault(str, NONE);//文字列 "o" や "x" を Color に変換する。
  }
}
