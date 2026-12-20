import java.awt.*;
import java.awt.event.*;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** 11장 동전 교환기 */
public class MoneyChangerFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    static final int[] UNIT = {50000, 10000, 1000, 500, 100, 50, 10, 1};
    static final String[] TEXT = {"오만원", "만원", "천원", "500원", "100원", "50원", "10원", "1원"};
    final MyPanel panel = new MyPanel();

    public MoneyChangerFrame() {
        setTitle("Money Changer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(panel);
        pack();
        setResizable(false); // 예시 코드의 절대 좌표 배치를 유지한다.
        setLocationRelativeTo(null);
        setVisible(true);
    }

    class MyPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        final JTextField source = new JTextField(30);
        final JTextField[] tf = new JTextField[8];
        final JCheckBox[] useUnit = new JCheckBox[8];
        final JButton calcBtn = new JButton("계산");
        final JLabel status = new JLabel("금액을 입력한 후 계산을 눌러주세요.");
        final JLabel summary = new JLabel(" ");
        final JLabel comparison = new JLabel(" ");
        final Color background = new Color(255, 249, 224);

        MyPanel() {
            setBackground(background);
            setLayout(null);
            setPreferredSize(new Dimension(570, 670));
            label("동전 교환기", 28, 18, 500, 36, 25, Font.BOLD);
            label("큰 금액부터 계산합니다.", 30, 59, 510, 24, 14, Font.PLAIN);
            label("금액", 30, 104, 60, 32, 16, Font.BOLD);
            source.setBounds(90, 104, 310, 34);
            source.setFont(new Font("Malgun Gothic", Font.PLAIN, 17));
            source.setHorizontalAlignment(JTextField.RIGHT);
            add(source);
            calcBtn.setBounds(417, 104, 120, 34);
            add(calcBtn);
            label("0~2,147,483,647원 · 쉼표 없이 정수로 입력", 90, 141, 450, 22, 12, Font.PLAIN);
            label("화폐", 65, 184, 130, 25, 14, Font.BOLD);
            label("계산된 개수", 240, 184, 150, 25, 14, Font.BOLD);
            label("교환에 사용", 426, 184, 120, 25, 14, Font.BOLD);
            for (int i = 0; i < UNIT.length; i++) {
                JLabel name = label(TEXT[i], 40, 220 + i * 36, 130, 28, 16, Font.PLAIN);
                name.setHorizontalAlignment(JLabel.RIGHT);
                tf[i] = new JTextField(30);
                tf[i].setBounds(210, 220 + i * 36, 165, 28);
                tf[i].setHorizontalAlignment(JTextField.CENTER);
                tf[i].setFont(new Font("Malgun Gothic", Font.PLAIN, 16));
                tf[i].setEditable(false);
                tf[i].setBackground(Color.WHITE);
                add(tf[i]);
                useUnit[i] = new JCheckBox("사용", true);
                useUnit[i].setBounds(434, 220 + i * 36, 90, 28);
                useUnit[i].setBackground(background);
                useUnit[i].addActionListener(e -> {
                    if (source.getText().trim().isEmpty()) clearResult("금액을 입력한 후 계산을 눌러주세요.");
                    else calculate();
                });
                add(useUnit[i]);
            }
            label("추가 기능: 사용할 화폐 선택", 30, 521, 500, 24, 14, Font.BOLD);
            label("체크를 해제하면 해당 화폐를 제외하고 다시 계산합니다.", 30, 547, 510, 23, 13, Font.PLAIN);
            status.setBounds(30, 580, 510, 24);
            status.setFont(new Font("Malgun Gothic", Font.BOLD, 14));
            add(status);
            summary.setBounds(30, 608, 510, 22);
            summary.setFont(new Font("Malgun Gothic", Font.PLAIN, 13));
            add(summary);
            comparison.setBounds(30, 635, 510, 22);
            comparison.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            add(comparison);
            calcBtn.addActionListener(new ActionListener() {
                @Override public void actionPerformed(ActionEvent e) { calculate(); }
            });
            source.addActionListener(e -> calculate());
            // 금액을 고친 뒤 이전 금액의 결과가 남아 있지 않게 한다.
            source.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) { changed(); }
                public void removeUpdate(DocumentEvent e) { changed(); }
                public void changedUpdate(DocumentEvent e) { changed(); }
                private void changed() { clearResult("금액을 입력한 후 계산을 눌러주세요."); }
            });
        }

        private JLabel label(String text, int x, int y, int w, int h, int size, int style) {
            JLabel label = new JLabel(text);
            label.setFont(new Font("Malgun Gothic", style, size));
            label.setBounds(x, y, w, h);
            add(label);
            return label;
        }

        void clearResult(String message) {
            for (JTextField field : tf) field.setText("");
            status.setForeground(new Color(70, 70, 70)); status.setText(message);
            summary.setText(" "); comparison.setText(" ");
        }

        void calculate() {
            try {
                int amount = parseAmount(source.getText());
                boolean[] selected = new boolean[UNIT.length];
                for (int i = 0; i < selected.length; i++) selected[i] = useUnit[i].isSelected();
                Result result = exchange(amount, selected);
                for (int i = 0; i < tf.length; i++) {
                    tf[i].setText(Integer.toString(result.counts[i]));
                    tf[i].setBackground(selected[i] ? Color.WHITE : new Color(235, 235, 235));
                }
                if (result.remainder == 0) {
                    status.setForeground(new Color(0, 110, 70));
                    status.setText("정확히 교환할 수 있습니다.");
                    boolean[] all = new boolean[UNIT.length]; Arrays.fill(all, true);
                    int baseline = exchange(amount, all).total;
                    comparison.setText(String.format("전체 화폐 사용 시 %,d개 → 현재 선택 %,d개 (%,d개 증가)", baseline, result.total, result.total - baseline));
                } else {
                    status.setForeground(new Color(170, 70, 0));
                    status.setText(String.format("선택한 화폐로는 %,d원이 남습니다.", result.remainder));
                    comparison.setText("남은 금액까지 교환하려면 더 작은 화폐를 선택하세요.");
                }
                summary.setText(String.format("입력 %,d원  |  교환 %,d원  |  화폐 총 %,d개", amount, amount - result.remainder, result.total));
            } catch (IllegalArgumentException ex) {
                clearResult(ex.getMessage());
                status.setForeground(new Color(180, 35, 35));
            }
        }
    }

    static int parseAmount(String text) {
        String input = text.trim();
        if (input.isEmpty()) throw new IllegalArgumentException("금액을 입력해주세요.");
        if (!input.matches("[0-9]+")) throw new IllegalArgumentException("금액은 쉼표 없이 0 이상의 정수로 입력해주세요.");
        try { return Integer.parseInt(input); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException("입력 가능한 최대 금액은 2,147,483,647원입니다."); }
    }

    static class Result {
        final int[] counts;
        final int remainder, total;
        Result(int[] counts, int remainder, int total) {
            this.counts = counts; this.remainder = remainder; this.total = total;
        }
    }

    /** 예시의 나눗셈/나머지 계산에 선택 여부 확인을 추가한다. */
    static Result exchange(int money, boolean[] selected) {
        if (money < 0 || selected == null || selected.length != UNIT.length)
            throw new IllegalArgumentException("금액 또는 화폐 선택 정보가 올바르지 않습니다.");
        boolean any = false;
        for (boolean use : selected) any |= use;
        if (!any) throw new IllegalArgumentException("교환에 사용할 화폐를 한 종류 이상 선택해주세요.");
        int[] counts = new int[UNIT.length];
        int total = 0;
        for (int i = 0; i < UNIT.length; i++) {
            if (!selected[i]) continue;
            counts[i] = money / UNIT[i];
            money = money % UNIT[i];
            total += counts[i];
        }
        return new Result(counts, money, total);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MoneyChangerFrame());
    }
}
