import java.awt.*;
import java.awt.geom.*;
import javax.swing.*;
public class MyHouse extends JPanel {

	protected void paintComponent(Graphics g) {
        super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g;
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

		// 1. 天空與草地
        g2.setColor(new Color(135,206,235));
        g2.fillRect(0, 0, 500, 300);
        g2.setColor(Color.GREEN);
		g2.fillRect(0, 300, 500, 100);
		
		//2太陽
		g2.setColor(Color.YELLOW);
		g2.fillOval(390, 35, 65, 65);
		
		// 光芒
		double cx = 422.5;   // 圓心 x座標
		double cy = 67.5;    // 圓心 y座標
		int r1 = 40;         // 光芒起點（略大於圓半徑 32.5）
		int r2 = 60;         // 光芒終點

		for (int i = 0; i < 8; i++) {
			double angle = 2 * Math.PI * i / 8;   // 每條相隔 45 度
			int x1 = (int)(cx + r1 * Math.cos(angle));
			int y1 = (int)(cy + r1 * Math.sin(angle));
			int x2 = (int)(cx + r2 * Math.cos(angle));
			int y2 = (int)(cy + r2 * Math.sin(angle));
			g2.drawLine(x1, y1, x2, y2);
		}
        //3雲朵
		g2.setColor(Color.WHITE);
		g2.fillOval(50, 70, 80, 50);
		g2.fillOval(140, 70, 80, 50);
		g2.fillOval(90, 45, 90, 65);
		
		//4房子本身
		g2.setColor(new Color(252,242,206));
		g2.fillRect(150, 180, 200, 160);
		g2.setColor(Color.BLACK);
		g2.drawRect(150, 180, 200, 160);
		
		//5屋頂
		g2.setColor(Color.RED);
		g2.drawLine(125, 180, 375, 180);
		g2.drawLine(125, 180, 250, 100);
		g2.drawLine(250, 100, 375, 180);
		
		//6門
		g2.setColor(new Color(176, 99, 22));
		g2.fillRoundRect(220, 250, 60, 90,20,20);
		g2.setColor(Color.YELLOW);
		g2.fillOval(265, 290, 10, 10);
		
		//7窗戶
		g2.setColor(Color.WHITE);
		g2.fillRect(165, 210, 50, 50);
		g2.fillRect(285, 210, 50, 50);
		g2.setColor(Color.BLACK);
		g2.drawRect(165, 210, 50, 50);
		g2.drawRect(285, 210, 50, 50);
		
		g2.drawLine(165, 235, 215, 235);
		g2.drawLine(190, 210, 190, 260);
		g2.drawLine(285, 235, 335, 235);
		g2.drawLine(310, 210, 310, 260);
		
		g2.drawString("A1143309 施睿哲",400,370);
        
    }
	public static void main(String[] args) {
        JFrame frame = new JFrame("我的小房子");
        MyHouse panel = new MyHouse();
        panel.setPreferredSize(new Dimension(500, 400));
        frame.add(panel);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}