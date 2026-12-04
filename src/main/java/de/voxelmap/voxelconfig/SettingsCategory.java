package de.voxelmap.voxelconfig;

import com.github.bsideup.jabel.Desugar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;

/**
 * Represents a top-level settings category displayed as a tab in the config screen.
 */
@Desugar
public record SettingsCategory(String id, Component title, List<SettingsGroup> groups) {
    public SettingsCategory(String id, String titleKey, List<SettingsGroup> groups) {
        this(id, new TranslatableComponent(titleKey), Collections.unmodifiableList(new ArrayList<>(groups)));
    }
}
