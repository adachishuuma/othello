package myplayer;

import static ap25.Color.*;

import java.util.*;
import java.util.function.Function;
import java.util.stream.*;

import ap25.*;

public class MyBoard implements Board, Cloneable {
  Color board[];
  Move move = Move.ofPass(NONE);

  public MyBoard() {
    this.board = Stream.generate(() -> NONE).limit(LENGTH).toArray(Color[]::new);
    init();
  }

  MyBoard(Color board[], Move move) {
    this.board = Arrays.copyOf(board, board.length);
    this.move = move;
  }

  public MyBoard clone() {
    return new MyBoard(this.board, this.move);
  }

  void init() {
    set(Move.parseIndex("c3"), BLACK);
    set(Move.parseIndex("d4"), BLACK);
    set(Move.parseIndex("d3"), WHITE);
    set(Move.parseIndex("c4"), WHITE);
  }

  public Color get(int k) {
    return this.board[k];
  }

  public Move getMove() {
    return this.move;
  }

  public Color getTurn() {
    return this.move.isNone() ? BLACK : this.move.getColor().flipped();
  }

  public int getTurnCount() {
    int count = 0;
    for (int i = 0; i < LENGTH; i++) {
      if (get(i) != null && get(i) != Color.NONE) count++;
    }
    return count;
  }

  public void set(int k, Color color) {
    this.board[k] = color;
  }

  @Override
  public boolean equals(Object otherObj) {
    if (otherObj instanceof MyBoard) {
      var other = (MyBoard) otherObj;
      return Arrays.equals(this.board, other.board) && Objects.equals(this.move, other.move);
    }
    return false;
  }

 

  public String toString() {
    return MyBoardFormatter.format(this);
  }

  public int count(Color color) {
    return countAll().getOrDefault(color, 0L).intValue();
  }

  public boolean isEnd() {
    var lbs = findNoPassLegalIndexes(BLACK);
    var lws = findNoPassLegalIndexes(WHITE);
    return lbs.size() == 0 && lws.size() == 0;
  }

  public Color winner() {
    var v = score();
    if (!isEnd() || v == 0) return NONE;
    return v > 0 ? BLACK : WHITE;
  }

  public void foul(Color color) {
    var winner = color.flipped();
    IntStream.range(0, LENGTH).forEach(k -> this.board[k] = winner);
  }

  public int score() {
    var cs = countAll();
    var bs = cs.getOrDefault(BLACK, 0L);
    var ws = cs.getOrDefault(WHITE, 0L);
    var ns = LENGTH - bs - ws;
    int score = (int) (bs - ws);
    if (bs == 0 || ws == 0) score += Integer.signum(score) * ns;
    return score;
  }


 public long zobrist() {
    long hash = 0; // ハッシュ値の初期化
    for (int i = 0; i < SIZE * SIZE; i++) { // 盤面の各マスを走査
        Color piece = get(i); // i番目のマスの石の色を取得
        if (piece != NONE) { // 空白でない場合のみ処理
            hash ^= zobristTable[i][piece.ordinal()]; // 乱数テーブルの値を XOR で統合
        }
    }
    return hash; // 計算されたハッシュ値を返す
}

// Zobrist ハッシュの乱数テーブルの初期化
private static final long[][] zobristTable = new long[SIZE * SIZE][3]; // 盤面のマス×色の乱数テーブル
//3 は 石の色 (BLACK, WHITE, NONE) に対応している
//static final にすることで、クラスレベルの固定テーブル として使用される。
static {//各マス・各色にランダムな long 値 を生成し、テーブルに保存。
    Random random = new Random(0); // 固定されたシード値でランダム生成
    for (int i = 0; i < SIZE * SIZE; i++) {
        for (int j = 0; j < 3; j++) {
            zobristTable[i][j] = random.nextLong(); // 各マス・各色に対応する乱数を生成
        }
    }
}


  Map<Color, Long> countAll() {
    return Arrays.stream(this.board)
        .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
  }

  public List<Move> findLegalMoves(Color color) {
    return findLegalIndexes(color).stream()
        .map(k -> new Move(k, color)).toList();
  }

  List<Integer> findLegalIndexes(Color color) {
    var moves = findNoPassLegalIndexes(color);
    if (moves.size() == 0) moves.add(Move.PASS);
    return moves;
  }

  List<Integer> findNoPassLegalIndexes(Color color) {
    var moves = new ArrayList<Integer>();
    for (int k = 0; k < LENGTH; k++) {
      if (this.board[k] != NONE) continue;
      for (var line : lines(k)) {
        if (!outflanked(line, color).isEmpty()) {
          moves.add(k);
          break;
        }
      }
    }
    return moves;
  }

  List<List<Integer>> lines(int k) {
    var lines = new ArrayList<List<Integer>>();
    for (int dir = 0; dir < 8; dir++) {
      lines.add(Move.line(k, dir));
    }
    return lines;
  }

  List<Move> outflanked(List<Integer> line, Color color) {
    if (line.size() <= 1) return new ArrayList<>();
    var flippables = new ArrayList<Move>();
    for (int k : line) {
      var c = get(k);
      if (c == NONE || c == BLOCK) break;
      if (c == color) return flippables;
      flippables.add(new Move(k, color));
    }
    return new ArrayList<>();
  }

  public MyBoard placed(Move move) {
    var b = clone();
    b.move = move;
    if (move.isPass() || move.isNone()) return b;

    var k = move.getIndex();
    var color = move.getColor();
    for (var line : b.lines(k)) {
      for (var p : outflanked(line, color)) {
        b.board[p.getIndex()] = color;
      }
    }
    b.set(k, color);
    return b;
  }

  public MyBoard flipped() {
    var b = clone();
    IntStream.range(0, LENGTH).forEach(k -> b.board[k] = b.board[k].flipped());
    b.move = this.move.flipped();
    return b;
  }
}
