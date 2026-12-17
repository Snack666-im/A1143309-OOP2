// Ch18_11, 骰子遊戲客戶端（Swing 視窗 + Socket）＋ 排行榜
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import javax.swing.*;

public class Ch18_11 extends JFrame {
    private DicePanel[] dice = new DicePanel[4];  // 0,1 玩家; 2,3 莊家
    private JLabel lblMsg = new JLabel("按「擲骰子」開始", JLabel.CENTER);
    private JLabel lblScore = new JLabel("勝0 敗0 和0", JLabel.CENTER);
    private JButton btnRoll = new JButton("擲骰子");
    private JButton btnRank = new JButton("排行榜");
    private int win, lose, tie;
    private BufferedReader in;
    private PrintWriter out;

    public Ch18_11(String host, String name) throws IOException {
        super("網路骰子對戰 - " + name);
        Socket s = new Socket(host, 2525);            // 連上伺服器
        in = new BufferedReader(
                 new InputStreamReader(s.getInputStream(), "UTF-8"));
        out = new PrintWriter(new OutputStreamWriter(
                 s.getOutputStream(), "UTF-8"), true);   // 自動 flush

        out.println("NAME " + name);                  // 先向伺服器登記名稱
        in.readLine();                                // 讀掉伺服器回的 OK

        JPanel board = new JPanel(new GridLayout(2, 3, 12, 12));
        board.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        Color blue = new Color(30, 110, 200);
        Color red = new Color(210, 60, 50);
        board.add(new JLabel(name, JLabel.CENTER));   // 顯示玩家名稱
        board.add(dice[0] = new DicePanel(blue));
        board.add(dice[1] = new DicePanel(blue));
        board.add(new JLabel("莊家", JLabel.CENTER));
        board.add(dice[2] = new DicePanel(red));
        board.add(dice[3] = new DicePanel(red));

        lblMsg.setFont(new Font(Font.DIALOG, Font.BOLD, 20));
        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.add(btnRoll);
        buttons.add(btnRank);
        JPanel bottom = new JPanel(new GridLayout(3, 1, 5, 5));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 15, 15, 15));
        bottom.add(lblMsg);
        bottom.add(lblScore);
        bottom.add(buttons);
        add(board, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        btnRoll.addActionListener(e -> roll());
        btnRank.addActionListener(e -> showRank());
        addWindowListener(new WindowAdapter() {   // 關窗時通知伺服器
            public void windowClosing(WindowEvent e) {
                out.println("BYE");
            }
        });
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    // 送出請求期間兩個按鈕都停用，避免 ROLL 與 RANK 的回應讀錯
    private void setButtons(boolean on) {
        btnRoll.setEnabled(on);
        btnRank.setEnabled(on);
    }

    private void roll() {
        setButtons(false);
        new SwingWorker<String, Void>() {
            protected String doInBackground() throws Exception {
                out.println("ROLL");                  // 送出擲骰請求
                return in.readLine();                 // 等候伺服器回應
            }
            protected void done() {
                try {
                    animate(get().split(","));
                } catch (Exception ex) {
                    lblMsg.setText("與伺服器的連線中斷");
                }
            }
        }.execute();
    }

    private void showRank() {
        setButtons(false);
        new SwingWorker<String, Void>() {
            protected String doInBackground() throws Exception {
                out.println("RANK");                  // 查詢排行榜
                return in.readLine();                 // 例: 小明:5,阿華:3,小美:1
            }
            protected void done() {
                try {
                    String line = get();
                    StringBuilder sb = new StringBuilder("勝場排行榜\n\n");
                    if (line == null || line.isEmpty()) {
                        sb.append("目前還沒有資料");
                    } else {
                        String[] items = line.split(",");
                        for (int i = 0; i < items.length; i++) {
                            String[] kv = items[i].split(":");
                            sb.append("第 ").append(i + 1).append(" 名  ")
                              .append(kv[0]).append("  ")
                              .append(kv[1]).append(" 勝\n");
                        }
                    }
                    JOptionPane.showMessageDialog(Ch18_11.this, sb.toString(),
                            "排行榜", JOptionPane.INFORMATION_MESSAGE);
                    setButtons(true);
                } catch (Exception ex) {
                    lblMsg.setText("與伺服器的連線中斷");
                }
            }
        }.execute();
    }

    private void animate(String[] r) {                // 骰子滾動動畫
        int[] tick = {0};
        Timer t = new Timer(60, e -> {
            for (DicePanel d : dice)
                d.setValue((int) (Math.random() * 6) + 1);
            if (++tick[0] == 12) {
                ((Timer) e.getSource()).stop();
                showResult(r);
            }
        });
        t.start();
    }

    private void showResult(String[] r) {
        for (int i = 0; i < 4; i++)
            dice[i].setValue(Integer.parseInt(r[i]));
        int p = dice[0].getValue() + dice[1].getValue();
        int d = dice[2].getValue() + dice[3].getValue();
        String msg;
        if (r[4].equals("WIN"))       { win++;  msg = "你贏了！"; }
        else if (r[4].equals("LOSE")) { lose++; msg = "莊家贏！"; }
        else                          { tie++;  msg = "平手！"; }
        lblMsg.setText(msg + " " + p + " : " + d);
        lblScore.setText("勝" + win + " 敗" + lose + " 和" + tie);
        setButtons(true);
    }

    public static void main(String[] args) {
        String host = (args.length > 0) ? args[0] : "127.0.0.1";
        SwingUtilities.invokeLater(() -> {
            String name = JOptionPane.showInputDialog(null, "請輸入玩家名稱：");
            if (name == null) return;                 // 按取消就結束
            name = name.trim();
            if (name.isEmpty()) name = "玩家";
            try {
                new Ch18_11(host, name).setVisible(true);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null,
                        "無法連線，請先執行 Ch18_10 伺服器");
            }
        });
    }
}

// 骰子面板：用 Graphics 畫出 1~6 點（貼在 Ch18_11.java 最下方）
class DicePanel extends JPanel {
    private int value = 1;
    private Color color;

    DicePanel(Color color) {
        this.color = color;
        setPreferredSize(new Dimension(90, 90));
    }

    void setValue(int v) { value = v; repaint(); }   // 改點數後重畫
    int getValue() { return value; }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 10, h = getHeight() - 10;
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(5, 5, w, h, 20, 20);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(3));
        g2.drawRoundRect(5, 5, w, h, 20, 20);

        int L = 5 + w / 4, M = 5 + w / 2, R = 5 + w * 3 / 4;   // 左中右
        int T = 5 + h / 4, C = 5 + h / 2, B = 5 + h * 3 / 4;   // 上中下
        int[][][] pips = {
            {},
            {{M, C}},
            {{L, T}, {R, B}},
            {{L, T}, {M, C}, {R, B}},
            {{L, T}, {R, T}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {M, C}, {L, B}, {R, B}},
            {{L, T}, {R, T}, {L, C}, {R, C}, {L, B}, {R, B}}
        };
        int rad = w / 10;
        for (int[] p : pips[value])
            g2.fillOval(p[0] - rad, p[1] - rad, rad * 2, rad * 2);
    }
}
