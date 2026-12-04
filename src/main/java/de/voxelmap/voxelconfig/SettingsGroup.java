package de.voxelmap.voxelconfig;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * A group of related settings within a category, rendered with a header.
 */
public record SettingsGroup(Component title, List<SettingsOption<?>> options) {
    public SettingsGroup(String titleKey, List<SettingsOption<?>> options) {
        this(new TranslatableComponent(titleKey), List.copyOf(options));
    }
}
