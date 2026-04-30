package myplayer;

import ap25.*;
import java.util.List;
import java.util.Scanner;

/**
 * 人間が手入力で操作するプレイヤークラス
 */
public class HumanPlayer extends Player {
    private Scanner scanner = new Scanner(System.in); // 入力用スキャナ

    public HumanPlayer(Color color) {
        super("Human", color); // 名前は "Human" とする
    }
@Override
public Move think(Board board) {
    List<Move> moves = board.findLegalMoves(getColor());

    System.out.println("合法手:");
    for (Move m : moves) {
        System.out.print(m.getIndex() + " ");
    }
    System.out.println();

    while (true) {
        System.out.print("手を入力してください（0～35）：");
        int index = scanner.nextInt();

        // 合法手の中からインデックスが一致するものを探す
        for (Move m : moves) {
            if (m.getIndex() == index) {
                return m;  // インデックスが一致する合法手をそのまま使う
            }
        }

        System.out.println("その位置には置けません。再入力してください。");
    }
}

}