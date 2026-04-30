package myplayer;

import static ap25.Board.*;
import static ap25.Color.*;

import java.util.*;

import ap25.*;

class MyEval {
  static final int SIZE = 6;
  float[][] M = new float[SIZE][SIZE];

  public MyEval() {
    updateM(0);
  }

  void updateM(int turn) {
    for (int i = 0; i < SIZE; i++) {
      for (int j = 0; j < SIZE; j++) {
        if ((i == 0 || i == 5) && (j == 0 || j == 5)) {
          M[i][j] = (turn < 20) ? 15 : 10;
        } else if ((i == 0 || i == 5) || (j == 0 || j == 5)) {
          M[i][j] = (turn < 15) ? -5 : 5;
        } else if ((i == 2 || i == 3) && (j == 2 || j == 3)) {
          M[i][j] = (turn > 25) ? 10 : 1;
        } else {
          M[i][j] = 1;
        }
      }
    }
  }

  public float value(Board board) {
    if (board.isEnd())
      return 1000000 * board.score();

    int turn = board.getTurnCount();
    updateM(turn);

    float psi = (float) java.util.stream.IntStream.range(0, Board.LENGTH)
        .mapToDouble(k -> score(board, k))
        .reduce(Double::sum).orElse(0);

    int lb = board.findLegalMoves(Color.BLACK).size();
    int lw = board.findLegalMoves(Color.WHITE).size();
    int nb = board.count(Color.BLACK);
    int nw = board.count(Color.WHITE);

    float w1, w2, w3, w4, w5;
    if (turn < 15) {
      w1 = 1.5f; w2 = 0.5f; w3 = -0.5f; w4 = 0.1f; w5 = -0.1f;
    } else if (turn < 35) {
      w1 = 1.2f; w2 = 0.8f; w3 = -0.8f; w4 = 0.2f; w5 = -0.2f;
    } else {
      w1 = 1.0f; w2 = 0.3f; w3 = -0.3f; w4 = 0.6f; w5 = -0.6f;
    }

    return w1 * psi + w2 * lb + w3 * lw + w4 * nb + w5 * nw;
  }

  float score(Board board, int k) {
    return M[k / SIZE][k % SIZE] * board.get(k).getValue();
  }
}



// プレイヤー本体
public class MyPlayer extends ap25.Player {
  static final String MY_NAME = "MY24";
  MyEval eval;
  int depthLimit;
  Move move;
  MyBoard board;
  Map<Long, Float> tt = new HashMap<>(); // 盤面ハッシュ値 → 評価値のキャッシュ

  public MyPlayer(Color color) {
    this(MY_NAME, color, new MyEval(), 2);
  }

  public MyPlayer(String name, Color color, MyEval eval, int depthLimit) {
    super(name, color);
    this.eval = eval;
    this.depthLimit = depthLimit;
    this.board = new MyBoard();
  }

  public MyPlayer(String name, Color color, int depthLimit) {
    this(name, color, new MyEval(), depthLimit);
  }

  public void setBoard(Board board) {
    for (int i = 0; i < LENGTH; i++) {
      this.board.set(i, board.get(i));
    }
  }

  boolean isBlack() {
    return getColor() == BLACK;
  }

  public Move think(Board board) {
    this.board = this.board.placed(board.getMove());
    tt.clear(); // 前回のTTをクリア

    if (this.board.findNoPassLegalIndexes(getColor()).isEmpty()) {
      this.move = Move.ofPass(getColor());
    } else {
      var newBoard = isBlack() ? this.board.clone() : this.board.flipped();
      this.move = null;
      maxSearch(newBoard, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY, 0);
      this.move = this.move.colored(getColor());
    }

    this.board = this.board.placed(this.move);
    return this.move;
  }

  float maxSearch(Board board, float alpha, float beta, int depth) {
    long hash = (board instanceof MyBoard) ? ((MyBoard) board).zobrist() : 0;// 盤面のハッシュ値取得
    if (tt.containsKey(hash)) return tt.get(hash);// 既に評価済みならキャッシュ値を返す
    //containsKey->キーが map にあるかチェック
    if (isTerminal(board, depth)) return eval.value(board);// 終了判定

    var moves = order(board.findLegalMoves(BLACK));// 黒の合法手を取得
    if (depth == 0) this.move = moves.get(0);
 
    for (var move : moves) {
      var newBoard = board.placed(move);
      float v = minSearch(newBoard, alpha, beta, depth + 1);
      if (v > alpha) {
        alpha = v;
        if (depth == 0) this.move = move;
      }
      if (alpha >= beta) break;
    }

    tt.put(hash, alpha);// 盤面評価結果をキャッシュに保存
    return alpha;
  }

  float minSearch(Board board, float alpha, float beta, int depth) {
    long hash = (board instanceof MyBoard) ? ((MyBoard) board).zobrist() : 0;//zobrist() メソッドを呼び出し、盤面のハッシュ値を取得。

    if (tt.containsKey(hash)) return tt.get(hash);

    if (isTerminal(board, depth)) return eval.value(board);

    var moves = order(board.findLegalMoves(WHITE));
    for (var move : moves) {
      var newBoard = board.placed(move);
      float v = maxSearch(newBoard, alpha, beta, depth + 1);
      beta = Math.min(beta, v);
      if (alpha >= beta) break;
    }

    tt.put(hash, beta);
    return beta;
  }

  boolean isTerminal(Board board, int depth) {
    return board.isEnd() || depth > this.depthLimit;
  }

  List<Move> order(List<Move> moves) {
    var shuffled = new ArrayList<>(moves);
    Collections.shuffle(shuffled);
    return shuffled;
  }
}
