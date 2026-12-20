import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.*;
import javax.swing.border.Border;

/** 9장 실습: 16색 바둑판 + 두 사람이 즐기는 4목. */
public class Plate4x4Frame extends JFrame {
    private static final long serialVersionUID = 1L;
    private static final String TITLE = "4x4 Color 프레임";
    private final Color[] color = {
        Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN,
        Color.CYAN, Color.BLUE, Color.MAGENTA, Color.PINK,
        Color.WHITE, Color.LIGHT_GRAY, Color.GRAY, Color.DARK_GRAY,
        new Color(139, 69, 19), new Color(128, 0, 128),
        new Color(0, 128, 128), new Color(173, 216, 230)
    };
    final JLabel[] label = new JLabel[16];
    final Game game = new Game();
    private final JLabel status = new JLabel();
    private final JMenuItem undoItem = new JMenuItem("한 수 무르기 (Ctrl+Z)");
    private final JMenuItem hintItem = new JMenuItem("추천 수 (Ctrl+H)");
    private final Border normalBorder = BorderFactory.createEmptyBorder(6, 6, 6, 6);
    private int hintIndex = -1;

    public Plate4x4Frame() {
        super(TITLE);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 과제의 기본 구조: contentPane에 GridLayout과 JLabel 16개를 직접 배치한다.
        Container c = getContentPane();
        c.setLayout(new GridLayout(4, 4));
        for (int i = 0; i < label.length; i++) {
            final int index = i;
            label[i] = new JLabel("", SwingConstants.CENTER);
            label[i].setOpaque(true);
            label[i].setBackground(color[i]);
            label[i].setBorder(normalBorder);
            label[i].setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label[i].addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e)) placeStone(index);
                }
            });
            c.add(label[i]);
        }
        // 메뉴는 JMenuBar에 둬서 contentPane의 4x4 구조를 유지한다.
        setJMenuBar(createMenu());
        setSize(640, 680);
        setMinimumSize(new Dimension(560, 580));
        setLocationRelativeTo(null);
        refresh();
        setVisible(true);
    }

    private JMenuBar createMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("게임");
        JMenuItem reset = new JMenuItem("새 게임 (Ctrl+N)");
        reset.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
        reset.addActionListener(e -> {
            if (game.moves.isEmpty() || JOptionPane.showConfirmDialog(this,
                    "현재 바둑판을 비우고 새 게임을 시작할까요?", "새 게임",
                    JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) resetGame();
        });
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> undoMove());
        hintItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        hintItem.addActionListener(e -> showHint());
        menu.add(reset);
        menu.add(undoItem);
        menu.add(hintItem);
        JMenuItem help = new JMenuItem("게임 방법 / 추천 원리");
        help.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "4목 게임\n\n"
                + "1. 빈 칸을 클릭하면 흑돌과 백돌을 번갈아 놓습니다.\n"
                + "2. 가로·세로·대각선으로 같은 돌 4개를 연결하면 승리합니다.\n"
                + "3. 16칸이 모두 차고 승자가 없으면 무승부입니다.\n"
                + "4. 무르기는 마지막 한 수를 취소합니다. 승리 후에도 가능합니다.\n\n"
                + "추천 수: 즉시 승리 → 상대 승리 방어 → 열린 줄의 점수 순입니다.\n"
                + "추천은 참고용이며, 반드시 이기는 수를 보장하지는 않습니다.\n"
                + "노란 테두리: 추천 칸 / 초록 테두리: 승리한 네 칸",
                "4x4 컬러 바둑판 · 4목", JOptionPane.INFORMATION_MESSAGE));
        bar.add(menu);
        bar.add(help);
        bar.add(Box.createHorizontalGlue());
        status.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 12));
        bar.add(status);
        return bar;
    }

    void placeStone(int index) {
        if (!game.play(index)) {
            Toolkit.getDefaultToolkit().beep();
            status.setText(game.finished() ? "게임 종료 · 새 게임 또는 무르기" : "이미 돌이 있는 칸입니다");
            return;
        }
        hintIndex = -1;
        refresh();
    }

    void undoMove() {
        game.undo();
        hintIndex = -1;
        refresh();
    }

    void resetGame() {
        game.reset();
        hintIndex = -1;
        refresh();
    }

    void showHint() {
        hintIndex = game.suggest();
        refresh();
        if (hintIndex >= 0) status.setText("추천: " + (hintIndex / 4 + 1) + "행 "
                + (hintIndex % 4 + 1) + "열 · " + game.hintReason);
    }

    private void refresh() {
        int[] winning = game.winningLine();
        for (int i = 0; i < label.length; i++) {
            label[i].setIcon(game.board[i] == 0 ? null : new StoneIcon(game.board[i]));
            label[i].setBorder(normalBorder);
            label[i].setToolTipText((i / 4 + 1) + "행 " + (i % 4 + 1) + "열 · "
                    + (game.board[i] == 0 ? "빈 칸" : game.board[i] == 1 ? "흑돌" : "백돌"));
        }
        if (hintIndex >= 0) label[hintIndex].setBorder(BorderFactory.createLineBorder(new Color(255, 215, 0), 6));
        if (winning != null) for (int i : winning)
            label[i].setBorder(BorderFactory.createLineBorder(new Color(0, 200, 90), 6));
        String message;
        if (winning != null) message = (game.board[winning[0]] == 1 ? "흑돌" : "백돌") + " 승리!";
        else if (game.moves.size() == 16) message = "무승부";
        else message = (game.turn == 1 ? "흑돌" : "백돌") + " 차례";
        status.setText(message + " · " + game.moves.size() + "/16수");
        setTitle(TITLE + " | " + message);
        undoItem.setEnabled(!game.moves.isEmpty());
        hintItem.setEnabled(!game.finished());
    }

    /** 외부 이미지 없이 돌을 그린다. 테두리가 있어 모든 배경에서 돌을 구분할 수 있다. */
    private static class StoneIcon implements Icon {
        private final int player;
        StoneIcon(int player) { this.player = player; }
        public int getIconWidth() { return 76; }
        public int getIconHeight() { return 76; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 65));
            g2.fillOval(x + 6, y + 7, 68, 68);
            g2.setColor(player == 1 ? new Color(30, 30, 34) : Color.WHITE);
            g2.fillOval(x + 3, y + 3, 68, 68);
            g2.setStroke(new BasicStroke(2));
            g2.setColor(player == 1 ? Color.WHITE : new Color(40, 40, 40));
            g2.drawOval(x + 3, y + 3, 68, 68);
            g2.dispose();
        }
    }

    /** 게임 규칙을 화면 코드와 분리하여 승리·무르기·추천을 검증할 수 있게 한다. */
    static class Game {
        final int[] board = new int[16]; // 0: 빈 칸, 1: 흑돌, 2: 백돌
        final List<Integer> moves = new ArrayList<Integer>();
        int turn = 1;
        String hintReason = "";
        static final int[][] LINES = {
            {0,1,2,3}, {4,5,6,7}, {8,9,10,11}, {12,13,14,15},
            {0,4,8,12}, {1,5,9,13}, {2,6,10,14}, {3,7,11,15},
            {0,5,10,15}, {3,6,9,12}
        };

        boolean play(int index) {
            if (index < 0 || index >= 16 || board[index] != 0 || finished()) return false;
            board[index] = turn;
            moves.add(index);
            turn = 3 - turn;
            return true;
        }

        int[] winningLine() {
            for (int[] line : LINES) {
                int p = board[line[0]];
                if (p != 0 && p == board[line[1]] && p == board[line[2]] && p == board[line[3]]) return line;
            }
            return null;
        }

        boolean finished() { return winningLine() != null || moves.size() == 16; }

        void undo() {
            if (moves.isEmpty()) return;
            int index = moves.remove(moves.size() - 1);
            turn = board[index]; // 취소한 돌의 주인에게 차례를 돌려준다.
            board[index] = 0;
        }

        void reset() {
            Arrays.fill(board, 0);
            moves.clear();
            turn = 1;
            hintReason = "";
        }

        int suggest() {
            if (finished()) return -1;
            // 가상으로 한 수를 놓아 보고 반드시 원상 복구한다.
            int win = immediateWin(turn);
            if (win >= 0) { hintReason = "즉시 승리"; return win; }
            int block = immediateWin(3 - turn);
            if (block >= 0) { hintReason = "상대 승리 방어"; return block; }
            int best = -1, bestScore = -1;
            for (int i = 0; i < 16; i++) if (board[i] == 0) {
                int score = 0;
                for (int[] line : LINES) {
                    boolean includes = false;
                    int mine = 0, theirs = 0;
                    for (int cell : line) {
                        if (cell == i) includes = true;
                        if (board[cell] == turn) mine++;
                        if (board[cell] == 3 - turn) theirs++;
                    }
                    if (!includes) continue;
                    if (theirs == 0) score += 1 << (mine * 2);
                    if (mine == 0) score += 1 << (theirs * 2);
                }
                if (score > bestScore) { best = i; bestScore = score; }
            }
            hintReason = "열린 줄의 가능성";
            return best;
        }

        private int immediateWin(int player) {
            for (int i = 0; i < 16; i++) if (board[i] == 0) {
                board[i] = player;
                boolean win = winningLine() != null;
                board[i] = 0;
                if (win) return i;
            }
            return -1;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Plate4x4Frame());
    }
}
