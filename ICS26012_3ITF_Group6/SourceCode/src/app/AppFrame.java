package app;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ServiceLoader;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

@SuppressWarnings("serial")
public final class AppFrame extends JFrame {

    private static final String MENU = "menu";
    private static final java.awt.Color NAVY = new java.awt.Color(0x12, 0x30, 0x4A);
    private static final String MENU_FONT = findMenuFont();

    private final java.awt.CardLayout cards = new java.awt.CardLayout();
    private final JPanel root = new JPanel(cards);
    private final List<AlgorithmModule> modules = new ArrayList<>();

    public AppFrame() {
        setTitle("ICS26012 - Group 6 - CPU and Disk Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 800);
        setMinimumSize(new Dimension(900, 650));
        setLocationRelativeTo(null);

        ServiceLoader.load(AlgorithmModule.class).forEach(modules::add);
        modules.sort(Comparator.comparing(AlgorithmModule::getCategory)
                .thenComparing(AlgorithmModule::getName));
        if (modules.size() != 4) {
            throw new IllegalStateException("Expected four scheduling modules, found " + modules.size());
        }

        root.add(createMenuPanel(), MENU);
        for (AlgorithmModule module : modules) {
            root.add(module.createPanel(this::showMenu), key(module));
        }
        add(root);
    }

    private String key(AlgorithmModule module) {
        return module.getCategory() + ":" + module.getName();
    }

    private void showMenu() {
        cards.show(root, MENU);
    }

    private JPanel createMenuPanel() {
        JPanel menu = new MenuBackground(new GridBagLayout());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new GlowLabel("CPU and Disk Scheduling Simulator");
        heading.setFont(new Font(MENU_FONT, Font.BOLD, 28));
        heading.setForeground(NAVY);
        c.gridy = 0;
        c.insets = new Insets(24, 32, 8, 32);
        menu.add(heading, c);

        JLabel subtitle = new JLabel("ICS26012 Operating Systems | Group 6", SwingConstants.CENTER);
        subtitle.setFont(new Font(MENU_FONT, Font.PLAIN, 14));
        subtitle.setForeground(NAVY);
        c.gridy = 1;
        c.insets = new Insets(0, 32, 28, 32);
        menu.add(subtitle, c);

        List<String> categories = new ArrayList<>();
        for (AlgorithmModule module : modules) {
            if (!categories.contains(module.getCategory())) {
                categories.add(module.getCategory());
            }
        }
        categories.sort(String::compareTo);
        JPanel categoryColumns = new JPanel(new GridLayout(1, categories.size(), 40, 0));
        categoryColumns.setOpaque(false);
        for (String category : categories) {
            categoryColumns.add(categoryColumn(category));
        }
        c.gridy = 2;
        c.insets = new Insets(0, 24, 0, 24);
        c.weighty = 0;
        c.anchor = GridBagConstraints.NORTH;
        menu.add(categoryColumns, c);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        actions.setOpaque(false);
        actions.add(menuButton("About", this::showAbout));
        actions.add(menuButton("Exit", () -> System.exit(0)));
        c.gridy = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weighty = 0;
        c.anchor = GridBagConstraints.CENTER;
        c.insets = new Insets(30, 0, 0, 0);
        menu.add(actions, c);

        JPanel spacer = new JPanel();
        spacer.setOpaque(false);
        c.gridy = 4;
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.insets = new Insets(0, 0, 0, 0);
        menu.add(spacer, c);
        return menu;
    }

    private JPanel categoryColumn(String category) {
        JPanel column = new GlassPanel();
        column.setLayout(new java.awt.BorderLayout(0, 14));
        column.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel section = new JLabel(category + " Scheduling", SwingConstants.CENTER);
        section.setFont(new Font(MENU_FONT, Font.BOLD, 17));
        section.setForeground(NAVY);
        column.add(section, java.awt.BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(0, 1, 0, 12));
        buttons.setOpaque(false);
        for (AlgorithmModule module : modules) {
            if (module.getCategory().equals(category)) {
                buttons.add(menuButton(module.getName(),
                        () -> cards.show(root, key(module))));
            }
        }
        column.add(buttons, java.awt.BorderLayout.CENTER);
        return column;
    }

    private JButton menuButton(String text, Runnable action) {
        JButton button = new GelButton(text);
        button.setPreferredSize(new Dimension(420, 44));
        button.addActionListener(event -> action.run());
        return button;
    }

    private static String findMenuFont() {
        String[] available = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();
        for (String preferred : new String[]{"Segoe UI", "Tahoma", "Verdana"}) {
            for (String family : available) {
                if (preferred.equalsIgnoreCase(family)) {
                    return family;
                }
            }
        }
        return "SansSerif";
    }

    @SuppressWarnings("serial")
    private static final class MenuBackground extends JPanel {
        private final float[][] bubbles = {
                {0.04f, 0.20f, 52}, {0.92f, 0.16f, 34}, {0.08f, 0.76f, 28},
                {0.95f, 0.72f, 58}, {0.22f, 0.94f, 40}, {0.78f, 0.92f, 32},
                {0.98f, 0.42f, 24}, {0.02f, 0.48f, 38}
        };

        MenuBackground(GridBagLayout layout) {
            super(layout);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setPaint(new GradientPaint(0, 0, new java.awt.Color(0x5B, 0xB8, 0xF0),
                    0, getHeight(), new java.awt.Color(0xE6, 0xF6, 0xFF)));
            g.fillRect(0, 0, getWidth(), getHeight());
            float glowRadius = Math.max(220, Math.min(getWidth(), getHeight()) * 0.62f);
            g.setPaint(new RadialGradientPaint(0, 0, glowRadius,
                    new float[]{0f, 1f},
                    new java.awt.Color[]{new java.awt.Color(255, 255, 255, 105),
                            new java.awt.Color(255, 255, 255, 0)}));
            g.fillRect(0, 0, getWidth(), getHeight());
            for (float[] bubble : bubbles) {
                float diameter = bubble[2];
                float x = bubble[0] * getWidth() - diameter / 2;
                float y = bubble[1] * getHeight() - diameter / 2;
                Ellipse2D circle = new Ellipse2D.Float(x, y, diameter, diameter);
                g.setPaint(new RadialGradientPaint(x + diameter * 0.32f,
                        y + diameter * 0.28f, diameter * 0.76f,
                        new float[]{0f, 0.58f, 1f},
                        new java.awt.Color[]{new java.awt.Color(255, 255, 255, 105),
                                new java.awt.Color(203, 250, 247, 72),
                                new java.awt.Color(153, 229, 244, 18)}));
                g.fill(circle);
                g.setColor(new java.awt.Color(255, 255, 255, 45));
                g.draw(circle);
            }
            g.dispose();
        }
    }

    @SuppressWarnings("serial")
    private static final class GlassPanel extends JPanel {
        GlassPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 3; i >= 1; i--) {
                g.setColor(new java.awt.Color(28, 91, 128, 15 + i * 4));
                g.fill(new RoundRectangle2D.Float(i, i + 1, getWidth() - 3,
                        getHeight() - 3, 14, 14));
            }
            g.setColor(new java.awt.Color(255, 255, 255, 164));
            g.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 4,
                    getHeight() - 4, 14, 14));
            g.setColor(new java.awt.Color(255, 255, 255, 210));
            g.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 5,
                    getHeight() - 5, 14, 14));
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    @SuppressWarnings("serial")
    private static final class GelButton extends JButton {
        private final java.awt.Color light;
        private final java.awt.Color dark;

        GelButton(String text) {
            super(text);
            if ("About".equals(text)) {
                light = new java.awt.Color(0xF4, 0xF8, 0xFB);
                dark = new java.awt.Color(0xAE, 0xBB, 0xC7);
            } else if ("Exit".equals(text)) {
                light = new java.awt.Color(0xFF, 0xB1, 0x99);
                dark = new java.awt.Color(0xE0, 0x57, 0x3A);
            } else {
                light = new java.awt.Color(0x6F, 0xD3, 0xF5);
                dark = new java.awt.Color(0x1E, 0x9F, 0xD8);
            }
            setFont(new Font(MENU_FONT, Font.BOLD, 14));
            setForeground(NAVY);
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean pressed = getModel().isPressed();
            java.awt.Color top = getModel().isRollover() ? light.brighter() : light;
            java.awt.Color bottom = getModel().isRollover() ? dark.brighter() : dark;
            if (pressed) {
                top = top.darker();
                bottom = bottom.darker();
            }
            int inset = 3;
            RoundRectangle2D shape = new RoundRectangle2D.Float(inset, inset,
                    getWidth() - inset * 2, getHeight() - inset * 2, 18, 18);
            g.setPaint(new GradientPaint(0, inset, top, 0, getHeight() - inset, bottom));
            g.fill(shape);
            g.clip(shape);
            float glossY = inset + (pressed ? 7 : 0);
            g.setPaint(new GradientPaint(0, glossY, new java.awt.Color(255, 255, 255, 120),
                    0, getHeight() * 0.58f + glossY,
                    new java.awt.Color(255, 255, 255, 30)));
            g.fillRect(inset, (int) glossY, getWidth() - inset * 2,
                    Math.max(1, getHeight() / 2));
            g.setClip(null);
            g.setColor(bottom.darker());
            g.draw(shape);
            if (isFocusOwner()) {
                g.setColor(new java.awt.Color(18, 48, 74, 190));
                g.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 3,
                        getHeight() - 3, 20, 20));
            }
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    @SuppressWarnings("serial")
    private static final class GlowLabel extends JLabel {
        GlowLabel(String text) {
            super(text, SwingConstants.CENTER);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(getFont());
            java.awt.FontMetrics metrics = g.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(getText())) / 2;
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g.setColor(new java.awt.Color(255, 255, 255, 150));
            g.drawString(getText(), x + 1, y + 1);
            g.setColor(getForeground());
            g.drawString(getText(), x, y);
            g.dispose();
        }
    }

    private void showAbout() {
        String[][] members = {
                {"Calanoc, Maryrose Meagan", "First-Come First-Served (FCFS)", "Documentation Lead"},
                {"Veracruz, Patricia Marie", "Shortest Job First (SJF)", "Testing Lead"},
                {"Dela Cruz, Jerome Antonio", "Shortest Seek Time First (SSTF)", "Leader"},
                {"Escaner, Alessandra Loraine", "C-LOOK", "Video Lead"}
        };
        StringBuilder text = new StringBuilder("<html><h2>Group 6</h2>");
        text.append("<p>ICS26012 Operating Systems - CPU and Disk Scheduling Simulator</p><br>");
        text.append("<table cellpadding='3'><tr><th align='left'>Member</th>"
                + "<th align='left'>Algorithm</th><th align='left'>Role</th></tr>");
        for (String[] member : members) {
            text.append("<tr><td>").append(member[0]).append("</td><td>")
                    .append(member[1]).append("</td><td>").append(member[2]).append("</td></tr>");
        }
        text.append("</table></html>");
        JOptionPane.showMessageDialog(this, text.toString(), "About",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
