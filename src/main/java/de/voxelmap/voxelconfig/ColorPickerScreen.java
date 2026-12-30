package de.voxelmap.voxelconfig;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Lets the user pick the value of a color option with the mouse or as hex code. */
final class ColorPickerScreen extends Screen {
    private static final int PICKER_WIDTH = 180;
    private static final int PICKER_HEIGHT = 120;

    private final Screen parent;
    private final SettingsOption<Integer> option;
    private int color;
    private ColorPickerWidget picker;
    private EditBox hexBox;
    private boolean syncing;

    ColorPickerScreen(Screen parent, SettingsOption<Integer> option) {
        super(option.name());
        this.parent = parent;
        this.option = option;
        this.color = option.value();
    }

    @Override
    protected void init() {
        int left = (width - PICKER_WIDTH) / 2;
        int top = height / 2 - 72;
        picker = addRenderableWidget(new ColorPickerWidget(left, top, PICKER_WIDTH, PICKER_HEIGHT, option.name(), this::picked));
        picker.setColor(color);

        hexBox = addRenderableWidget(new EditBox(font, left + 24, top + PICKER_HEIGHT + 8, 70, 16, option.name()));
        hexBox.setMaxLength(7);
        hexBox.setValue(format(color));
        hexBox.setResponder(this::typed);

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), ignored -> {
            option.set(color);
            onClose();
        }).bounds(width / 2 - 102, height - 27, 100, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), ignored -> onClose())
                .bounds(width / 2 + 2, height - 27, 100, 20).build());
    }

    private void picked(int picked) {
        color = picked;
        syncing = true;
        hexBox.setValue(format(color));
        syncing = false;
    }

    /** Incomplete input keeps the last valid color */
    private void typed(String text) {
        String hex = text.startsWith("#") ? text.substring(1) : text;
        if (syncing || !hex.matches("[0-9a-fA-F]{6}"))
            return;
        color = 0xFF000000 | Integer.parseInt(hex, 16);
        picker.setColor(color);
    }

    static String format(int color) {
        return String.format("#%06X", color & 0xFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        graphics.fill(picker.getX(), hexBox.getY(), picker.getX() + 18, hexBox.getY() + 16, 0xFF000000);
        graphics.fill(picker.getX() + 1, hexBox.getY() + 1, picker.getX() + 17, hexBox.getY() + 15, color);
    }

    @Override
    public void extractMenuBackground(GuiGraphicsExtractor graphics) {
        super.extractMenuBackground(graphics);
        graphics.fill(picker.getX() - 12, picker.getY() - 10, picker.getX() + PICKER_WIDTH + 12, picker.getY() + PICKER_HEIGHT + 32, 0x88000000);
    }
}
