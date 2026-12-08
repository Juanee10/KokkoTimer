import java.awt.Color;
import java.awt.Font;

public class PixelTheme {
    public static final Color OUTLINE = new Color(52, 28, 18);
    public static final Color WOOD_DARK = new Color(92, 51, 30);
    public static final Color WOOD = new Color(176, 101, 50);
    public static final Color WOOD_LIGHT = new Color(222, 150, 80);

    public static final Color PARCHMENT = new Color(247, 222, 170);
    public static final Color PARCHMENT_LIGHT = new Color(255, 240, 205);
    public static final Color PARCHMENT_DARK = new Color(226, 190, 130);

    public static final Color TEXT_DARK = new Color(60, 34, 20);
    public static final Color TEXT_CREAM = new Color(255, 236, 200);

    public static Font getPixelFont(int style, int size) {
        return new Font("돋움", style, size);
    }
}
