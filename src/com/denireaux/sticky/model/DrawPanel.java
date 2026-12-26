package com.denireaux.sticky.model;

import javax.swing.*;

import com.denireaux.sticky.utils.Settings;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.logging.Logger;

public class DrawPanel extends JPanel {
    private static final Logger log = Logger.getLogger(DrawPanel.class.getName());

    static Map<String, String> config = Settings.loadConfig("application.properties");

    private Color penColor = parseColor(config.getOrDefault("pen.color", "RED"));

    private BufferedImage canvas;
    private int lastX, lastY;

    public DrawPanel() {
        log.info("Pen Color: " + penColor);

        canvas = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

        MouseAdapter drawer = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                Graphics2D g2 = canvas.createGraphics();
                g2.setColor(penColor);
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(lastX, lastY, e.getX(), e.getY());
                g2.dispose();
                lastX = e.getX();
                lastY = e.getY();
                repaint();
            }
        };
        addMouseListener(drawer);
        addMouseMotionListener(drawer);
    }

    private static Color parseColor(String name) {
        return switch (name.trim().toUpperCase()) {
            case "RED" -> Color.RED;
            case "BLUE" -> Color.BLUE;
            case "GREEN" -> Color.GREEN;
            case "BLACK" -> Color.BLACK;
            default -> Color.decode(name.trim());
        };
    }

    public void setPenColor(Color color) {
        this.penColor = color;
    }

    public void resizeCanvas(int w, int h) {
        BufferedImage newCanvas = new BufferedImage(Math.max(w, 1), Math.max(h, 1), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = newCanvas.createGraphics();
        g2.drawImage(canvas, 0, 0, null);
        g2.dispose();
        canvas = newCanvas;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(canvas, 0, 0, null);
    }
}