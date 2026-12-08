import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class PixelButton extends JButton {
    private Color faceColor;

    public PixelButton(String text, Color faceColor) {
        super(text);
        this.faceColor = faceColor;
        setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
        setForeground(PixelTheme.TEXT_DARK);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public void setFaceColor(Color faceColor) {
        this.faceColor = faceColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        int u = 2;

        ButtonModel model = getModel();
        boolean pressed = model.isPressed();
        boolean rollover = model.isRollover();

        Color base = faceColor;
        if (!isEnabled()) {
            base = PixelTheme.PARCHMENT_DARK;
        } else if (pressed) {
            base = shiftColor(faceColor, -22);
        } else if (rollover) {
            base = shiftColor(faceColor, 14);
        }

        Color highlight = shiftColor(base, 36);
        Color shadow = shiftColor(base, -38);

        int offsetY = 0;
        if (pressed) {
            offsetY = u;
        }

        g2.setColor(PixelTheme.OUTLINE);
        g2.fillRect(u, 0, w - u * 2, h);
        g2.fillRect(0, u, w, h - u * 2);

        g2.setColor(base);
        g2.fillRect(u, u, w - u * 2, h - u * 2);

        if (!pressed) {
            g2.setColor(highlight);
            g2.fillRect(u, u, w - u * 2, u);
            g2.fillRect(u, u, u, h - u * 2);

            g2.setColor(shadow);
            g2.fillRect(u, h - u * 2, w - u * 2, u);
            g2.fillRect(w - u * 2, u, u, h - u * 2);
        } else {
            g2.setColor(shadow);
            g2.fillRect(u, u, w - u * 2, u);
            g2.fillRect(u, u, u, h - u * 2);
        }

        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        String text = getText();
        if (text != null) {
            int tx = (w - fm.stringWidth(text)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent() + offsetY;
            if (!isEnabled()) {
                g2.setColor(new Color(130, 110, 90));
            } else {
                g2.setColor(getForeground());
            }
            g2.drawString(text, tx, ty);
        }

        g2.dispose();
    }

    private Color shiftColor(Color c, int delta) {
        int r = clamp(c.getRed() + delta);
        int g = clamp(c.getGreen() + delta);
        int b = clamp(c.getBlue() + delta);
        return new Color(r, g, b);
    }

    private int clamp(int v) {
        if (v < 0) {
            return 0;
        }
        if (v > 255) {
            return 255;
        }
        return v;
    }
}
