package de.voxelmap.voxelconfig;

import com.mojang.blaze3d.platform.InputConstants;
import java.awt.Color;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/** Hue/saturation wheel with a brightness slider, taken from VoxelMap's simple color picker. */
final class ColorPickerWidget extends AbstractWidget {
    private static final int SLIDER_WIDTH = 14;
    private static final Identifier WHEEL = texture("color_wheel_hue_sat");
    private static final Identifier ROUND_HANDLE = texture("round_handle");
    private static final Identifier ROUND_HANDLE_TINT = texture("round_handle_tint");
    private static final Identifier SLIDER_HANDLE = texture("slider_handle");
    private static final Identifier SLIDER_HANDLE_TINT = texture("slider_handle_tint");

    private final IntConsumer onPick;
    private float h;
    private float s;
    private float v;
    private boolean pickingHueSat;
    private boolean pickingValue;

    ColorPickerWidget(int x, int y, int width, int height, Component name, IntConsumer onPick) {
        super(x, y, width, height, name);
        this.onPick = onPick;
    }

    private static Identifier texture(String name) {
        return Identifier.fromNamespaceAndPath("voxelconfig", "textures/color_picker/" + name + ".png");
    }

    /** Shows this color without calling the pick callback. */
    void setColor(int color) {
        float[] hsv = Color.RGBtoHSB(ARGB.red(color), ARGB.green(color), ARGB.blue(color), null);
        h = hsv[0];
        s = hsv[1];
        v = hsv[2];
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT)
            return false;
        double dx = event.x() - wheelX();
        double dy = event.y() - centerY();
        pickingHueSat = dx * dx + dy * dy <= radius() * radius();
        pickingValue = Math.abs(event.x() - sliderX()) <= SLIDER_WIDTH / 2.0 && Math.abs(dy) <= radius();
        return pick(event);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        return event.button() == InputConstants.MOUSE_BUTTON_LEFT && pick(event);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        boolean picking = pickingHueSat || pickingValue;
        pickingHueSat = false;
        pickingValue = false;
        return picking;
    }

    private boolean pick(MouseButtonEvent event) {
        if (!pickingHueSat && !pickingValue)
            return false;
        double dx = event.x() - wheelX();
        double dy = event.y() - centerY();
        if (pickingValue)
            v = (float) Math.clamp((radius() - dy) / (radius() * 2.0), 0.0, 1.0);
        if (pickingHueSat) {
            h = (float) Mth.positiveModulo(Math.atan2(dy, dx) / (Math.PI * 2.0), 1.0);
            s = (float) Math.min(Math.sqrt(dx * dx + dy * dy) / radius(), 1.0);
        }
        onPick.accept(Color.HSBtoRGB(h, s, v));
        return true;
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        int radius = radius();
        int top = centerY() - radius;
        int hueSatColor = Color.HSBtoRGB(h, s, 1.0F);

        graphics.fillGradient(sliderX() - SLIDER_WIDTH / 2, top, sliderX() + SLIDER_WIDTH / 2, top + radius * 2, hueSatColor, 0xFF000000);
        handle(graphics, SLIDER_HANDLE, SLIDER_HANDLE_TINT, sliderX(), top + radius * 2.0F * (1.0F - v), 16, 8, Color.HSBtoRGB(h, s, v));

        graphics.blit(GuiPipeline.TEXTURED, WHEEL, wheelX() - radius, top, 0.0F, 0.0F, radius * 2, radius * 2, radius * 2, radius * 2, 0xFFFFFFFF);
        double angle = h * Math.PI * 2.0;
        handle(graphics, ROUND_HANDLE, ROUND_HANDLE_TINT, (float) (wheelX() + Math.cos(angle) * s * radius), (float) (centerY() + Math.sin(angle) * s * radius), 8, 8, hueSatColor);

        Font font = Minecraft.getInstance().font;
        int textY = top + radius * 2 - 9;
        graphics.text(font, "H/S", wheelX() - radius, textY, 0xFFFFFFFF);
        graphics.text(font, "V", sliderX() - SLIDER_WIDTH / 2 - font.width("V") - 4, textY, 0xFFFFFFFF);
    }

    private static void handle(GuiGraphicsExtractor graphics, Identifier frame, Identifier tint, float x, float y, int width, int height, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x - width / 2.0F, y - height / 2.0F);
        graphics.blit(GuiPipeline.TEXTURED, frame, 0, 0, 0.0F, 0.0F, width, height, width, height, 0xFFFFFFFF);
        graphics.blit(GuiPipeline.TEXTURED, tint, 0, 0, 0.0F, 0.0F, width, height, width, height, color);
        graphics.pose().popMatrix();
    }

    private int radius() {
        return getHeight() / 2;
    }

    private int wheelX() {
        return getX() + radius();
    }

    private int centerY() {
        return getY() + radius();
    }

    private int sliderX() {
        return getX() + getWidth() - SLIDER_WIDTH / 2;
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
    }
}
