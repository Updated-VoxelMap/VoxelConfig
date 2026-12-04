package de.voxelmap.voxelconfig;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class SettingsListWidget extends AbstractSelectionList<SettingsListWidget.Entry> {
    private static final int OPTION_HEIGHT = 28;
    private static final int HEADER_HEIGHT = 24;
    private final ConfigScreen screen;

    public SettingsListWidget(ConfigScreen screen, int x, int y, int width, int height, SettingsCategory category) {
        super(Minecraft.getInstance(), width, height, y, y + height, OPTION_HEIGHT);
        this.screen = screen;
        this.centerListVertically = false;
        setRenderBackground(false);
        setRenderTopAndBottom(false);
        setLeftPos(x);
        populate(category);
        setScrollAmount(getScrollAmount());
    }

    private void populate(SettingsCategory category) {
        for (SettingsGroup group : category.groups()) {
            addEntry(new GroupEntry(group.title()));
            for (SettingsOption<?> option : group.options()) {
                addEntry(new OptionEntry(option));
            }
        }
    }

    @Override
    public int getRowWidth() {
        return Math.max(120, width - 10);
    }

    @Override
    protected int getScrollbarPosition() {
        return x0 + width - 6;
    }

    @Override
    protected boolean isSelectedItem(int index) {
        return false;
    }

    @Override
    public void updateNarration(NarrationElementOutput output) {
    }

    @Override
    public void setFocused(GuiEventListener focused) {
        Entry previous = getFocused();
        if (previous != focused && previous instanceof OptionEntry optionEntry)
            optionEntry.control.setFocused(false);

        super.setFocused(focused);
        if (focused instanceof OptionEntry optionEntry)
            optionEntry.control.setFocused(true);
    }

    public void commitPendingText() {
        for (Entry entry : children()) {
            if (entry instanceof OptionEntry optionEntry && optionEntry.control instanceof CommitEditBox editBox)
                editBox.commit();
        }
    }

    public abstract static class Entry extends AbstractSelectionList.Entry<Entry> {
        private int x, y, width, height;

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float delta) {
            this.x = left - 2;
            this.y = top - 2;
            this.width = width;
            this.height = rowHeight();
            renderContent(graphics, mouseX, mouseY, hovered, delta);
        }

        protected int rowHeight() {
            return OPTION_HEIGHT;
        }

        public abstract void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta);

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }
    }

    private final class GroupEntry extends Entry {
        private final Component title;

        private GroupEntry(Component title) {
            this.title = title;
        }

        @Override
        protected int rowHeight() {
            return HEADER_HEIGHT;
        }

        @Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight() - 2, 0xAA202020);
            graphics.drawString(screen.getFont(), title.copy().withStyle(ChatFormatting.BOLD), getX() + 8, getY() + 7, 0xFFFFFFFF);
        }
    }

    private final class HelpEntry extends Entry {
        private final Component text;

        private HelpEntry(Component text) {
            this.text = text;
        }

        @Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            graphics.drawString(screen.getFont(), text, getX() + 10, getY() + 7, 0xFFA0A0A0);
        }
    }

    private final class OptionEntry extends Entry {
        private final SettingsOption<?> option;
        private final AbstractWidget control;

        private OptionEntry(SettingsOption<?> option) {
            this.option = option;
            this.control = createControl(option);
        }

        private AbstractWidget createControl(SettingsOption<?> option) {
            return switch (option.controlType()) {
                case TOGGLE -> Button.builder(Component.empty(), button -> {
                    setOption(option, !(Boolean) option.value());
                }).bounds(0, 0, 110, 20).build();
                case CHOICE -> Button.builder(Component.empty(), button -> screen.cycleChoice(option)).bounds(0, 0, 140, 20).build();
                case SLIDER -> new OptionSlider(castDouble(option));
                case TEXT -> new CommitEditBox(castString(option));
                case ACTION -> Button.builder(Component.empty(), button -> {
                    setOption(option, null);
                }).bounds(0, 0, 140, 20).build();
            };
        }

        @Override
        public void renderContent(GuiGraphics graphics, int mouseX, int mouseY, boolean hovered, float delta) {
            boolean enabled = option.enabled();
            int indent = option.indentation() * 12;
            int controlWidth = Mth.clamp(getWidth() / 2, 105, 190);
            control.setWidth(controlWidth);
            control.setPosition(getX() + getWidth() - controlWidth - 8, getY() + 4);
            control.active = enabled;
            if (!enabled && control.isFocused())
                control.setFocused(false);

            if (control instanceof Button)
                control.setMessage(formatOption(option));
            if (control instanceof OptionSlider slider && !slider.isFocused())
                slider.sync();
            if (control instanceof CommitEditBox editBox)
                editBox.syncIfIdle();

            Component tooltip = enabled || option.disabledReason().getString().isEmpty()
                    ? option.tooltip()
                    : Component.empty().append(option.tooltip()).append("\n").append(option.disabledReason().copy().withStyle(ChatFormatting.YELLOW));
            control.setTooltip(tooltip.getString().isEmpty() ? null : Tooltip.create(tooltip));

            int labelColor = enabled ? 0xFFFFFFFF : 0xFF808080;
            int labelMaxWidth = control.getX() - getX() - 20 - indent;
            String label = screen.getFont().plainSubstrByWidth(option.name().getString(), Math.max(20, labelMaxWidth));
            graphics.drawString(screen.getFont(), label, getX() + 10 + indent, getY() + 10, labelColor);
            control.render(graphics, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return control.mouseClicked(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseReleased(double mouseX, double mouseY, int button) {
            return control.mouseReleased(mouseX, mouseY, button);
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
            return control.mouseDragged(mouseX, mouseY, button, dx, dy);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            return control.keyPressed(keyCode, scanCode, modifiers);
        }

        @Override
        public boolean charTyped(char codePoint, int modifiers) {
            return control.charTyped(codePoint, modifiers);
        }
    }

    private final class OptionSlider extends AbstractSliderButton {
        private final SettingsOption<Double> option;

        private OptionSlider(SettingsOption<Double> option) {
            super(0, 0, 140, 20, Component.empty(), normalize(option, option.value()));
            this.option = option;
            updateMessage();
        }

        private void sync() {
            value = normalize(option, option.value());
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(option.format(denormalize(option, value)));
        }

        @Override
        protected void applyValue() {
            option.set(denormalize(option, value));
            updateMessage();
        }
    }

    private final class CommitEditBox extends EditBox {
        private final SettingsOption<String> option;
        private boolean dirty;
        private boolean syncing;

        private CommitEditBox(SettingsOption<String> option) {
            super(screen.getFont(), 0, 0, 140, 20, option.name());
            this.option = option;
            setMaxLength(256);
            setFromOption();
            setHint(Component.translatable("options.voxelconfig.value.enterText"));
            setResponder(ignored -> {
                if (!syncing)
                    dirty = true;
            });
        }

        private void syncIfIdle() {
            if (!isFocused() && !dirty && !getValue().equals(option.value()))
                setFromOption();
        }

        private void setFromOption() {
            syncing = true;
            setValue(option.value());
            syncing = false;
        }

        private void commit() {
            if (!dirty)
                return;
            if (option.enabled())
                option.set(getValue());
            dirty = false;
            setFromOption();
        }

        @Override
        public void setFocused(boolean focused) {
            if (!focused && isFocused())
                commit();
            super.setFocused(focused);
        }

        @Override
        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER) {
                commit();
                setFocused(false);
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }

    @SuppressWarnings("unchecked")
    private static void setOption(SettingsOption<?> option, Object value) {
        ((SettingsOption<Object>) option).set(value);
    }

    @SuppressWarnings("unchecked")
    private static Component formatOption(SettingsOption<?> option) {
        SettingsOption<Object> typed = (SettingsOption<Object>) option;
        return typed.format(typed.value());
    }

    @SuppressWarnings("unchecked")
    private static SettingsOption<Double> castDouble(SettingsOption<?> option) {
        return (SettingsOption<Double>) option;
    }

    @SuppressWarnings("unchecked")
    private static SettingsOption<String> castString(SettingsOption<?> option) {
        return (SettingsOption<String>) option;
    }

    private static double normalize(SettingsOption<Double> option, double value) {
        return (value - option.minimum()) / (option.maximum() - option.minimum());
    }

    private static double denormalize(SettingsOption<Double> option, double normalized) {
        double raw = option.minimum() + normalized * (option.maximum() - option.minimum());
        double stepped = Math.round(raw / option.step()) * option.step();
        return Mth.clamp(stepped, option.minimum(), option.maximum());
    }
}
