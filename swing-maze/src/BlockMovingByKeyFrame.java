import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

/** 10장 스윙 과제 */
public class BlockMovingByKeyFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    final Game game = new Game();
    final MyPanel gridPanel = new MyPanel();
    final JLabel status = new JLabel(" ");
    final JLabel help = new JLabel(" ");
    final JCheckBox challenge = new JCheckBox("미로 도전 모드");
    final JToggleButton hint = new JToggleButton("최단 경로 힌트 [H]");
    final JButton undo = new JButton("이동 취소 [Ctrl+Z]");
    final JButton newMaze = new JButton("새 미로 [N]");

    public BlockMovingByKeyFrame() {
        super("상하좌우 키로 블록 이동");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Container c = getContentPane();
        c.setLayout(new BorderLayout(0, 10));
        JLabel guide = new JLabel("상하좌우 키로 블록을 이동하세요.", SwingConstants.CENTER);
        guide.setBorder(BorderFactory.createEmptyBorder(14, 4, 4, 4));
        guide.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
        c.add(guide, BorderLayout.NORTH);
        c.add(gridPanel, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new GridLayout(4, 1, 0, 3));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        JPanel first = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        first.add(challenge); first.add(newMaze); first.add(hint);
        JPanel second = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        second.add(undo);
        JButton reset = new JButton("처음 위치로 [R]");
        JButton rules = new JButton("사용 방법");
        second.add(reset); second.add(rules);
        bottom.add(first); bottom.add(second); bottom.add(status); bottom.add(help);
        c.add(bottom, BorderLayout.SOUTH);
        for (AbstractButton b : new AbstractButton[]{challenge, newMaze, hint, undo, reset, rules}) b.setFocusable(false);
        challenge.addActionListener(e -> setChallenge(challenge.isSelected()));
        newMaze.addActionListener(e -> makeMaze());
        hint.addActionListener(e -> { refresh(); focusBoard(); });
        undo.addActionListener(e -> undoMove());
        reset.addActionListener(e -> reset());
        rules.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "기본 모드: 방향키로 파란 블록을 움직입니다. 가장자리에서는 멈춥니다.\n\n"
                + "미로 도전: 회색 벽을 피해 도착 칸까지 이동하세요.\n"
                + "H: 현재 위치에서 도착까지의 최단 경로를 표시합니다.\n"
                + "Ctrl+Z: 마지막 이동을 취소합니다. 도착 후에도 가능합니다.\n"
                + "R: 같은 미로의 시작 위치로 돌아갑니다. N: 새 미로를 만듭니다.\n"
                + "새 미로와 모드 변경은 현재 이동 기록을 초기화합니다.\n\n"
                + "격자: 분홍 / 현재 위치: 파랑 / 벽: 회색 / 힌트: 주황 테두리\n"
                + "미로는 도착 가능한 경우만 사용하며, 최단 거리는 BFS로 계산합니다.",
                "사용 방법", JOptionPane.INFORMATION_MESSAGE);
            focusBoard();
        });
        refresh();
        setSize(680, 760);
        setMinimumSize(new Dimension(640, 650));
        setLocationRelativeTo(null);
        setVisible(true);
        SwingUtilities.invokeLater(() -> focusBoard());
    }

    void focusBoard() { gridPanel.requestFocusInWindow(); }
    void setChallenge(boolean enabled) {
        challenge.setSelected(enabled);
        if (enabled) game.newMaze(new Random()); else game.freeMode();
        hint.setSelected(false); refresh(); focusBoard();
    }
    void makeMaze() {
        if (game.challenge) { game.newMaze(new Random()); hint.setSelected(false); refresh(); }
        focusBoard();
    }
    void reset() { game.restart(); refresh(); focusBoard(); }
    void undoMove() { game.undo(); refresh(); focusBoard(); }
    void movePlayer(int dr, int dc) {
        if (!game.move(dr, dc)) {
            help.setText(game.won() ? "도착 완료! 새 미로 또는 이동 취소를 선택하세요." : "벽이나 바둑판 밖으로는 이동할 수 없습니다.");
            return;
        }
        refresh();
    }

    void refresh() {
        List<Integer> route = game.challenge && hint.isSelected() ? game.shortestPath(game.position) : Collections.emptyList();
        for (int row = 0; row < Game.ROWS; row++) for (int col = 0; col < Game.COLS; col++) {
            int index = row * Game.COLS + col;
            JLabel label = gridPanel.labels[row][col];
            label.setBackground(Color.WHITE);
            label.setForeground(new Color(30, 50, 70));
            label.setText("");
            label.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            if (game.challenge) {
                if (game.walls[index]) { label.setBackground(new Color(80, 89, 105)); label.setForeground(Color.WHITE); label.setText("벽"); }
                if (index == Game.GOAL) { label.setText("도착"); label.setForeground(new Color(0, 125, 70)); }
                if (route.contains(index) && index != game.position)
                    label.setBorder(BorderFactory.createLineBorder(new Color(245, 150, 20), 4));
            }
            if (index == game.position) {
                label.setBackground(Color.BLUE); label.setForeground(Color.WHITE);
                if (game.challenge) label.setText(game.won() ? "도착!" : "현재");
            }
            label.setToolTipText((row + 1) + "행 " + (col + 1) + "열");
        }
        undo.setEnabled(!game.history.isEmpty());
        hint.setEnabled(game.challenge); newMaze.setEnabled(game.challenge);
        String location = (game.position / Game.COLS + 1) + "행 " + (game.position % Game.COLS + 1) + "열";
        status.setText("현재 " + location + "  |  이동 " + game.history.size() + "회"
                + (game.challenge ? "  |  시작점 최단 거리 " + game.optimal + "회" : "  |  기본 모드"));
        if (game.won()) help.setText(game.history.size() == game.optimal ? "성공! 최단 경로로 도착하였습니다." :
                "성공! 최단 경로보다 " + (game.history.size() - game.optimal) + "회 더 이동하였습니다. R키로 다시 도전하세요.");
        else if (game.challenge) help.setText("회색 벽을 피해 도착하세요. 현재 위치에서 최단 " + (game.shortestPath(game.position).size() - 1) + "회 남았습니다.");
        else help.setText("흰색 칸 · 분홍색 격자 · 파란색 블록  |  미로 도전 모드를 켜면 추가 기능을 사용할 수 있습니다.");
        gridPanel.repaint();
    }

    class MyPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        final JLabel[][] labels = new JLabel[Game.ROWS][Game.COLS];
        MyPanel() {
            setLayout(new GridLayout(Game.ROWS, Game.COLS, 1, 1));
            setBackground(Color.PINK);
            setFocusable(true);
            MouseAdapter focus = new MouseAdapter() {
                public void mousePressed(MouseEvent e) { focusBoard(); }
            };
            for (int row = 0; row < Game.ROWS; row++) for (int col = 0; col < Game.COLS; col++) {
                JLabel label = new JLabel("", SwingConstants.CENTER);
                label.setOpaque(true); label.setBackground(Color.WHITE);
                label.setFont(new Font("Malgun Gothic", Font.BOLD, 18));
                label.addMouseListener(focus);
                labels[row][col] = label; add(label);
            }
            addMouseListener(focus);
            addKeyListener(new KeyAdapter() {
                public void keyPressed(KeyEvent e) { handleKey(e); }
            });
        }
        void handleKey(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT: movePlayer(0, -1); break;
                case KeyEvent.VK_RIGHT: movePlayer(0, 1); break;
                case KeyEvent.VK_UP: movePlayer(-1, 0); break;
                case KeyEvent.VK_DOWN: movePlayer(1, 0); break;
                case KeyEvent.VK_Z: if (e.isControlDown()) undoMove(); break;
                case KeyEvent.VK_R: reset(); break;
                case KeyEvent.VK_N: makeMaze(); break;
                case KeyEvent.VK_H: if (game.challenge) hint.doClick(); break;
                default: return;
            }
            e.consume();
        }
    }

    /** 화면과 분리한 이동 및 최단 경로 계산. 위치는 row * COLS + col이다. */
    static class Game {
        static final int ROWS = 5, COLS = 5, START = 12, GOAL = 24;
        static final int[][] DIRECTIONS = {{-1,0},{1,0},{0,-1},{0,1}};
        final boolean[] walls = new boolean[ROWS * COLS];
        final Deque<Integer> history = new ArrayDeque<Integer>();
        int position = START, optimal;
        boolean challenge;
        void freeMode() { challenge = false; Arrays.fill(walls, false); optimal = 0; restart(); }
        void restart() { position = START; history.clear(); }
        boolean won() { return challenge && position == GOAL; }
        boolean move(int dr, int dc) {
            if (Math.abs(dr) + Math.abs(dc) != 1 || won()) return false;
            int row = position / COLS + dr, col = position % COLS + dc;
            if (row < 0 || row >= ROWS || col < 0 || col >= COLS) return false;
            int next = row * COLS + col;
            if (walls[next]) return false;
            history.push(position); position = next; return true;
        }
        void undo() { if (!history.isEmpty()) position = history.pop(); }

        void newMaze(Random random) {
            challenge = true; restart();
            List<Integer> choices = new ArrayList<Integer>();
            for (int i = 0; i < walls.length; i++) if (i != START && i != GOAL) choices.add(i);
            for (int attempt = 0; attempt < 1000; attempt++) {
                Arrays.fill(walls, false);
                Collections.shuffle(choices, random);
                for (int i = 0; i < 7; i++) walls[choices.get(i)] = true;
                List<Integer> path = shortestPath(START);
                if (path.size() >= 7) { optimal = path.size() - 1; return; }
            }
            // 무한 반복을 피하고, 검증된 대체 미로를 제공한다.
            Arrays.fill(walls, false);
            for (int cell : new int[]{7, 11, 13, 18, 21, 22, 23}) walls[cell] = true;
            optimal = shortestPath(START).size() - 1;
        }

        List<Integer> shortestPath(int start) {
            List<Integer> path = new ArrayList<Integer>();
            if (start < 0 || start >= walls.length || walls[start] || walls[GOAL]) return path;
            int[] previous = new int[walls.length]; Arrays.fill(previous, -1);
            Deque<Integer> queue = new ArrayDeque<Integer>();
            queue.add(start); previous[start] = start;
            while (!queue.isEmpty()) {
                int current = queue.remove();
                if (current == GOAL) break;
                for (int[] d : DIRECTIONS) {
                    int row = current / COLS + d[0], col = current % COLS + d[1];
                    if (row < 0 || row >= ROWS || col < 0 || col >= COLS) continue;
                    int next = row * COLS + col;
                    if (walls[next] || previous[next] != -1) continue;
                    previous[next] = current; queue.add(next);
                }
            }
            if (previous[GOAL] == -1) return path;
            for (int cell = GOAL; ; cell = previous[cell]) {
                path.add(cell); if (cell == start) break;
            }
            Collections.reverse(path); return path;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlockMovingByKeyFrame());
    }
}
