package ru.merzko63.life.utils;

import ru.merzko63.life.world.World;

import javax.swing.*;
import java.awt.*;

public class NewWorldDialogUtil extends JDialog {
    private final JSpinner widthSpinner;
    private final JSpinner heightSpinner;
    private final JComboBox<World.EdgeMode> modeBox;
    private World result;

    public NewWorldDialogUtil(JFrame owner) {
        super(owner, "New world", true);
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        widthSpinner  = new JSpinner(new SpinnerNumberModel(ConfigUtil.DEFAULT_WIDTH, 5, 300, 1));
        heightSpinner = new JSpinner(new SpinnerNumberModel(ConfigUtil.DEFAULT_HEIGHT, 5, 300, 1));
        modeBox = new JComboBox<>(World.EdgeMode.values());
        modeBox.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object v,
                                                                    int i, boolean sel, boolean focus) {
                String t = v == World.EdgeMode.FIXED ? "Fixed"
                        : v == World.EdgeMode.TORUS ? "Torus"
                        : "Infinite (expanding)";
                return super.getListCellRendererComponent(list, t, i, sel, focus);
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; add(new JLabel("Width:"), gbc);
        gbc.gridx = 1; add(widthSpinner, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(new JLabel("Height:"), gbc);
        gbc.gridx = 1; add(heightSpinner, gbc);
        gbc.gridx = 0; gbc.gridy = 2; add(new JLabel("Edges:"), gbc);
        gbc.gridx = 1; add(modeBox, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton ok = new JButton("Create");
        JButton cancel = new JButton("Cancel");
        ok.addActionListener(e -> {
            result = new World((Integer) widthSpinner.getValue(),
                    (Integer) heightSpinner.getValue(),
                    (World.EdgeMode) modeBox.getSelectedItem());
            dispose();
        });
        cancel.addActionListener(e -> dispose());
        buttons.add(ok); buttons.add(cancel);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; add(buttons, gbc);

        pack();
        setLocationRelativeTo(owner);
    }

    public World showAndGet() { setVisible(true); return result; }
}