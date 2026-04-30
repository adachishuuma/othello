package ap25;

import static ap25.Board.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Move {
  public final static int PASS = -1;//PASS：パス（置けないのでスキップ）
  final static int TIMEOUT = -10;//TIMEOUT：時間切れ
  final static int ILLEGAL = -20;//ILLEGAL：反則手
  final static int ERROR = -30;//ERROR：エラー（システム上の異常など）

  int index;
  Color color;
// Moveの生成を簡単にするためのメソッド
// 指定した盤面の位置と色に対応する Move インスタンスを作成するファクトリメソッド
  public static Move of(int index, Color color) {
    // Move クラスのコンストラクタを呼び出して新しいオブジェクトを返す
    return new Move(index, color);
  }
// "a1" や "c4" などの文字列位置と色を指定して Move を生成
  public static Move of(String pos, Color color) {
    return new Move(parseIndex(pos), color);
  }
// パス（手を打たない）の Move を生成
  public static Move ofPass(Color color) {
    return new Move(PASS, color);
  }
// タイムアウトによる Move を生成
  public static Move ofTimeout(Color color) {
    return new Move(TIMEOUT, color);
  }
// 反則による Move を生成
  public static Move ofIllegal(Color color) {
    return new Move(ILLEGAL, color);
  }
// エラー時の Move を生成
  public static Move ofError(Color color) {
    return new Move(ERROR, color);
  }
  // コンストラクタ（インデックスと色を指定）
  public Move(int index, Color color) {
    this.index = index;
    this.color = color;
  }
  // 盤面インデックスを取得
  public int getIndex() {
    return this.index;
  }
  // 行番号を取得（0～5）
  public int getRow() {
    return this.index / SIZE;
  }
    // 列番号を取得（0～5）
  public int getCol() {
    return this.index % SIZE;
  }
  // 色を取得
  public Color getColor() {
    return this.color;
  }
  // ハッシュコードの生成（HashMap等で使用）
  public int hashCode() {
    return Objects.hash(this.index, this.color);
  }
  // 同じ位置・色の Move 同士を等しいと判定する
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    Move other = (Move) obj;
    return this.index == other.index && this.color == other.color;
  }
  // 色が NONE かどうか判定
  public boolean isNone() {
    return this.color == Color.NONE;
  }
  // index が PASS（-1）以上なら合法手とする
  public boolean isLegal() {
    return this.index >= PASS;
  }
  // パス手かどうか判定
  public boolean isPass() {
    return this.index == PASS;
  }
  // 反則（パスより小さい定数）かどうか判定
  public boolean isFoul() {
    return this.index < PASS;
  }
  // タイムアウトかどうか判定
  public boolean isTimeout() {
    return this.index == TIMEOUT;
  }
  // 反則かどうか判定
  public boolean isIllega() {
    return this.index == ILLEGAL;
  }
  // エラーかどうか判定
  public boolean isError() {
    return this.index == ERROR;
  }
  // 色を反転（BLACK ↔ WHITE）した新しい Move を返す
  public Move flipped() {
    return new Move(this.index, this.color.flipped());
  }
  // 指定した色に変更した Move を返す
  public Move colored(Color color) {
    return new Move(this.index, color);
  }
  // 指定された col,row が盤面上にあるか判定（0〜5）
  public static boolean isValid(int col, int row) {
    return 0 <= col && col < SIZE && 0 <= row && row < SIZE;
  }
  // dist マス分離れた8方向のオフセットを返す（↑↗→↘↓↙←↖）
  static int[][] offsets(int dist) {
    return new int[][] {
        { -dist, 0 }, { -dist, dist }, { 0, dist }, { dist, dist },
        { dist, 0 }, { dist, -dist }, { 0, -dist }, { -dist, -dist } };
  }
  // 指定位置 k の周囲8マスのインデックスを返す
  public static List<Integer> adjacent(int k) {
    var ps = new ArrayList<Integer>();
    int col0 = k % SIZE, row0 = k / SIZE;

    for (var o : offsets(1)) {
      int col = col0 + o[0], row = row0 + o[1];
      if (Move.isValid(col, row))
        ps.add(index(col, row));
    }

    return ps;
  }
  // 指定位置 k から指定方向 dir（0～7）へ1マスずつ延ばした線上の位置一覧
  public static List<Integer> line(int k, int dir) {
    var line = new ArrayList<Integer>();
    int col0 = k % SIZE, row0 = k / SIZE;

    for (int dist = 1; dist < SIZE; dist++) {
      var o = offsets(dist)[dir];
      int col = col0 + o[0], row = row0 + o[1];
      if (Move.isValid(col, row) == false)
        break;
      line.add(index(col, row));
    }

    return line;
  }
  // 行列からインデックスを計算（row * SIZE + col）
  public static int index(int col, int row) {
    return SIZE * row + col;
  }
  // 文字列で位置を表示（例：c3）
  public String toString() {
    return toIndexString(this.index);
  }
  // 文字列位置（例："a1"）からインデックスを取得
  public static int parseIndex(String pos) {
    return SIZE * (pos.charAt(1) - '1') + pos.charAt(0) - 'a';
  }
  // インデックスから位置文字列を生成（例：0 → "a1"）
  public static String toIndexString(int index) {
    if (index == PASS)
      return "..";
    if (index == TIMEOUT)
      return "@";
    return toColString(index % SIZE) + toRowString(index / SIZE);
  }
  // 列番号を 'a'〜 に変換（例：0 → "a"）
  public static String toColString(int col) {
    return Character.toString('a' + col);
  }
  // 行番号を '1'〜 に変換（例：0 → "1"）
  public static String toRowString(int row) {
    return Character.toString('1' + row);
  }
  // インデックスリストを文字列リストに変換（例：[0,1] → ["a1", "b1"]）
  public static List<String> toStringList(List<Integer> moves) {
    return moves.stream().map(k -> toIndexString(k)).toList();
  }
}
