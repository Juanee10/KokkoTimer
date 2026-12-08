import javax.swing.JProgressBar;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class PixelProgressBar extends JProgressBar {
    private Color barFillColor;
    private Color barHighlightColor;
    private Color barTrackColor;

    public PixelProgressBar() {
        super(0, 100);
        this.barFillColor = new Color(240, 175, 65);
        this.barHighlightColor = new Color(255, 220, 120);
        this.barTrackColor = PixelTheme.PARCHMENT_DARK;
        setOpaque(false);
        setBorderPainted(false);
        setStringPainted(false);
        setPreferredSize(new Dimension(200, 16));
    }

    public void setBarColors(Color fill, Color highlight, Color track) {
        this.barFillColor = fill;
        this.barHighlightColor = highlight;
        this.barTrackColor = track;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        int u = 2;

        g2.setColor(PixelTheme.OUTLINE);
        g2.fillRect(0, 0, w, h);

        g2.setColor(PixelTheme.WOOD_DARK);
        g2.fillRect(u, u, w - u * 2, h - u * 2);

        int innerX = u * 2;
        int innerY = u * 2;
        int innerW = w - u * 4;
        int innerH = h - u * 4;

        if (innerW > 0 && innerH > 0) {
            g2.setColor(barTrackColor);
            g2.fillRect(innerX, innerY, innerW, innerH);

            int min = getMinimum();
            int max = getMaximum();
            int val = getValue();
            if (max > min && val > min) {
                double ratio = (double) (val - min) / (double) (max - min);
                if (ratio > 1.0) {
                    ratio = 1.0;
                }
                int fillW = (int) Math.round(innerW * ratio);
                if (fillW > 0) {
                    g2.setColor(barFillColor);
                    g2.fillRect(innerX, innerY, fillW, innerH);

                    int hiH = Math.max(2, innerH / 3);
                    g2.setColor(barHighlightColor);
                    g2.fillRect(innerX, innerY, fillW, hiH);

                    int segStep = 14;
                    g2.setColor(new Color(92, 51, 30, 55));
                    for (int sx = innerX + segStep; sx < innerX + fillW - 2; sx += segStep) {
                        g2.fillRect(sx, innerY, u, innerH);
                    }
                }
            }
        }

        g2.dispose();
    }
}
