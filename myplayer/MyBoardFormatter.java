package myplayer;

import static ap25.Board.*;
import static ap25.Color.*;

import java.util.List;
import java.util.Map;

import ap25.*;

public class MyBoardFormatter {
  // 盤面情報を整形して文字列として返すメソッド
  public static String format(MyBoard board) {
    var turn = board.getTurn();// 現在の手番 
    var move = board.getMove();// 直前の手
    var blacks = board.findNoPassLegalIndexes(BLACK);// 黒の合法手（パス除く）
    var whites = board.findNoPassLegalIndexes(WHITE);// 白の合法手（パス除く）
    var legals = Map.of(BLACK, blacks, WHITE, whites);// 色ごとの合法手のマップ

    var buf = new StringBuilder("  "); // 最初の列ラベルのためのスペース
    for (int k = 0; k < SIZE; k++)
      buf.append(Move.toColString(k));
    buf.append("\n");
    // 各マスに対してループ処理
    for (int k = 0; k < SIZE * SIZE; k++) {
      int col = k % SIZE;// 列番号
      int row = k / SIZE;// 行番号

      if (col == 0)
        buf.append((row + 1) + "|"); // 行番号と行区切りを追加（1〜8|）
      // マスが空いている場合
      if (board.get(k) == NONE) {
        boolean legal = false;
        var b = blacks.contains(k);// 黒の合法手に含まれるか
        var w = whites.contains(k);// 白の合法手に含まれるか
        if (turn == BLACK && b)
          legal = true;
        if (turn == WHITE && w)
          legal = true;
        buf.append(legal ? '.' : ' ');// 合法手なら "." を表示、それ以外は空白
      } else {
        var s = board.get(k).toString();// 石の文字（"b" または "w"）
        if (move != null && k == move.getIndex())
          s = s.toUpperCase(); // 直前の手なら大文字にする
        buf.append(s); // 石を表示
      }
      // 行の最後に情報を追加
      if (col == SIZE - 1) {
        buf.append("| ");// 行の右端区切り
        // 1行目の右に直前の手を表示
        if (row == 0 && move != null) {
          buf.append(move);
        } 
                // 2行目の右に現在の手番と合法手を表示
        else if (row == 1) {
          buf.append(turn + ": " + toString(legals.get(turn)));
        }
        buf.append("\n");
      }
    }

    buf.setLength(buf.length() - 1); // 最後の改行を削除して整形
    return buf.toString();
  }
  // インデックスリストを"c3"などの形式の文字列リストに変換
  static List<String> toString(List<Integer> moves) {
    return moves.stream().map(k -> Move.toIndexString(k)).toList();
  }
}
