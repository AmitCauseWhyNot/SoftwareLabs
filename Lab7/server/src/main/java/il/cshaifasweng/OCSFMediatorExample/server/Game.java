package il.cshaifasweng.OCSFMediatorExample.server;

final class Game {
    private static final int[][] LINES = {
        {0,1,2}, {3,4,5}, {6,7,8}, {0,3,6}, {1,4,7}, {2,5,8}, {0,4,8}, {2,4,6}
    };
    private final char[] cells = "---------".toCharArray();
    private char turn;
    private char result = '-';

    Game(char first) { turn = first; }

    String board() { return new String(cells); }
    char turn() { return turn; }
    char result() { return result; }

    boolean move(char mark, int index) {
        if (result != '-' || mark != turn || index < 0 || index >= cells.length
                || cells[index] != '-') return false;
        cells[index] = mark;
        for (int[] line : LINES) {
            if (cells[line[0]] == mark && cells[line[1]] == mark && cells[line[2]] == mark) {
                result = mark;
                break;
            }
        }
        if (result == '-' && board().indexOf('-') < 0) result = 'D';
        turn = result == '-' ? (mark == 'X' ? 'O' : 'X') : '-';
        return true;
    }
}
