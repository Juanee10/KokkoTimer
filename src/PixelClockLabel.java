import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class PixelClockLabel extends JComponent {
    private static final String[][] DIGITS = {
        { // 0 (5x7)
            ".###.",
            "##.##",
            "##.##",
            "##.##",
            "##.##",
            "##.##",
            ".###."
        },
        { // 1
            "..##.",
            ".###.",
            "..##.",
            "..##.",
            "..##.",
            "..##.",
            ".####"
        },
        { // 2
            ".###.",
            "##.##",
            "...##",
            "..##.",
            ".##..",
            "##...",
            "#####"
        },
        { // 3
            ".###.",
            "##.##",
            "...##",
            "..##.",
            "...##",
            "##.##",
            ".###."
        },
        { // 4
            "...##",
            "..###",
            ".####",
            "##.##",
            "#####",
            "...##",
            "...##"
        },
        { // 5
            "#####",
            "##...",
            "####.",
            "...##",
            "...##",
            "##.##",
            ".###."
        },
        { // 6
            ".###.",
            "##...",
            "####.",
            "##.##",
            "##.##",
            "##.##",
            ".###."
        },
        { // 7
            "#####",
            "##.##",
            "...##",
            "..##.",
            "..##.",
            ".##..",
            ".##.."
        },
        { // 8
            ".###.",
            "##.##",
            "##.##",
            ".###.",
            "##.##",
            "##.##",
            ".###."
        },
        { // 9
            ".###.",
            "##.##",
            "##.##",
            ".####",
            "...##",
            "##.##",
            ".###."
        }
    };

    private static final String[] COLON = {
        "...",
        ".#.",
        ".#.",
        "...",
        ".#.",
        ".#.",
        "..."
    };

    private String text;
    private int pixelUnit;

    public PixelClockLabel(String initialText) {
        this.text = initialText;
        this.pixelUnit = 5;
        setOpaque(false);
    }

    public void setText(String text) {
        if (text == null) {
            text = "";
        }
        if (!text.equals(this.text)) {
            this.text = text;
            repaint();
        }
    }

    public String getText() {
        return this.text;
    }

    public void setPixelUnit(int unit) {
        if (unit < 2) {
            unit = 2;
        }
        if (unit > 6) {
            unit = 6;
        }
        this.pixelUnit = unit;
        revalidate();
        repaint();
    }

    private int measureTextUnits() {
        int units = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (i > 0) {
                units = units + 1;
            }
            if (ch == ':') {
                units = units + 3;
            } else if (ch >= '0' && ch <= '9') {
                units = units + 5;
            } else {
                units = units + 3;
            }
        }
        return units;
    }

    @Override
    public Dimension getPreferredSize() {
        int u = pixelUnit;
        int w = (measureTextUnits() * u) + 16;
        int h = (7 * u) + 10;
        return new Dimension(w, h);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int u = pixelUnit;
        int totalUnits = measureTextUnits();
        int totalW = totalUnits * u;
        int totalH = 7 * u;

        if (totalW > getWidth() - 8 && u > 2) {
            u = Math.max(2, (getWidth() - 8) / Math.max(1, totalUnits));
            totalW = totalUnits * u;
            totalH = 7 * u;
        }

        int startX = (getWidth() - totalW) / 2;
        int startY = (getHeight() - totalH) / 2;

        Color shadowColor = new Color(210, 172, 112);
        Color bodyColor = PixelTheme.OUTLINE;
        Color hiColor = PixelTheme.WOOD_DARK;

        int curX = startX;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            String[] glyph = null;
            int glyphW = 3;

            if (ch >= '0' && ch <= '9') {
                glyph = DIGITS[ch - '0'];
                glyphW = 5;
            } else if (ch == ':') {
                glyph = COLON;
                glyphW = 3;
            }

            if (glyph != null) {
                // 1. 픽셀 그림자 (1 unit 우하단)
                g2.setColor(shadowColor);
                for (int r = 0; r < glyph.length; r++) {
                    String row = glyph[r];
                    for (int c = 0; c < row.length(); c++) {
                        if (row.charAt(c) == '#') {
                            g2.fillRect(curX + (c * u) + u, startY + (r * u) + u, u, u);
                        }
                    }
                }

                // 2. 메인 도트 본체
                for (int r = 0; r < glyph.length; r++) {
                    String row = glyph[r];
                    for (int c = 0; c < row.length(); c++) {
                        if (row.charAt(c) == '#') {
                            if (r == 0) {
                                g2.setColor(hiColor);
                            } else {
                                g2.setColor(bodyColor);
                            }
                            g2.fillRect(curX + (c * u), startY + (r * u), u, u);
                        }
                    }
                }
            }

            curX = curX + ((glyphW + 1) * u);
        }

        g2.dispose();
    }
}
