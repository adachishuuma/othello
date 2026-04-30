package myplayer;

import ap25.*;
import static ap25.Color.*;

public class Game {
  public static void main(String[] args) {
    Player blackPlayer = new MyPlayer(BLACK);
    Player whitePlayer = new HumanPlayer(WHITE);

    Board board = new MyBoard(); // 初期盤面（適宜用意）

    while (!board.isEnd()) {
      System.out.println(board);  // ← ここで盤面表示！

      Color turn = board.getTurn();
      Player current = (turn == BLACK) ? blackPlayer : whitePlayer;

      Move move = current.think(board);
      board = board.placed(move);
    }

    System.out.println(board); // 終局後の最終盤面も表示
    System.out.println("Game over! Winner: " + board.winner());
  }
}
