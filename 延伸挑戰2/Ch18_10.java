// Ch18_10, 骰子遊戲伺服器（可同時服務多位玩家）＋ 排行榜
// 協定：
//   NAME 小明  → 登記玩家名稱，回傳 OK
//   ROLL       → 擲骰，回傳 3,5,2,4,WIN
//   RANK       → 回傳前三名，例: 小明:5,阿華:3,小美:1（沒有資料回傳空字串）
//   BYE        → 離開
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Ch18_10 {
    // 所有玩家的勝場數；多條執行緒同時存取，所以用 ConcurrentHashMap
    static Map<String, Integer> wins = new ConcurrentHashMap<>();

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
        String name = s.getInetAddress().getHostAddress();   // 沒送 NAME 時用 IP 當名稱
        try (BufferedReader in = new BufferedReader(
                 new InputStreamReader(s.getInputStream(), "UTF-8"));
             PrintWriter out = new PrintWriter(new OutputStreamWriter(
                 s.getOutputStream(), "UTF-8"), true)) {
            String cmd;
            while ((cmd = in.readLine()) != null) {   // 讀取玩家指令
                if (cmd.startsWith("NAME ")) {
                    // 去掉協定會用到的 , 與 : 避免格式被破壞
                    String n = cmd.substring(5).trim().replaceAll("[,:]", "_");
                    if (!n.isEmpty()) name = n;
                    wins.putIfAbsent(name, 0);        // 新玩家從 0 勝開始
                    System.out.println("玩家登記名稱: " + name);
                    out.println("OK");
                } else if (cmd.equals("ROLL")) {
                    int p1 = roll(rnd), p2 = roll(rnd);   // 玩家兩顆
                    int d1 = roll(rnd), d2 = roll(rnd);   // 莊家兩顆
                    int p = p1 + p2, d = d1 + d2;
                    String r = (p > d) ? "WIN" : (p < d) ? "LOSE" : "TIE";
                    if (r.equals("WIN"))
                        wins.merge(name, 1, Integer::sum);   // 勝場 +1（執行緒安全）
                    out.println(p1 + "," + p2 + "," + d1 + "," + d2
                                + "," + r);       // 例: 3,5,2,4,WIN
                } else if (cmd.equals("RANK")) {
                    out.println(top3());              // 例: 小明:5,阿華:3,小美:1
                } else if (cmd.equals("BYE")) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("連線中斷: " + e.getMessage());
        }
        System.out.println("玩家離開: " + name);
    }

    // 依勝場由多到少排序，取前三名，組成 名稱:勝場,名稱:勝場 的字串
    static String top3() {
        List<Map.Entry<String, Integer>> list = new ArrayList<>(wins.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());
        StringJoiner sj = new StringJoiner(",");
        for (int i = 0; i < Math.min(3, list.size()); i++)
            sj.add(list.get(i).getKey() + ":" + list.get(i).getValue());
        return sj.toString();
    }

    static int roll(Random rnd) { return rnd.nextInt(6) + 1; }   // 1~6 點
}
