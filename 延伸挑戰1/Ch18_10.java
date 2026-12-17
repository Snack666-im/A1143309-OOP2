// Ch18_10, 骰子遊戲伺服器（可同時服務多位玩家）＋ 豹子規則
import java.io.*;
import java.net.*;
import java.util.Random;

public class Ch18_10 {
    public static void main(String[] args) throws IOException {
        ServerSocket svs = new ServerSocket(2525);
        System.out.println("骰子伺服器啟動，等候玩家連線...");
        while (true) {
            Socket s = svs.accept();                  // 等候玩家連線
            System.out.println("玩家加入: " + s.getInetAddress());
            new Thread(() -> serve(s)).start();   // 一位玩家一條執行緒
        }
    }

    static void serve(Socket s) {
        Random rnd = new Random();
        try (BufferedReader in = new BufferedReader(
                 new InputStreamReader(s.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                 s.getOutputStream(), "UTF-8"), true)) {
            String cmd;
            while ((cmd = in.readLine()) != null) {   // 讀取玩家指令
                if (cmd.equals("ROLL")) {
                    int p1 = roll(rnd), p2 = roll(rnd);   // 玩家兩顆
                    int d1 = roll(rnd), d2 = roll(rnd);   // 莊家兩顆
                    String r = judge(p1, p2, d1, d2);     // 豹子規則判定
                    out.println(p1 + "," + p2 + "," + d1 + "," + d2
                                + "," + r);       // 例: 3,3,2,6,WIN
                } else if (cmd.equals("BYE")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("連線中斷: " + e.getMessage());
        }
        System.out.println("玩家離開");
    }

    static int roll(Random rnd) { return rnd.nextInt(6) + 1; }   // 1~6 點

    static boolean isLeopard(int a, int b) { return a == b; }    // 兩顆相同 = 豹子

    // 豹子勝過非豹子；兩邊都是（或都不是）豹子時再比點數總和
    static String judge(int p1, int p2, int d1, int d2) {
        boolean pL = isLeopard(p1, p2), dL = isLeopard(d1, d2);
        if (pL && !dL) return "WIN";
        if (!pL && dL) return "LOSE";
        int p = p1 + p2, d = d1 + d2;
        return (p > d) ? "WIN" : (p < d) ? "LOSE" : "TIE";
    }
}
