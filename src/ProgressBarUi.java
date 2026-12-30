import com.intellij.openapi.ui.GraphicsConfig;
import com.intellij.ui.Gray;
import com.intellij.ui.JBColor;
import com.intellij.ui.scale.JBUIScale;
import com.intellij.util.ui.GraphicsUtil;
import com.intellij.util.ui.JBUI;
import com.intellij.util.ui.UIUtil;

import javax.swing.*;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class ProgressBarUi extends BasicProgressBarUI {
    private static final Color mainColor = Gray._248;
    Icon selectedIcon;
    Icon selectedReverseIcon;

    public ProgressBarUi() {
        selectedIcon = Icons.TRAINER;
        selectedReverseIcon = Icons.RTRAINER;
    }

    @SuppressWarnings({"MethodOverridesStaticMethodOfSuperclass", "UnusedDeclaration"})
    public static ComponentUI createUI(JComponent c) {
        c.setBorder(JBUI.Borders.empty().asUIResource());
        return new ProgressBarUi();
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        int height = PTAnimation.barHeight(
                JBUIScale.scale(20), JBUIScale.scale(16), JBUIScale.scale(4), iconScalePercent());
        return new Dimension(super.getPreferredSize(c).width, height);
    }

    @Override
    protected void installListeners() {
        super.installListeners();
        // No-op component listener removed: previously added empty shown/hidden
        // hooks that only leaked listeners on each LAF change. BasicProgressBarUI
        // already handles visibility via its own property listeners.
    }

    private volatile int offset = 0;
    private volatile int offset2 = 0;
    private volatile int velocity = 1;
    private volatile int tick = 0;

    @Override
    protected void paintIndeterminate(Graphics g2d, JComponent c) {
        if (!(g2d instanceof Graphics2D)) {
            return;
        }
        Graphics2D g = (Graphics2D) g2d;
        Insets b = progressBar.getInsets(); // area for border
        int barRectWidth = progressBar.getWidth() - (b.right + b.left);
        int barRectHeight = progressBar.getHeight() - (b.top + b.bottom);

        if (barRectWidth <= 0 || barRectHeight <= 0) {
            return;
        }
        g.setColor(new JBColor(Gray._240.withAlpha(50), Gray._128.withAlpha(50)));
        int w = c.getWidth();
        int h = c.getPreferredSize().height;
        if (!isEven(c.getHeight() - h)) h++;
        if (c.isOpaque()) {
            g.fillRect(0, (c.getHeight() - h) / 2, w, h);
        }
        g.setColor(new JBColor(Gray._165.withAlpha(50), Gray._88.withAlpha(50)));
        final GraphicsConfig config = GraphicsUtil.setupAAPainting(g);
        g.translate(0, (c.getHeight() - h) / 2);

        final float R = JBUIScale.scale(8);
        final float R2 = JBUIScale.scale(9);
        final Area containingRoundRect = new Area(new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, R, R));
        g.fill(containingRoundRect);
        final int iconPercent = iconScalePercent();
        final int minOffset = 2;
        final int maxOffset = Math.max(minOffset, w - JBUIScale.scale(15));
        final int step = PTAnimation.advance(tick++, animationSpeed());
        offset = (offset + step) % getPeriodLength();
        offset2 = PTAnimation.nextOffset2(offset2, velocity, step, minOffset, maxOffset);
        velocity = PTAnimation.nextVelocity(offset2, velocity, minOffset, maxOffset);
        Area area = new Area(new Rectangle2D.Float(0, 0, w, h));
        area.subtract(new Area(new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, R, R)));
        if (c.isOpaque()) {
            g.fill(area);
        }

        area.subtract(new Area(new RoundRectangle2D.Float(0, 0, w, h, R2, R2)));

        if (c.isOpaque()) {
            g.fill(area);
        }

        Icon scaledIcon;
        if (velocity > 0) {
            scaledIcon = selectedIcon;
        } else {
            scaledIcon = selectedReverseIcon;
        }

        try {
            final int iconBase = JBUIScale.scale(16);
            final int iconTop = PTAnimation.centeredTop(h, iconBase, iconPercent);
            final int iconLeft = offset2 - JBUIScale.scale(3) + PTAnimation.centerShift(iconBase, iconPercent);
            paintIcon(g, scaledIcon, progressBar, iconLeft, iconTop, iconPercent);
        } catch (Exception ignored) {}

        g.draw(new RoundRectangle2D.Float(1f, 1f, w - 2f - 1f, h - 2f - 1f, R, R));
        g.translate(0, -(c.getHeight() - h) / 2);

        // Deal with possible text painting
        if (progressBar.isStringPainted()) {
            if (progressBar.getOrientation() == SwingConstants.HORIZONTAL) {
                paintString(g, b.left, b.top, barRectWidth, barRectHeight, boxRect.x, boxRect.width);
            } else {
                paintString(g, b.left, b.top, barRectWidth, barRectHeight, boxRect.y, boxRect.height);
            }
        }
        config.restore();
    }

    @Override
    protected void paintDeterminate(Graphics g, JComponent c) {
        if (!(g instanceof Graphics2D)) {
            return;
        }

        if (progressBar.getOrientation() != SwingConstants.HORIZONTAL || !c.getComponentOrientation().isLeftToRight()) {
            super.paintDeterminate(g, c);
            return;
        }
        final GraphicsConfig config = GraphicsUtil.setupAAPainting(g);
        Insets b = progressBar.getInsets(); // area for border
        int w = progressBar.getWidth();
        int h = progressBar.getPreferredSize().height;
        if (!isEven(c.getHeight() - h)) h++;

        int barRectWidth = w - (b.right + b.left);
        int barRectHeight = h - (b.top + b.bottom);

        if (barRectWidth <= 0 || barRectHeight <= 0) {
            return;
        }

        int amountFull = getAmountFull(b, barRectWidth, barRectHeight);

        Container parent = c.getParent();
        Color background = parent != null ? parent.getBackground() : UIUtil.getPanelBackground();

        g.setColor(background);
        Graphics2D g2 = (Graphics2D) g;
        if (c.isOpaque()) {
            g.fillRect(0, 0, w, h);
        }

        final float R = JBUIScale.scale(8);
        final float R2 = JBUIScale.scale(9);
        final float off = JBUIScale.scale(1);

        g2.translate(0, (c.getHeight() - h) / 2);
        g2.setColor(progressBar.getForeground());
        g2.fill(new RoundRectangle2D.Float(0, 0, w - off, h - off, R2, R2));
        g2.setColor(background);
        g2.fill(new RoundRectangle2D.Float(off, off, w - 2f * off - off, h - 2f * off - off, R, R));
        g2.setPaint(mainColor);
        g2.fill(new RoundRectangle2D.Float(2f * off, 2f * off, amountFull - JBUIScale.scale(5), h - JBUIScale.scale(5), JBUIScale.scale(7), JBUIScale.scale(7)));

        // Guard icon painting with character selection + missing-resource safety
        try {
            final int iconPercent = iconScalePercent();
            final int iconBase = JBUIScale.scale(16);
            final int iconTop = PTAnimation.centeredTop(h, iconBase, iconPercent);
            final int pikaLeft = amountFull - JBUIScale.scale(1) + PTAnimation.endShift(iconBase, iconPercent);
            final int trainerLeft = amountFull - JBUIScale.scale(-13) + PTAnimation.endShift(iconBase, iconPercent);
            PTCharacter selected = PTProgressBarSettingsState.getInstance().getSelectedCharacter();
            if (selected == PTCharacter.PIKACHU) {
                paintIcon(g2, Icons.PIKACHU, progressBar, pikaLeft, iconTop, iconPercent);
            } else if (selected == PTCharacter.WALKING_TRAINER) {
                paintIcon(g2, Icons.WTRAINER, progressBar, trainerLeft, iconTop, iconPercent);
            } else {
                paintIcon(g2, Icons.WTRAINER, progressBar, trainerLeft, iconTop, iconPercent);
                paintIcon(g2, Icons.PIKACHU, progressBar, pikaLeft, iconTop, iconPercent);
            }
        } catch (Exception ignored) {}
        g2.translate(0, -(c.getHeight() - h) / 2);

        // Deal with possible text painting
        if (progressBar.isStringPainted()) {
            paintString(g, b.left, b.top,
                    barRectWidth, barRectHeight,
                    amountFull, b);
        }
        config.restore();
    }

    private void paintString(Graphics g, int x, int y, int w, int h, int fillStart, int amountFull) {
        if (!(g instanceof Graphics2D)) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        String progressString = progressBar.getString();
        if (progressString == null || progressString.isEmpty()) return;
        g2.setFont(progressBar.getFont());
        Point renderLocation = getStringPlacement(g2, progressString,
                x, y, w, h);
        Rectangle oldClip = g2.getClipBounds();

        if (progressBar.getOrientation() == SwingConstants.HORIZONTAL) {
            g2.setColor(getSelectionBackground());
            BasicGraphicsUtils.drawString(progressBar, g2, progressString, renderLocation.x, renderLocation.y);
            g2.setColor(getSelectionForeground());
            g2.clipRect(fillStart, y, amountFull, h);
            BasicGraphicsUtils.drawString(progressBar, g2, progressString, renderLocation.x, renderLocation.y);
        } else { // VERTICAL
            g2.setColor(getSelectionBackground());
            AffineTransform rotate =
                    AffineTransform.getRotateInstance(Math.PI / 2);
            g2.setFont(progressBar.getFont().deriveFont(rotate));
            renderLocation = getStringPlacement(g2, progressString,
                    x, y, w, h);
            BasicGraphicsUtils.drawString(progressBar, g2, progressString, renderLocation.x, renderLocation.y);
            g2.setColor(getSelectionForeground());
            g2.clipRect(x, fillStart, w, amountFull);
            BasicGraphicsUtils.drawString(progressBar, g2, progressString, renderLocation.x, renderLocation.y);
        }
        g2.setClip(oldClip);
    }

    @Override
    protected int getBoxLength(int availableLength, int otherDimension) {
        return availableLength;
    }

    private int getPeriodLength() {
        return JBUIScale.scale(16);
    }

    private static void paintIcon(Graphics2D g, Icon icon, JComponent c, int x, int y, int percent) {
        float factor = PTAnimation.scaleFactor(percent);
        if (factor == 1f) {
            icon.paintIcon(c, g, x, y);
            return;
        }
        Graphics2D scaled = (Graphics2D) g.create();
        try {
            scaled.translate(x, y);
            scaled.scale(factor, factor);
            icon.paintIcon(c, scaled, 0, 0);
        } finally {
            scaled.dispose();
        }
    }

    private static int iconScalePercent() {
        try {
            return PTProgressBarSettingsState.getInstance().getIconScalePercent();
        } catch (Exception ignored) {
            return PTAnimation.DEFAULT_ICON_PERCENT;
        }
    }

    private static PTAnimationSpeed animationSpeed() {
        try {
            return PTProgressBarSettingsState.getInstance().getAnimationSpeed();
        } catch (Exception ignored) {
            return PTAnimationSpeed.NORMAL;
        }
    }

    private static boolean isEven(int value) {
        return value % 2 == 0;
    }

}

