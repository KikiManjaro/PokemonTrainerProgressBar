import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBRadioButton;
import com.intellij.util.ui.FormBuilder;
import com.intellij.util.ui.UIUtil;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

public class PTProgressBarSettingsComponent {

    private final JPanel configMainPanel;
    private final List<JBRadioButton> characterRadioButtons = new ArrayList<>();
    private final JSlider iconScaleSlider;
    private final JLabel iconScaleValueLabel;
    private final JComboBox<PTAnimationSpeed> animationSpeedCombo;

    public PTProgressBarSettingsComponent() {
        JBLabel title = new JBLabel("Choose your trainer:", UIUtil.ComponentStyle.REGULAR);
        ButtonGroup group = new ButtonGroup();
        FormBuilder builder = FormBuilder.createFormBuilder().addComponent(title);
        for (PTCharacter character : PTCharacter.values()) {
            JBRadioButton radio = new JBRadioButton(character.getDisplayName());
            radio.setActionCommand(character.name());
            group.add(radio);
            characterRadioButtons.add(radio);
            builder.addLabeledComponent(new JLabel(character.getIcon()), radio);
        }

        iconScaleSlider = new JSlider(PTAnimation.MIN_ICON_PERCENT, PTAnimation.MAX_ICON_PERCENT, PTAnimation.DEFAULT_ICON_PERCENT);
        iconScaleSlider.setMajorTickSpacing(25);
        iconScaleSlider.setMinorTickSpacing(5);
        iconScaleSlider.setPaintTicks(true);
        iconScaleSlider.setPreferredSize(new Dimension(280, iconScaleSlider.getPreferredSize().height));
        iconScaleValueLabel = new JLabel();
        updateIconScaleLabel();
        iconScaleSlider.addChangeListener(e -> updateIconScaleLabel());

        animationSpeedCombo = new JComboBox<>(PTAnimationSpeed.values());
        animationSpeedCombo.setSelectedItem(PTAnimationSpeed.NORMAL);

        builder.addComponent(new JBLabel("Icon size:", UIUtil.ComponentStyle.REGULAR));
        builder.addComponent(iconScaleSlider);
        builder.addComponent(iconScaleValueLabel);
        builder.addComponent(new JBLabel("Indeterminate animation speed:", UIUtil.ComponentStyle.REGULAR));
        builder.addComponent(animationSpeedCombo);
        configMainPanel = builder.addComponentFillVertically(new JPanel(), 0).getPanel();
    }

    private void updateIconScaleLabel() {
        iconScaleValueLabel.setText(iconScaleSlider.getValue() + "%");
    }

    public JComponent getPreferredFocusedComponent() {
        return characterRadioButtons.isEmpty() ? null : characterRadioButtons.get(0);
    }

    public JPanel getPanel() {
        return configMainPanel;
    }

    @NotNull
    public PTCharacter getChosenCharacter() {
        for (JBRadioButton rb : characterRadioButtons) {
            if (rb.isSelected()) {
                try {
                    return PTCharacter.valueOf(rb.getActionCommand());
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return PTCharacter.TRAINER;
    }

    public void setChosenCharacter(@NotNull PTCharacter character) {
        for (JBRadioButton rb : characterRadioButtons) {
            rb.setSelected(character.name().equals(rb.getActionCommand()));
        }
    }

    public int getIconScalePercent() {
        return PTAnimation.clampIconPercent(iconScaleSlider.getValue());
    }

    public void setIconScalePercent(int percent) {
        iconScaleSlider.setValue(PTAnimation.clampIconPercent(percent));
    }

    @NotNull
    public PTAnimationSpeed getAnimationSpeed() {
        Object selected = animationSpeedCombo.getSelectedItem();
        return selected instanceof PTAnimationSpeed ? (PTAnimationSpeed) selected : PTAnimationSpeed.NORMAL;
    }

    public void setAnimationSpeed(PTAnimationSpeed speed) {
        animationSpeedCombo.setSelectedItem(speed == null ? PTAnimationSpeed.NORMAL : speed);
    }
}
