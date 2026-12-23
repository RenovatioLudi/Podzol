package gtnhqol.podzol.client;

import gtnhqol.podzol.PodzolConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
//#if 1.20.1
import net.minecraft.client.gui.GuiGraphics;
//#endif

/**
 * The config screen, in the shape of the Forge screen the original used: one row per option (name, value, reset) and
 * Done, Undo Changes, Reset to Default. Changes apply on Done; Esc drops them.
 */
public final class PodzolConfigScreen extends Screen {

    private static final int ROW = 24;

    private final Screen parent;
    private final boolean[] values = new boolean[PodzolConfig.Option.values().length];
    private String range;

    public PodzolConfigScreen(Screen parent) {
        super(Component.literal("config/" + PodzolConfig.FILE_NAME));
        this.parent = parent;
        read();
    }

    private void read() {
        for (PodzolConfig.Option option : PodzolConfig.Option.values()) values[option.ordinal()] = option.get();
        range = Integer.toString(PodzolConfig.pickBlockRange);
    }

    @Override
    protected void init() {
        int left = width / 2 - 150;
        int top = Math.max(28, height / 2 - 100);

        label(title, -1, top - 18);

        int y = top;
        for (PodzolConfig.Option option : PodzolConfig.Option.values()) {
            int i = option.ordinal();
            label(Component.literal(option.key), left, y + 6);
            Button value = Button.builder(bool(values[i]), button -> {
                values[i] = !values[i];
                button.setMessage(bool(values[i]));
            }).bounds(left + 180, y, 70, 20).tooltip(tooltip(option.key, option.comment, "[default: true]")).build();
            addRenderableWidget(value);
            addRenderableWidget(Button.builder(Component.translatable("podzol.config.reset"), button -> {
                values[i] = true;
                value.setMessage(bool(true));
            }).bounds(left + 255, y, 45, 20).build());
            y += ROW;
        }

        label(Component.literal(PodzolConfig.PICK_RANGE_KEY), left, y + 6);
        EditBox box = new EditBox(font, left + 181, y + 1, 68, 18, Component.literal(PodzolConfig.PICK_RANGE_KEY));
        box.setMaxLength(5);
        box.setValue(range);
        box.setResponder(text -> range = text);
        box.setTooltip(tooltip(PodzolConfig.PICK_RANGE_KEY, PodzolConfig.PICK_RANGE_COMMENT, "[range: "
                + PodzolConfig.MIN_PICK_RANGE + " ~ " + PodzolConfig.MAX_PICK_RANGE + ", default: "
                + PodzolConfig.DEFAULT_PICK_RANGE + "]"));
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.translatable("podzol.config.reset"),
                button -> box.setValue(Integer.toString(PodzolConfig.DEFAULT_PICK_RANGE)))
                .bounds(left + 255, y, 45, 20).build());
        y += ROW + 8;

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            apply();
            onClose();
        }).bounds(left, y, 96, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("podzol.config.undo"), button -> {
            read();
            rebuild();
        }).bounds(left + 102, y, 96, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("podzol.config.defaults"), button -> {
            for (int i = 0; i < values.length; i++) values[i] = true;
            range = Integer.toString(PodzolConfig.DEFAULT_PICK_RANGE);
            rebuild();
        }).bounds(left + 204, y, 96, 20).build());
    }

    private void rebuild() {
        clearWidgets();
        init();
    }

    /** A line of text; {@code x} below zero centers it. */
    private void label(Component text, int x, int y) {
        AbstractWidget widget = new StringWidget(text, font);
        widget.setX(x < 0 ? (width - widget.getWidth()) / 2 : x);
        widget.setY(y);
        addRenderableWidget(widget);
    }

    private static Component bool(boolean value) {
        return Component.literal(Boolean.toString(value)).withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private static Tooltip tooltip(String name, String comment, String limits) {
        return Tooltip.create(Component.empty()
                .append(Component.literal(name + "\n").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(comment + "\n").withStyle(ChatFormatting.YELLOW))
                .append(Component.literal(limits).withStyle(ChatFormatting.AQUA)));
    }

    private void apply() {
        for (PodzolConfig.Option option : PodzolConfig.Option.values()) option.set(values[option.ordinal()]);
        PodzolConfig.pickBlockRange = PodzolConfig.parseRange(range, PodzolConfig.pickBlockRange);
        PodzolConfig.save();
    }

    //#if 1.20.1
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    //#endif
    @Override
    public void onClose() {
        //#if >=26.2
        minecraft.gui.setScreen(parent);
        //#else
        minecraft.setScreen(parent);
        //#endif
    }
}
