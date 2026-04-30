package ap25;

import java.util.List;

public interface Board {
  int SIZE = 6;
  int LENGTH = SIZE * SIZE;

  Color get(int k);//k 番目のマスにある色（RED/BLUE/null）を返す。

  Move getMove();//現在の盤面における直前の手（または最後に置いた手）を返す。


  Color getTurn();//現在の手番（どちらのプレイヤーが次に打つか）を返す。
  int getTurnCount();

  int count(Color color);//指定した色（REDまたはBLUE）の石の数を数えて返す。

  boolean isEnd();//ゲーム終了かどうかを返す。

  Color winner();//ゲーム終了時に勝者の色を返す。

  void foul(Color color);//指定した色のプレイヤーが反則を犯したことを記録する。

  int score();//スコア（勝敗判定のための数値）を返す。

  List<Move> findLegalMoves(Color color);//指定した色が打てる合法手（可能な手）をすべて返す。

  Board placed(Move move);//指定した手 move を実行した結果の新しい盤面を返す（元の盤面は変えない）。

  Board flipped();//プレイヤーの視点を入れ替えた盤面を返す。

  Board clone();//この盤面の完全なコピーを返す。

}