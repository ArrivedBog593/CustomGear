package com.github.arrivedbog593.customgear.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

/** Draws the container grid — nine per row, count in the corner of each cell. */
public record ContainerTooltipRenderer(ContainerTooltip data) implements ClientTooltipComponent {

    private static final int PER_ROW = 9;
    private static final int CELL = 18;
    private static final int HEADER = 10;


    private int rows() {
        return Math.max(1, (data.entries().size() + PER_ROW - 1) / PER_ROW);
    }

    @Override
    public int getHeight(@NotNull Font font) {
        return HEADER + rows() * CELL + (data.hidden() > 0 ? 12 : 0) + 4;
    }


    @Override
    public int getWidth(@NotNull Font font) {
        return Math.clamp(data.entries().size(), 1, PER_ROW) * CELL;
    }

    /**
     * A count that fits its cell: exact below 1000, then 3.4k, 19k, 1.2M. Cut,
     * not rounded, so it never says there is more than there is.
     */
    private static String shortCount(long count) {
        if (count < 1000) return String.valueOf(count);
        long unit = count < 1_000_000 ? 1000 : 1_000_000;
        long whole = count / unit;
        long tenth = count % unit * 10 / unit;
        String number = whole < 10 && tenth > 0 ? whole + "." + tenth : String.valueOf(whole);
        return number + (unit == 1000 ? "k" : "M");
    }

    @Override
    public void renderImage(@NotNull Font font, int x, int y, int width, int height,
                            @NotNull GuiGraphics g) {
        // Drawn here rather than as a tooltip line: vanilla inserts the image
        // immediately after the item's name, so any text line added from
        // appendHoverText lands BELOW it no matter what index it is given.
        g.drawString(font, Component.translatable("tooltip.customgear.container.contents")
                .withStyle(ChatFormatting.GOLD), x, y, -1, false);

        for (int i = 0; i < data.entries().size(); i++) {
            int cx = x + (i % PER_ROW) * CELL;
            int cy = y + HEADER + (i / PER_ROW) * CELL;
            ContainerTooltip.Entry entry = data.entries().get(i);
            // The count is drawn separately because the stack is kept at one:
            // a real count above 99 would render as a truncated number.
            g.renderItem(entry.stack(), cx, cy);
            g.renderItemDecorations(font, entry.stack(), cx, cy, shortCount(entry.total()));
        }

        if (data.hidden() > 0) {
            g.drawString(font,
                    Component.translatable("tooltip.customgear.container.more", data.hidden()),
                    x, y + HEADER + rows() * CELL + 2, 0xFFAAAAAA, false);
        }
    }
}