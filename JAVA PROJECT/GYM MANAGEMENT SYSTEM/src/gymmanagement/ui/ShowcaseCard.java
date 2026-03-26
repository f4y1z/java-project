package gymmanagement.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

public class ShowcaseCard extends JPanel {
    public ShowcaseCard(String sectionLabel, String title, String description, String badge,
                        String metaLeft, String metaRight, Color accent) {
        setOpaque(false);
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppColors.BORDER, 1, true),
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));

        JPanel textBlock = new JPanel();
        textBlock.setOpaque(false);
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));

        JLabel section = UIFactory.subtitleLabel(sectionLabel.toUpperCase());
        section.setForeground(accent);
        textBlock.add(section);
        textBlock.add(Box.createVerticalStrut(6));

        JLabel heading = UIFactory.titleLabel("<html><div style='width:260px;'>" + title + "</div></html>");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        textBlock.add(heading);
        textBlock.add(Box.createVerticalStrut(10));

        JLabel body = UIFactory.subtitleLabel("<html><div style='width:280px;'>" + description + "</div></html>");
        textBlock.add(body);
        textBlock.add(Box.createVerticalStrut(14));

        JLabel badgeLabel = new JLabel(badge, SwingConstants.CENTER);
        badgeLabel.setOpaque(true);
        badgeLabel.setBackground(AppColors.CYAN);
        badgeLabel.setForeground(new Color(4, 22, 43));
        badgeLabel.setFont(new Font("Trebuchet MS", Font.BOLD, 12));
        badgeLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(166, 239, 255, 120), 1, true),
                BorderFactory.createEmptyBorder(10, 18, 10, 18)
        ));
        badgeLabel.setAlignmentX(LEFT_ALIGNMENT);
        textBlock.add(badgeLabel);

        add(textBlock, BorderLayout.NORTH);
        add(new ArtworkPanel(accent, title), BorderLayout.CENTER);

        JPanel meta = new JPanel(new GridLayout(1, 2, 12, 0));
        meta.setOpaque(false);
        meta.add(createStat(metaLeft, SwingConstants.LEFT));
        meta.add(createStat(metaRight, SwingConstants.RIGHT));
        add(meta, BorderLayout.SOUTH);
    }

    private JLabel createStat(String text, int alignment) {
        JLabel label = new JLabel(text, alignment);
        label.setForeground(AppColors.MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return label;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, AppColors.PANEL, getWidth(), getHeight(), AppColors.PANEL_SOFT));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 28, 28);
        g2.setColor(new Color(AppColors.CYAN.getRed(), AppColors.CYAN.getGreen(), AppColors.CYAN.getBlue(), 25));
        g2.fillOval(getWidth() / 2, 0, getWidth() / 2, getHeight() / 2);
        g2.setColor(AppColors.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 28, 28);
        g2.dispose();
        super.paintComponent(graphics);
    }

    private static final class ArtworkPanel extends JPanel {
        private final Color accent;
        private final String title;

        private ArtworkPanel(Color accent, String title) {
            this.accent = accent;
            this.title = title;
            setOpaque(false);
            setPreferredSize(new Dimension(280, 280));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();
            RoundRectangle2D clip = new RoundRectangle2D.Float(0, 0, width - 1, height - 1, 24, 24);
            g2.setClip(clip);

            GradientPaint background = new GradientPaint(
                    0, 0, new Color(12, 36, 70),
                    width, height, new Color(22, 58, 103)
            );
            g2.setPaint(background);
            g2.fillRect(0, 0, width, height);

            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 42));
            g2.fillOval(width / 2, 12, width / 2, height / 2);
            g2.fillOval(-30, height / 2, width / 2, height / 2);

            g2.setColor(new Color(255, 255, 255, 24));
            g2.fillRoundRect(18, 18, width - 36, height - 36, 22, 22);

            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 200));
            int baseX = width / 2 + 10;
            int baseY = height / 2 + 16;
            g2.drawLine(baseX, baseY - 66, baseX - 24, baseY - 12);
            g2.drawLine(baseX - 24, baseY - 12, baseX - 68, baseY + 26);
            g2.drawLine(baseX - 8, baseY - 2, baseX + 46, baseY + 26);
            g2.drawLine(baseX - 8, baseY - 2, baseX - 2, baseY + 66);
            g2.drawLine(baseX - 2, baseY + 66, baseX - 38, baseY + 112);

            g2.setStroke(new BasicStroke(2f));
            g2.setColor(new Color(166, 239, 255, 80));
            g2.drawRoundRect(0, 0, width - 1, height - 1, 24, 24);

            g2.setFont(new Font("Trebuchet MS", Font.BOLD, 26));
            g2.setColor(AppColors.TEXT);
            g2.drawString(title.toUpperCase(), 18, height - 28);
            g2.dispose();
        }
    }
}
