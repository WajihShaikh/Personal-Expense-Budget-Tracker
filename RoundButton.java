import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

// flat button with round corners that changes color when mouse is over it
public class RoundButton extends JButton {

    private Color normal;
    private Color hover;
    private Color current;

    public RoundButton(String text, Color normalColor, Color hoverColor) {
        super(text);
        normal = normalColor;
        hover = hoverColor;
        current = normal;

        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                current = hover;
                repaint();
            }

            public void mouseExited(MouseEvent e) {
                current = normal;
                repaint();
            }
        });
    }

    public void setColors(Color normal, Color hover) {
        this.normal = normal;
        this.hover = hover;
        current = normal;
        repaint();
    }

    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(current);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
        g2.dispose();
        super.paintComponent(g);
    }
}
