package ui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel with a vertical gradient background.
 */
public class GradientPanel extends JPanel {
    private Color start = new Color(0x6A9AF8);
    private Color end = new Color(0xCFE2FF);

    public GradientPanel() {
        setOpaque(false);
    }

    public GradientPanel(Color start, Color end) {
        this.start = start;
        this.end = end;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        GradientPaint gp = new GradientPaint(0, 0, start, 0, h, end);
        g2.setPaint(gp);
        g2.fillRect(0, 0, w, h);
        g2.dispose();
        super.paintComponent(g);
    }
}
