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
 * The config screen, in the shape of the Forge screen the original used: one row per option (name, value, undo, reset)
 * and Done, Undo Changes, Reset to Default. Changes apply on Done; Esc drops them.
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
                rebuild();
            }).bounds(left + 148, y, 66, 20).tooltip(tooltip(option.key, option.comment, "[default: true]")).build();
            addRenderableWidget(value);
            undo(y, values[i] != option.get(), () -> {
                values[i] = option.get();
                rebuild();
            });
            reset(y, !values[i], () -> {
                values[i] = true;
                rebuild();
            });
            y += ROW;
        }

        String saved = Integer.toString(PodzolConfig.pickBlockRange);
        String standard = Integer.toString(PodzolConfig.DEFAULT_PICK_RANGE);
        label(Component.literal(PodzolConfig.PICK_RANGE_KEY), left, y + 6);
        EditBox box = new EditBox(font, left + 149, y + 1, 64, 18, Component.literal(PodzolConfig.PICK_RANGE_KEY));
        box.setMaxLength(5);
        box.setValue(range);
        box.setTooltip(tooltip(PodzolConfig.PICK_RANGE_KEY, PodzolConfig.PICK_RANGE_COMMENT, "[range: "
                + PodzolConfig.MIN_PICK_RANGE + " ~ " + PodzolConfig.MAX_PICK_RANGE + ", default: " + standard + "]"));
        addRenderableWidget(box);
        Button undoRange = undo(y, !range.equals(saved), () -> box.setValue(saved));
        Button resetRange = reset(y, !range.equals(standard), () -> box.setValue(standard));
        box.setResponder(text -> {
            // digits and a leading minus only, as the original's number field
            if (!text.matches("-?[0-9]*")) {
                box.setValue(range);
                return;
            }
            range = text;
            undoRange.active = !range.equals(saved);
            resetRange.active = !range.equals(standard);
        });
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

    private Button undo(int y, boolean active, Runnable action) {
        return rowButton("podzol.config.undo_row", "podzol.config.undo", width / 2 - 150 + 218, 40, y, active, action);
    }

    private Button reset(int y, boolean active, Runnable action) {
        return rowButton("podzol.config.reset", "podzol.config.defaults", width / 2 - 150 + 261, 39, y, active, action);
    }

    private Button rowButton(String name, String hint, int x, int w, int y, boolean active, Runnable action) {
        Button button = Button.builder(Component.translatable(name), pressed -> action.run()).bounds(x, y, w, 20)
                .tooltip(Tooltip.create(Component.translatable(hint))).build();
        button.active = active;
        return addRenderableWidget(button);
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
        // an empty or unreadable number falls back to the default, as in the original's screen
        PodzolConfig.pickBlockRange = PodzolConfig.parseRange(range, PodzolConfig.DEFAULT_PICK_RANGE);
        PodzolConfig.save();
        PodzolClient.tellServer();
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
