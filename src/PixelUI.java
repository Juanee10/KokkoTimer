import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSpinner;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.ComboPopup;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

public class PixelUI {

    public static class PixelLabel extends JLabel {
        public PixelLabel(String text, int align) {
            super(text, align);
            setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
            setForeground(PixelTheme.TEXT_DARK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    public static class PixelCheckBox extends JCheckBox {
        public PixelCheckBox(String text) {
            super(text);
            setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
            setForeground(PixelTheme.TEXT_DARK);
            setOpaque(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setIcon(new PixelCheckIcon(false));
            setSelectedIcon(new PixelCheckIcon(true));
            setIconTextGap(6);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    private static class PixelCheckIcon implements Icon {
        private final boolean checked;

        public PixelCheckIcon(boolean checked) {
            this.checked = checked;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(PixelTheme.OUTLINE);
            g2.fillRect(x, y, 14, 14);
            g2.setColor(PixelTheme.PARCHMENT_LIGHT);
            g2.fillRect(x + 2, y + 2, 10, 10);

            if (checked) {
                g2.setColor(new Color(78, 152, 72));
                g2.fillRect(x + 3, y + 7, 2, 2);
                g2.fillRect(x + 5, y + 9, 2, 2);
                g2.fillRect(x + 7, y + 7, 2, 2);
                g2.fillRect(x + 9, y + 5, 2, 2);
                g2.fillRect(x + 10, y + 3, 2, 2);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }

    public static PixelLabel createLabel(String text) {
        return createLabel(text, Font.BOLD, 12, SwingConstants.LEFT);
    }

    public static PixelLabel createLabel(String text, int style, int size, int align) {
        PixelLabel label = new PixelLabel(text, align);
        label.setFont(PixelTheme.getPixelFont(style, size));
        label.setForeground(PixelTheme.TEXT_DARK);
        return label;
    }

    public static void styleComboBox(JComboBox<String> box) {
        box.setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
        box.setBackground(PixelTheme.PARCHMENT_LIGHT);
        box.setForeground(PixelTheme.TEXT_DARK);
        box.setFocusable(false);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PixelTheme.OUTLINE, 2),
                BorderFactory.createLineBorder(PixelTheme.WOOD_LIGHT, 1)
        ));

        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, false);
                lbl.setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                if (isSelected) {
                    lbl.setBackground(PixelTheme.WOOD_LIGHT);
                    lbl.setForeground(PixelTheme.TEXT_DARK);
                } else {
                    lbl.setBackground(PixelTheme.PARCHMENT_LIGHT);
                    lbl.setForeground(PixelTheme.TEXT_DARK);
                }
                return lbl;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                super.paintComponent(g2);
                g2.dispose();
            }
        });

        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        int w = getWidth();
                        int h = getHeight();
                        g2.setColor(PixelTheme.WOOD);
                        g2.fillRect(0, 0, w, h);
                        g2.setColor(PixelTheme.WOOD_LIGHT);
                        g2.fillRect(0, 0, w, 2);
                        g2.fillRect(0, 0, 2, h);
                        g2.setColor(PixelTheme.WOOD_DARK);
                        g2.fillRect(0, h - 2, w, 2);
                        g2.fillRect(w - 2, 0, 2, h);

                        int cx = w / 2;
                        int cy = h / 2;
                        g2.setColor(PixelTheme.PARCHMENT_LIGHT);
                        g2.fillRect(cx - 4, cy - 2, 8, 2);
                        g2.fillRect(cx - 2, cy, 4, 2);
                        g2.fillRect(cx - 1, cy + 2, 2, 2);
                        g2.dispose();
                    }
                };
                arrow.setBorder(BorderFactory.createMatteBorder(0, 2, 0, 0, PixelTheme.OUTLINE));
                arrow.setFocusPainted(false);
                arrow.setContentAreaFilled(false);
                arrow.setCursor(new Cursor(Cursor.HAND_CURSOR));
                return arrow;
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = new BasicComboPopup(comboBox);
                popup.setBorder(BorderFactory.createLineBorder(PixelTheme.OUTLINE, 2));
                return popup;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(PixelTheme.PARCHMENT_LIGHT);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
        spinner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PixelTheme.OUTLINE, 2),
                BorderFactory.createLineBorder(PixelTheme.WOOD_LIGHT, 1)
        ));
        spinner.setPreferredSize(new Dimension(56, 26));

        spinner.setUI(new BasicSpinnerUI() {
            @Override
            protected Component createNextButton() {
                JButton btn = createPixelStepButton(true);
                installNextButtonListeners(btn);
                return btn;
            }

            @Override
            protected Component createPreviousButton() {
                JButton btn = createPixelStepButton(false);
                installPreviousButtonListeners(btn);
                return btn;
            }
        });

        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JFormattedTextField tf = ((JSpinner.DefaultEditor) editor).getTextField();
            tf.setFont(PixelTheme.getPixelFont(Font.BOLD, 12));
            tf.setForeground(PixelTheme.TEXT_DARK);
            tf.setBackground(PixelTheme.PARCHMENT_LIGHT);
            tf.setHorizontalAlignment(SwingConstants.CENTER);
            tf.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
            tf.setCaretColor(PixelTheme.OUTLINE);
        }
    }

    private static JButton createPixelStepButton(final boolean isUp) {
        JButton btn = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                int w = getWidth();
                int h = getHeight();
                if (getModel().isPressed()) {
                    g2.setColor(PixelTheme.WOOD_DARK);
                } else {
                    g2.setColor(PixelTheme.WOOD);
                }
                g2.fillRect(0, 0, w, h);
                g2.setColor(PixelTheme.WOOD_LIGHT);
                g2.fillRect(0, 0, w, 1);
                g2.setColor(PixelTheme.OUTLINE);
                g2.fillRect(0, 0, 2, h);
                if (!isUp) {
                    g2.fillRect(0, 0, w, 1);
                }

                int cx = (w + 2) / 2;
                int cy = h / 2;
                g2.setColor(PixelTheme.PARCHMENT_LIGHT);
                if (isUp) {
                    g2.fillRect(cx - 1, cy - 2, 2, 2);
                    g2.fillRect(cx - 3, cy, 6, 2);
                } else {
                    g2.fillRect(cx - 3, cy - 2, 6, 2);
                    g2.fillRect(cx - 1, cy, 2, 2);
                }
                g2.dispose();
            }
        };
        btn.setPreferredSize(new Dimension(18, 12));
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
