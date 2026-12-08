import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

public class PixelArt {
    private static final Map<String, BufferedImage> CACHE = new HashMap<String, BufferedImage>();

    public static BufferedImage build(String[] rows, String keys, Color[] colors) {
        if (rows == null || rows.length == 0) {
            throw new IllegalArgumentException("Sprite rows cannot be empty");
        }
        int height = rows.length;
        int width = rows[0].length();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int y = 0; y < height; y++) {
            String row = rows[y];
            if (row.length() != width) {
                throw new IllegalArgumentException("Row " + y + " length " + row.length() + " != " + width);
            }
            for (int x = 0; x < width; x++) {
                char ch = row.charAt(x);
                if (ch == '.') {
                    continue;
                }
                int keyIndex = keys.indexOf(ch);
                if (keyIndex < 0 || keyIndex >= colors.length) {
                    throw new IllegalArgumentException("Unknown pixel key '" + ch + "' at row " + y + ", col " + x);
                }
                img.setRGB(x, y, colors[keyIndex].getRGB());
            }
        }
        return img;
    }

    public static BufferedImage getCached(String cacheKey, String[] rows, String keys, Color[] colors) {
        BufferedImage img = CACHE.get(cacheKey);
        if (img == null) {
            img = build(rows, keys, colors);
            CACHE.put(cacheKey, img);
        }
        return img;
    }

    /**
     * 픽셀 스프라이트를 좌우로 정확히 반전한 새 BufferedImage를 생성한다.
     */
    public static BufferedImage flipHorizontal(BufferedImage src) {
        int width = src.getWidth();
        int height = src.getHeight();
        BufferedImage dst = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y = y + 1) {
            for (int x = 0; x < width; x = x + 1) {
                int pixel = src.getRGB(x, y);
                dst.setRGB(width - 1 - x, y, pixel);
            }
        }
        return dst;
    }

    /**
     * 좌우 반전된 스프라이트를 캐시에서 조회하거나 없으면 생성하여 보관한다.
     */
    public static BufferedImage getCachedFlipped(String cacheKey, BufferedImage src) {
        BufferedImage img = CACHE.get(cacheKey);
        if (img == null) {
            img = flipHorizontal(src);
            CACHE.put(cacheKey, img);
        }
        return img;
    }

    public static void drawBottomCenter(Graphics2D g, BufferedImage img, int cx, int bottomY,
                                        int unit, int offsetXpx, int offsetYpx) {
        Object oldInterp = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        Object oldAA = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        int drawW = img.getWidth() * unit;
        int drawH = img.getHeight() * unit;
        int drawX = cx - (drawW / 2) + offsetXpx;
        int drawY = bottomY - drawH + offsetYpx;

        g.drawImage(img, drawX, drawY, drawW, drawH, null);

        if (oldInterp != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }
        if (oldAA != null) {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, oldAA);
        }
    }
}
