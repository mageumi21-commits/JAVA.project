import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/** 10장 블록 이동 과제 */
public class BlockCreationAndDraggingFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    static final int SIZE = 80, WIDTH = 800, HEIGHT = 500, GRID = 20;
    final Editor editor = new Editor();
    final Board board = new Board();
    final JLabel status = new JLabel("M키로 첫 블록을 만들어 보세요.");
    final JCheckBox snap = new JCheckBox("20px 격자 맞춤");
    final JButton undo = new JButton("실행 취소"), redo = new JButton("다시 실행");
    int selected = -1;

    public BlockCreationAndDraggingFrame() {
        super("블록 생성 및 드래깅 배치");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        root.setBackground(new Color(238, 242, 248));
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        JLabel title = new JLabel("BLOCK STUDIO  |  블록 배치 편집기");
        title.setFont(new Font("Malgun Gothic", Font.BOLD, 21));
        top.add(title, BorderLayout.NORTH);
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        toolbar.setOpaque(false);
        button(toolbar, "블록 생성 [M]", () -> createBlock());
        toolbar.add(undo); toolbar.add(redo);
        undo.addActionListener(e -> undo()); redo.addActionListener(e -> redo());
        button(toolbar, "선택 삭제", () -> deleteSelected());
        button(toolbar, "저장", () -> save());
        button(toolbar, "불러오기", () -> load());
        snap.setOpaque(false);
        snap.addActionListener(e -> board.repaint());
        toolbar.add(snap);
        top.add(toolbar, BorderLayout.CENTER);
        top.add(new JLabel("M: 생성   |   드래그: 이동   |   Delete: 삭제   |   Ctrl+Z / Ctrl+Y: 취소 / 다시 실행"), BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);
        root.add(board, BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);
        bind("pressed M", "create", () -> createBlock());
        bind("shift pressed M", "createUpper", () -> createBlock());
        bind("DELETE", "delete", () -> deleteSelected());
        bind("control Z", "undo", () -> undo());
        bind("control Y", "redo", () -> redo());
        bind("control S", "save", () -> save());
        bind("control O", "load", () -> load());
        refresh();
        pack();
        setResizable(false); // 저장 좌표와 작업 영역의 크기를 일정하게 유지한다.
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void button(JPanel panel, String name, Runnable action) {
        JButton b = new JButton(name);
        b.addActionListener(e -> action.run());
        panel.add(b);
    }

    private void bind(String key, String name, Runnable action) {
        JRootPane root = getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        root.getActionMap().put(name, new AbstractAction() {
            public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    void createBlock() {
        Random random = new Random();
        Color color = new Color(random.nextInt(256), random.nextInt(256), random.nextInt(256));
        selected = editor.add(color.getRGB() & 0xffffff);
        refresh();
    }

    void deleteSelected() {
        if (editor.delete(selected)) { selected = -1; refresh(); }
    }

    void undo() { editor.undo(); selected = -1; refresh(); }
    void redo() { editor.redo(); selected = -1; refresh(); }

    void refresh() {
        board.removeAll();
        for (Block block : editor.blocks) {
            JLabel label = new JLabel("#" + block.id, SwingConstants.CENTER);
            label.setOpaque(true);
            Color color = new Color(block.rgb);
            label.setBackground(color);
            int light = 299 * color.getRed() + 587 * color.getGreen() + 114 * color.getBlue();
            label.setForeground(light >= 140000 ? Color.BLACK : Color.WHITE);
            label.setFont(new Font("SansSerif", Font.BOLD, 18));
            label.setBounds(block.x, block.y, SIZE, SIZE);
            label.putClientProperty("id", block.id);
            label.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
            label.setToolTipText("블록 #" + block.id + " · 드래그로 이동");
            Drag mouse = new Drag(block.id);
            label.addMouseListener(mouse);
            label.addMouseMotionListener(mouse);
            board.add(label, 0); // 새 블록을 앞에 배치하여 같은 위치에서도 선택할 수 있다.
        }
        updateSelection();
        undo.setEnabled(!editor.past.isEmpty());
        redo.setEnabled(!editor.future.isEmpty());
        board.revalidate(); board.repaint();
    }

    void updateSelection() {
        for (Component c : board.getComponents()) {
            JLabel label = (JLabel) c;
            boolean active = ((Integer) label.getClientProperty("id")) == selected;
            label.setBorder(active ? BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(20, 35, 60), 3),
                    BorderFactory.createLineBorder(Color.WHITE, 2)) : BorderFactory.createEmptyBorder(5, 5, 5, 5));
        }
        Block b = editor.find(selected);
        status.setText("블록 " + editor.blocks.size() + "개  |  " + (b == null ? "선택 없음" :
                "선택 #" + b.id + "  ·  좌표 (" + b.x + ", " + b.y + ")") + "  |  작업 영역 800×500");
    }

    class Board extends JPanel {
        private static final long serialVersionUID = 1L;
        Board() {
            setLayout(null); // 과제 조건: 절대 좌표로 JLabel 배치
            setPreferredSize(new Dimension(BlockCreationAndDraggingFrame.WIDTH, BlockCreationAndDraggingFrame.HEIGHT));
            setBackground(Color.WHITE);
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) { selected = -1; updateSelection(); }
            });
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (snap.isSelected()) {
                g.setColor(new Color(224, 231, 240));
                for (int x = 0; x < getWidth(); x += GRID) g.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += GRID) g.drawLine(0, y, getWidth(), y);
            }
        }
    }

    class Drag extends MouseAdapter {
        final int id;
        Point pressed;
        Drag(int id) { this.id = id; }
        public void mousePressed(MouseEvent e) {
            if (!SwingUtilities.isLeftMouseButton(e)) return;
            pressed = e.getPoint(); // 블록 안에서 누른 지점을 기억하여 갑자기 튀지 않게 한다.
            selected = id;
            updateSelection();
        }
        public void mouseDragged(MouseEvent e) {
            if (pressed == null || (e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) == 0) return;
            JLabel label = (JLabel) e.getSource();
            Point p = SwingUtilities.convertPoint(label, e.getPoint(), board);
            int x = position(p.x - pressed.x, WIDTH - SIZE, snap.isSelected());
            int y = position(p.y - pressed.y, HEIGHT - SIZE, snap.isSelected());
            label.setLocation(x, y); // 드래그 중에는 화면만 갱신한다.
            status.setText("이동 중 #" + id + "  ·  (" + x + ", " + y + ")  |  놓으면 이동 확정");
        }
        public void mouseReleased(MouseEvent e) {
            if (pressed == null || !SwingUtilities.isLeftMouseButton(e)) return;
            JLabel label = (JLabel) e.getSource();
            editor.move(id, label.getX(), label.getY()); // 드래그 한 번을 이력 하나로 저장한다.
            pressed = null;
            refresh();
        }
    }

    static int position(int value, int max, boolean snap) {
        if (snap) value = (int) Math.round(value / (double) GRID) * GRID;
        return Math.max(0, Math.min(max, value));
    }

    private JFileChooser chooser() {
        JFileChooser c = new JFileChooser();
        c.setFileFilter(new FileNameExtensionFilter("블록 배치 (*.blocks)", "blocks"));
        return c;
    }

    private void save() {
        JFileChooser c = chooser();
        if (c.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File f = c.getSelectedFile();
        if (!f.getName().toLowerCase(Locale.ROOT).endsWith(".blocks")) f = new File(f.getPath() + ".blocks");
        if (f.exists() && JOptionPane.showConfirmDialog(this, "같은 이름의 파일을 덮어쓸까요?",
                "저장", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try { editor.write(f.toPath()); status.setText("저장 완료: " + f.getName()); }
        catch (IOException ex) { error("저장할 수 없습니다.", ex); }
    }

    private void load() {
        JFileChooser c = chooser();
        if (c.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            List<Block> loaded = Editor.read(c.getSelectedFile().toPath());
            editor.replace(loaded); selected = -1; refresh();
            status.setText("불러오기 완료 · " + loaded.size() + "개 · Ctrl+Z로 이전 배치 복구 가능");
        } catch (IOException ex) { error("배치 파일을 불러올 수 없습니다. 기존 배치는 유지됩니다.", ex); }
    }

    private void error(String message, Exception ex) {
        JOptionPane.showMessageDialog(this, message + "\n" + ex.getMessage(), "파일 오류", JOptionPane.ERROR_MESSAGE);
    }

    static class Block {
        final int id, x, y, rgb;
        Block(int id, int x, int y, int rgb) { this.id = id; this.x = x; this.y = y; this.rgb = rgb; }
    }

    /** 불변 Block과 배치 목록의 복사본으로 이전 상태를 보관한다. */
    static class Editor {
        List<Block> blocks = new ArrayList<Block>();
        final Deque<List<Block>> past = new ArrayDeque<List<Block>>();
        final Deque<List<Block>> future = new ArrayDeque<List<Block>>();
        int nextId = 1;
        void checkpoint() {
            past.push(new ArrayList<Block>(blocks));
            if (past.size() > 100) past.removeLast();
            future.clear();
        }
        Block find(int id) { for (Block b : blocks) if (b.id == id) return b; return null; }
        int add(int rgb) {
            checkpoint();
            Block b = new Block(nextId++, 100, 100, rgb);
            blocks.add(b); return b.id;
        }
        boolean move(int id, int x, int y) {
            Block b = find(id);
            if (b == null) return false;
            x = position(x, WIDTH - SIZE, false); y = position(y, HEIGHT - SIZE, false);
            if (b.x == x && b.y == y) return false;
            checkpoint(); blocks.set(blocks.indexOf(b), new Block(id, x, y, b.rgb)); return true;
        }
        boolean delete(int id) {
            Block b = find(id);
            if (b == null) return false;
            checkpoint(); blocks.remove(b); return true;
        }
        void undo() {
            if (past.isEmpty()) return;
            future.push(new ArrayList<Block>(blocks)); blocks = past.pop();
        }
        void redo() {
            if (future.isEmpty()) return;
            past.push(new ArrayList<Block>(blocks)); blocks = future.pop();
        }
        void replace(List<Block> loaded) {
            checkpoint(); blocks = new ArrayList<Block>(loaded);
            for (Block b : blocks) nextId = Math.max(nextId, b.id + 1);
        }
        void write(Path path) throws IOException {
            Properties p = new Properties();
            p.setProperty("format", "block-studio-1");
            p.setProperty("count", Integer.toString(blocks.size()));
            for (int i = 0; i < blocks.size(); i++) {
                Block b = blocks.get(i);
                p.setProperty("block." + i, b.id + "," + b.x + "," + b.y + "," + b.rgb);
            }
            try (OutputStream out = Files.newOutputStream(path)) { p.store(out, "Block Studio layout"); }
        }
        static List<Block> read(Path path) throws IOException {
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(path)) { p.load(in); }
            catch (IllegalArgumentException ex) { throw new IOException("파일 형식 오류", ex); }
            List<Block> result = new ArrayList<Block>();
            Set<Integer> ids = new HashSet<Integer>();
            try {
                if (!"block-studio-1".equals(p.getProperty("format"))) throw new IllegalArgumentException();
                int count = Integer.parseInt(p.getProperty("count"));
                if (count < 0 || count > 10000) throw new IllegalArgumentException();
                for (int i = 0; i < count; i++) {
                    String[] values = p.getProperty("block." + i, "").split(",");
                    if (values.length != 4) throw new IllegalArgumentException();
                    int id = Integer.parseInt(values[0]), x = Integer.parseInt(values[1]);
                    int y = Integer.parseInt(values[2]), rgb = Integer.parseInt(values[3]);
                    if (id < 1 || id == Integer.MAX_VALUE || !ids.add(id) || x < 0 || x > WIDTH - SIZE
                            || y < 0 || y > HEIGHT - SIZE || rgb < 0 || rgb > 0xffffff) throw new IllegalArgumentException();
                    result.add(new Block(id, x, y, rgb));
                }
            } catch (IllegalArgumentException ex) { throw new IOException("형식, 개수, 번호, 좌표 또는 색상 값이 잘못되었습니다.", ex); }
            return result;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BlockCreationAndDraggingFrame());
    }
}
