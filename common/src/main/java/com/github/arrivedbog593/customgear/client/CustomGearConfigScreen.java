package com.github.arrivedbog593.customgear.client;

import com.github.arrivedbog593.customgear.config.CustomGearConfig;
import com.github.arrivedbog593.customgear.config.LevelNumerals;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The client options of customgear-client.toml, opened from NeoForge's
 * Config button in the Mods list or from Mod Menu on Fabric. The same
 * buttons as Borderless Window's screen: one cycle button per option, with
 * its explanation as a tooltip, under a header per section.
 * <p>
 * Changes apply at once: tooltips read the numeral style every time they
 * are built, and a container reads keep_search_phrase when it opens. The
 * file is written once, on close, rather than on every click. The common
 * file (the multiplayer handshake) is not here: it is the server's to
 * decide, and a client changing its own copy would do nothing.
 */
public class CustomGearConfigScreen extends Screen {

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    /** From a section header down to its button. */
    private static final int HEADER_GAP = 14;
    /** From one section's button down to the next header. */
    private static final int SECTION_GAP = 32;

    private final Screen parent;
    /** Header text and its y, drawn in render(); the buttons draw themselves. */
    private final List<Header> headers = new ArrayList<>();

    private record Header(Component text, int y) {}

    public CustomGearConfigScreen(Screen parent) {
        super(Component.translatable("config.customgear.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        headers.clear();
        int x = this.width / 2 - BUTTON_WIDTH / 2;
        int y = 40;

        headers.add(new Header(Component.translatable("config.customgear.section.tooltips"), y));
        y += HEADER_GAP;
        this.addRenderableWidget(
                CycleButton.builder((LevelNumerals style) -> Component.translatable(
                                "config.customgear.level_numerals." + style.name().toLowerCase(Locale.ROOT)))
                        .withValues(LevelNumerals.values())
                        .withInitialValue(CustomGearConfig.LEVEL_NUMERALS.get())
                        .withTooltip(style -> Tooltip.create(
                                Component.translatable("config.customgear.level_numerals.tooltip")))
                        .create(x, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("config.customgear.level_numerals"),
                                (button, style) -> CustomGearConfig.LEVEL_NUMERALS.set(style)));

        y += SECTION_GAP;
        headers.add(new Header(Component.translatable("config.customgear.section.containers"), y));
        y += HEADER_GAP;
        this.addRenderableWidget(
                CycleButton.onOffBuilder(CustomGearConfig.KEEP_SEARCH_PHRASE.get())
                        .withTooltip(value -> Tooltip.create(
                                Component.translatable("config.customgear.keep_search_phrase.tooltip")))
                        .create(x, y, BUTTON_WIDTH, BUTTON_HEIGHT,
                                Component.translatable("config.customgear.keep_search_phrase"),
                                (button, value) -> CustomGearConfig.KEEP_SEARCH_PHRASE.set(value)));

        this.addRenderableWidget(
                Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                        .bounds(x, this.height - 26, BUTTON_WIDTH, BUTTON_HEIGHT)
                        .build());
    }

    @Override
    public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 12, 0xFFFFFF);
        for (Header header : headers) {
            graphics.drawCenteredString(this.font, header.text(), this.width / 2, header.y(), 0xFFFF55);
        }
    }

    @Override
    public void onClose() {
        CustomGearConfig.saveClient();
        if (this.minecraft != null) {
            this.minecraft.setScreen(this.parent);
        }
    }
}
