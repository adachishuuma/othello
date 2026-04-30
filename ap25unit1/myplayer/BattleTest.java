package myplayer;

import ap25.*;
import static ap25.Color.*;

public class BattleTest {

  public static void main(String[] args) {
    int totalGames = 200;
    int myPlayerWins = 0;
    int randomPlayerWins = 0;
    int draws = 0;

    for (int game = 0; game < totalGames; game++) {
      boolean myPlayerFirst = (game < 100);

      Player blackPlayer, whitePlayer;

      if (myPlayerFirst) {
        blackPlayer = new MyPlayer(BLACK);
        whitePlayer = new RandomPlayer(WHITE);
      } else {
        blackPlayer = new RandomPlayer(BLACK);
        whitePlayer = new MyPlayer(WHITE);
      }

      // Boardの初期盤面作成は、実装により異なるが、仮にMyBoardで実装されているとする
      Board board = new MyBoard(); 
      // 初期化メソッドがあるなら呼ぶ（例: board.initBoard()）
      // board = board.initBoard(); // もし必要なら

      // 対局ループ
      while (!board.isEnd()) {
        Color turn = board.getTurn();

        Player currentPlayer = (turn == BLACK) ? blackPlayer : whitePlayer;

        Move move = currentPlayer.think(board);
        board = board.placed(move);
      }

      // 勝敗判定
      int score = board.score();

      if (score > 0) { // 黒の勝ち
        if (myPlayerFirst) myPlayerWins++;
        else randomPlayerWins++;
      } else if (score < 0) { // 白の勝ち
        if (myPlayerFirst) randomPlayerWins++;
        else myPlayerWins++;
      } else {
        draws++;
      }
    }

    System.out.println("MyPlayer wins: " + myPlayerWins);
    System.out.println("RandomPlayer wins: " + randomPlayerWins);
    System.out.println("Draws: " + draws);
    System.out.printf("MyPlayer winning rate: %.2f%%\n", myPlayerWins * 100.0 / totalGames);
  }
}
