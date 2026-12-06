import javax.swing.*;
import java.awt.*;

// simple rounded progress bar (looks better than JProgressBar)
public class BarPanel extends JPanel {

    private int percent = 0;
    private Color color;
    private Color track = new Color(234, 237, 244);

    public BarPanel(Color color, int height) {
        this.color = color;
        setOpaque(false);
        setPreferredSize(new Dimension(100, height));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
    }

    public void setPercent(int p) {
        if (p < 0) {
            p = 0;
        }
        if (p > 100) {
            p = 100;
        }
        percent = p;
        repaint();
    }

    public void setColor(Color c) {
        color = c;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(track);
        g2.fillRoundRect(0, 0, w, h, h, h);

        int filled = w * percent / 100;
        if (filled > 0) {
            if (filled < h) {
                filled = h;
            }
            g2.setColor(color);
            g2.fillRoundRect(0, 0, filled, h, h, h);
        }
        g2.dispose();
    }
}
