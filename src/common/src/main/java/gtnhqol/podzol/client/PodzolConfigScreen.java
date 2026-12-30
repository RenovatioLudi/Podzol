package gtnhqol.podzol.client;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.podzol.OtherMods;
import gtnhqol.podzol.PodzolConfig;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
//#if <=1.21.1
import net.minecraft.client.Minecraft;
//#endif
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
//#if >=26.1.2
import net.minecraft.network.chat.FontDescription;
//#endif
import net.minecraft.util.FormattedCharSequence;
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#endif

/**
 * The config screen the original used, Forge 1.7.10's as GTNH shows it: one row per option (name, value, undo, reset),
 * Done, Undo Changes, Reset to Default and Apply globally below, and Hodgepodge's search box. Changes apply on Done;
 * Esc drops them. Positions and colours are Forge's.
 */
public final class PodzolConfigScreen extends DrawnScreen {

    private static final int SLOT = 20;
    private static final int ENTRY = 16;
    private static final int TOP = 23;
    private static final int TOOLTIP_DELAY = 800;
    private static final int TOOLTIP_WIDTH = 300;
    private static final Component UNDO = Component.literal("↶");
    /**
     * In the uniform font, which has 1.7.10's narrow comet. The default font of these versions has a wider one of its
     * own.
     */
    private static final Component RESET = Component.literal("☄").withStyle(style -> style.withFont(
            //#if >=26.1.2
            new FontDescription.Resource(Identifier.withDefaultNamespace("uniform"))
            //#else
            Minecraft.UNIFORM_FONT
            //#endif
    ));

    private final Screen parent;
    private final boolean[] values = new boolean[PodzolConfig.Option.values().length];
    private String range;
    /** The mod that does the language switching instead of us, or null. */
    private final String languageMod = OtherMods.languageSwitcher();

    private final List<Row> rows = new ArrayList<>();
    private final List<Row> shown = new ArrayList<>();
    private String search = "";
    private boolean applyGlobally;
    private Button doneButton;
    private Button undoAll;
    private Button resetAll;
    private Button checkbox;
    private EditBox searchBox;
    private int labelX;
    private int controlX;
    private int controlWidth;
    private float scroll;
    private Drag drag = Drag.NONE;
    private int searchX;
    private int searchWidth;
    private Object hovered;
    private long hoveredSince;

    public PodzolConfigScreen(Screen parent) {
        super(Component.literal("/.minecraft/config/" + PodzolConfig.FILE_NAME));
        this.parent = parent;
        read();
    }

    /** What the held left button moves. */
    private enum Drag { NONE, BAR, LIST }

    /** One option: a toggle for the on/off ones, a number field for the pick block range ({@code option} null). */
    private static final class Row {
        PodzolConfig.Option option;
        String name;
        List<FormattedCharSequence> tooltip;
        AbstractWidget control;
        Button undo;
        Button reset;
        int y;
    }

    private void read() {
        for (PodzolConfig.Option option : PodzolConfig.Option.values()) values[option.ordinal()] = option.get();
        range = Integer.toString(PodzolConfig.pickBlockRange);
    }

    @Override
    protected void init() {
        rows.clear();
        scroll = 0;

        int labelWidth = font.width(PodzolConfig.PICK_RANGE_KEY);
        for (PodzolConfig.Option option : PodzolConfig.Option.values()) {
            labelWidth = Math.max(labelWidth, font.width(label(option)));
        }
        int viewWidth = labelWidth + 8 + width / 2;
        labelX = width / 2 - viewWidth / 2;
        controlX = labelX + labelWidth + 8;
        int maxRight = width / 2 + viewWidth / 2 - 5;
        controlWidth = maxRight - controlX - 45;

        for (PodzolConfig.Option option : PodzolConfig.Option.values()) rows.add(toggleRow(option, maxRight + 5));
        rows.add(rangeRow(maxRight + 5));
        addBottomButtons();
        addSearchBox();
        filter();
    }

    private Row toggleRow(PodzolConfig.Option option, int barX) {
        Row row = new Row();
        row.option = option;
        row.name = option.key;
        row.tooltip = takenOver(option)
                ? wrap(Component.translatable("podzol.config.taken_over", languageMod))
                : tooltipLines(option.key, option.comment, "[default: true]");
        row.control = addWidget(Button.builder(Component.empty(),
                b -> values[option.ordinal()] = !values[option.ordinal()])
                .createNarration(n -> Component.literal(label(option) + ": " + values[option.ordinal()]))
                .bounds(controlX, 0, controlWidth, 18).build());
        row.undo = addWidget(small(barX - 44, row.name, "undo", b -> values[option.ordinal()] = option.get()));
        row.reset = addWidget(small(barX - 22, row.name, "defaults", b -> values[option.ordinal()] = true));
        return row;
    }

    private Row rangeRow(int barX) {
        Row row = new Row();
        row.name = PodzolConfig.PICK_RANGE_KEY;
        String limits = "[range: " + PodzolConfig.MIN_PICK_RANGE + " ~ " + PodzolConfig.MAX_PICK_RANGE + ", default: "
                + PodzolConfig.DEFAULT_PICK_RANGE + "]";
        row.tooltip = tooltipLines(row.name, PodzolConfig.PICK_RANGE_COMMENT, limits);
        EditBox box = numberBox(row.name);
        box.setMaxLength(10000);
        box.setValue(range);
        box.setResponder(text -> {
            // digits and a leading minus only, as the original's number field
            if (text.matches("-?[0-9]*")) range = text;
            else box.setValue(range);
        });
        row.control = addWidget(box);
        row.undo = addWidget(small(barX - 44, row.name, "undo", b -> box.setValue(savedRange())));
        row.reset = addWidget(small(barX - 22, row.name, "defaults", b -> box.setValue(defaultRange())));
        return row;
    }

    /** The label of a row, with the mod that took the option over. */
    private String label(PodzolConfig.Option option) {
        return takenOver(option) ? option.key + " (" + languageMod + ")" : option.key;
    }

    /**
     * A field drawn as 1.7.10 draws it: the text sits 4 pixels into the box and {@link #frame} draws the box. A typed
     * letter is ignored where it is, so the cursor does not move.
     */
    private EditBox numberBox(String name) {
        EditBox box = new EditBox(font, controlX + 6, 0, controlWidth - 12, 8, Component.literal(name)) {
            @Override
            public void insertText(String text) {
                boolean minus = text.equals("-") && getCursorPosition() == 0 && !getValue().startsWith("-");
                if (text.matches("[0-9]*") || minus) super.insertText(text);
            }
        };
        box.setBordered(false);
        return box;
    }

    private void frame(int x, int y, int w, int h) {
        fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFFA0A0A0);
        fill(x, y, x + w, y + h, 0xFF000000);
    }

    private static boolean inside(double x, double y, int left, int top, int w, int h) {
        return x >= left && x < left + w && y >= top && y < top + h;
    }

    private static Button small(int x, String name, String key, Button.OnPress press) {
        // the buttons show a glyph drawn over them, so the narrator gets its words here
        return Button.builder(Component.empty(), press)
                .createNarration(n -> Component.literal(name + ": " + I18n.get("podzol.config." + key)))
                .bounds(x, 0, 18, 18).build();
    }

    private static Component tr(String key) {
        return Component.translatable("podzol.config." + key);
    }

    private int doneWidth() {
        return Math.max(font.width(CommonComponents.GUI_DONE) + 20, 100);
    }

    private int glyphButtonWidth(Component glyph, String key) {
        return font.width(" " + I18n.get("podzol.config." + key)) + font.width(glyph) * 2 + 20;
    }

    private int checkWidth() {
        return font.width(tr("apply_globally")) + 13;
    }

    private void addBottomButtons() {
        int done = doneWidth();
        int undo = glyphButtonWidth(UNDO, "undo");
        int reset = glyphButtonWidth(RESET, "defaults");
        int x = width / 2 - (done + 5 + undo + 5 + reset + 5 + checkWidth()) / 2;
        doneButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
            apply();
            onClose();
        }).createNarration(n -> Component.translatable("gui.done"))
                .bounds(x, height - 29, done, 20).build());
        undoAll = addRenderableWidget(Button.builder(Component.empty(), b -> {
            // as in the original, only the rows the search shows
            for (Row row : shown) {
                if (row.option == null) setRange(savedRange());
                else if (!takenOver(row.option)) values[row.option.ordinal()] = row.option.get();
            }
        }).createNarration(n -> Component.translatable("podzol.config.undo"))
                .bounds(x + done + 5, height - 29, undo, 20).build());
        resetAll = addRenderableWidget(Button.builder(Component.empty(), b -> {
            for (Row row : shown) {
                if (row.option == null) setRange(defaultRange());
                else if (!takenOver(row.option)) values[row.option.ordinal()] = true;
            }
        }).createNarration(n -> Component.translatable("podzol.config.defaults"))
                .bounds(x + done + 5 + undo + 5, height - 29, reset, 20).build());
        // Forge draws its checkbox on a disabled button; clicked() handles the click. It only matters for screens
        // with categories below them, which this one has none of.
        checkbox = Button.builder(Component.empty(), b -> {
        }).createNarration(n -> Component.translatable("podzol.config.apply_globally"))
                .bounds(x + done + 5 + undo + 5 + reset + 5, height - 24, 11, 11).build();
        checkbox.active = false;
    }

    private void addSearchBox() {
        searchX = width / 2 + font.width(title) / 2 + 10;
        searchWidth = Math.max(8, width - searchX - 10);
        searchBox = new EditBox(font, searchX + 4, 7, searchWidth - 8, 8, tr("search"));
        searchBox.setBordered(false);
        searchBox.setMaxLength(32);
        searchBox.setValue(search);
        searchBox.setResponder(value -> {
            search = value;
            filter();
        });
        addWidget(searchBox);
    }

    private void filter() {
        String pattern = search.toLowerCase(Locale.ROOT);
        shown.clear();
        for (Row row : rows) {
            if (row.name.toLowerCase(Locale.ROOT).contains(pattern)) shown.add(row);
        }
    }

    private void setRange(String text) {
        for (Row row : rows) {
            if (row.control instanceof EditBox box) box.setValue(text);
        }
    }

    private static String savedRange() {
        return Integer.toString(PodzolConfig.pickBlockRange);
    }

    private static String defaultRange() {
        return Integer.toString(PodzolConfig.DEFAULT_PICK_RANGE);
    }

    private boolean takenOver(PodzolConfig.Option option) {
        return option == PodzolConfig.Option.FAST_LANG && languageMod != null;
    }

    /** The number in the field, or null when there is none. */
    private static Integer number(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean valid(String text) {
        Integer number = number(text);
        return number != null && number >= PodzolConfig.MIN_PICK_RANGE && number <= PodzolConfig.MAX_PICK_RANGE;
    }

    /** As the original saves it: a number out of range goes to the nearer limit, no number at all to the default. */
    private static int toSave(String text) {
        Integer number = number(text);
        if (number == null) return PodzolConfig.DEFAULT_PICK_RANGE;
        return Math.max(PodzolConfig.MIN_PICK_RANGE, Math.min(PodzolConfig.MAX_PICK_RANGE, number));
    }

    private boolean changed(Row row) {
        // the original compares the number, so "0256" is no change, but it compares the text for the default
        if (row.option == null) {
            Integer number = number(range);
            return number == null || number != PodzolConfig.pickBlockRange;
        }
        return !takenOver(row.option) && values[row.option.ordinal()] != row.option.get();
    }

    private boolean isDefault(Row row) {
        if (row.option == null) return range.equals(defaultRange());
        return takenOver(row.option) || values[row.option.ordinal()];
    }

    private List<FormattedCharSequence> wrap(Component text) {
        return font.split(text, TOOLTIP_WIDTH);
    }

    private List<FormattedCharSequence> tooltipLines(String name, String comment, String limits) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.addAll(wrap(Component.literal(name).withStyle(ChatFormatting.GREEN)));
        // Forge 1.7.10 ends the comment with the limits and then repeats them on a line of their own
        lines.addAll(wrap(Component.literal(comment + " " + limits).withStyle(ChatFormatting.YELLOW)));
        lines.addAll(wrap(Component.literal(limits).withStyle(ChatFormatting.AQUA)));
        return lines;
    }

    private int bottom() {
        return height - 32;
    }

    /** How far the list can scroll; negative half of the free space when it is short, which centres it. */
    private int maxScroll() {
        int max = shown.size() * SLOT - (bottom() - TOP - 4);
        return max < 0 ? max / 2 : max;
    }

    private void clampScroll() {
        if (scroll < 0) scroll = 0;
        if (scroll > maxScroll()) scroll = maxScroll();
    }

    private int barX() {
        return width / 2 + (controlX - labelX + width / 2) / 2;
    }

    @Override
    protected void drawContent() {
        clampScroll();
        dirt(TOP, bottom(), (int) scroll, 32);
        boolean over = mouseY >= TOP && mouseY < bottom();
        int x = over ? mouseX : -1;
        int y = over ? mouseY : -1;
        for (Row row : rows) {
            show(row.control, false);
            show(row.undo, false);
            show(row.reset, false);
        }
        scissor(0, TOP, width, bottom());
        for (int i = 0; i < shown.size(); i++) {
            int rowY = TOP + 4 - (int) scroll + i * SLOT;
            if (rowY > bottom() || rowY + ENTRY < TOP) continue;
            drawRow(shown.get(i), rowY, x, y);
        }
        unscissor();

        dirt(0, TOP, 0, 64);
        dirt(bottom(), height, 0, 64);
        gradient(0, TOP, width, TOP + 4, 0xFF000000, 0x00000000);
        gradient(0, bottom() - 4, width, bottom(), 0x00000000, 0xFF000000);
        drawScrollBar();
    }

    private void drawRow(Row row, int rowY, int x, int y) {
        row.y = rowY;
        show(row.control, true);
        show(row.undo, true);
        show(row.reset, true);
        row.control.setY(row.option == null ? rowY + 5 : rowY);
        row.undo.setY(rowY);
        row.reset.setY(rowY);
        boolean taken = row.option != null && takenOver(row.option);
        boolean changed = changed(row);
        row.undo.active = changed;
        row.reset.active = !isDefault(row);
        if (row.option != null) row.control.active = !taken;

        // grey, white italics once changed, red when the value is bad; dark grey and the other mod's name when taken
        ChatFormatting colour = row.option == null && !valid(range) ? ChatFormatting.RED
                : taken ? ChatFormatting.DARK_GRAY : changed ? ChatFormatting.WHITE : ChatFormatting.GRAY;
        String name = row.option == null ? row.name : label(row.option);
        plain(Component.literal(name).withStyle(style -> style.applyFormat(colour).withItalic(changed)), labelX,
                rowY + ENTRY / 2 - 9 / 2, 0xFFFFFF);
        if (row.option == null) frame(controlX + 2, rowY + 1, controlWidth - 4, 16);
        renderWidget(row.control, x, y);
        if (row.option != null) {
            boolean value = values[row.option.ordinal()];
            centered(Component.literal(Boolean.toString(value)), controlX + controlWidth / 2, rowY + 5,
                    taken ? 0xA0A0A0 : value ? 0x00AA00 : 0xAA0000);
        }
        renderWidget(row.undo, x, y);
        centeredNudged(UNDO, row.undo.getX() + 9, rowY + 5, labelColour(row.undo, x, y));
        renderWidget(row.reset, x, y);
        centeredNudged(RESET, row.reset.getX() + 9, rowY + 5, labelColour(row.reset, x, y));
    }

    private void drawScrollBar() {
        int max = maxScroll();
        if (max <= 0) return;
        int track = bottom() - TOP;
        int bar = barLength();
        int y = Math.max(TOP, (int) scroll * (track - bar) / max + TOP);
        fill(barX(), TOP, barX() + 6, bottom(), 0xFF000000);
        fill(barX(), y, barX() + 6, y + bar, 0xFF808080);
        fill(barX(), y, barX() + 5, y + bar - 1, 0xFFC0C0C0);
    }

    private int barLength() {
        int track = bottom() - TOP;
        // a search with no match leaves no rows, and a very low window still has a bar then
        return Math.max(32, Math.min(track * track / (Math.max(1, shown.size()) * SLOT), track - 8));
    }

    /** The label colour of a Forge button. */
    private static int labelColour(AbstractWidget widget, int x, int y) {
        if (!widget.active) return 0xA0A0A0;
        return widget.isMouseOver(x, y) ? 0xFFFFA0 : 0xE0E0E0;
    }

    @Override
    protected void drawOverlay() {
        undoAll.active = shown.stream().anyMatch(this::changed);
        resetAll.active = !shown.stream().allMatch(this::isDefault);

        centered(title, width / 2, 8, 0xFFFFFF);
        // vanilla would draw this label white; Forge's is grey, and yellow under the cursor
        centered(CommonComponents.GUI_DONE, doneButton.getX() + doneButton.getWidth() / 2, doneButton.getY() + 6,
                labelColour(doneButton, mouseX, mouseY));
        glyphLabel(undoAll, UNDO, "undo");
        glyphLabel(resetAll, RESET, "defaults");
        renderWidget(checkbox, mouseX, mouseY);
        if (applyGlobally) {
            centered(Component.literal("x"), checkbox.getX() + 11 / 2 + 1, checkbox.getY() + 1, 0xE0E0E0);
        }
        text(tr("apply_globally"), checkbox.getX() + 13, checkbox.getY() + 2, 0xE0E0E0);
        frame(searchX, 5, searchWidth, 12);
        renderWidget(searchBox, mouseX, mouseY);
        if (searchBox.getValue().isEmpty() && !searchBox.isFocused()) {
            plain(tr("search"), searchX + 2, 8, 0xFFFFFF);
        }
        drawTooltips();
    }

    /** A button label with its glyph at twice the size, placed as Forge's glyph button places it. */
    private void glyphLabel(Button button, Component glyph, String key) {
        Component label = Component.literal(" " + I18n.get("podzol.config." + key));
        int glyphWidth = font.width(glyph) * 2;
        int colour = labelColour(button, mouseX, mouseY);
        int glyphX = (int) ((button.getX() + button.getWidth() / 2 - font.width(label) / 2) / 2.0F
                - glyphWidth / 4.0F + 2);
        int glyphY = (int) ((button.getY() + (20 - 8) / 2.0F / 2.0F - 1) / 2.0F);
        centeredDouble(glyph, glyphX, glyphY, colour);
        centered(label, (int) (button.getX() + button.getWidth() / 2 + glyphWidth / 2.0F), button.getY() + 6, colour);
    }

    /** Forge's hover test, both edges included. */
    private boolean over(int left, int top, int w, int h) {
        return mouseX >= left && mouseX <= left + w && mouseY >= top && mouseY <= top + h;
    }

    private boolean over(AbstractWidget widget) {
        return isShown(widget) && over(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight());
    }

    private void drawTooltips() {
        Object key = null;
        List<FormattedCharSequence> lines = null;
        if (mouseY > TOP && mouseY < bottom()) {
            for (Row row : shown) {
                if (!isShown(row.control)) continue;
                if (over(2, row.y, controlX - 10, ENTRY)) {
                    key = row;
                    lines = row.tooltip;
                }
                if (over(row.undo)) {
                    key = row.undo;
                    lines = wrap(tr("undo"));
                }
                if (over(row.reset)) {
                    key = row.reset;
                    lines = wrap(tr("defaults"));
                }
            }
        }
        if (over(undoAll)) {
            key = undoAll;
            lines = wrap(tr("undo_all"));
        }
        if (over(resetAll)) {
            key = resetAll;
            lines = wrap(tr("defaults_all"));
        }
        if (over(checkbox.getX(), checkbox.getY(), checkWidth(), 11)) {
            key = checkbox;
            lines = wrap(tr("apply_globally.hint"));
        }
        if (key != hovered) {
            hovered = key;
            hoveredSince = System.currentTimeMillis();
        }
        if (key != null && System.currentTimeMillis() - hoveredSince >= TOOLTIP_DELAY) tooltip(lines);
    }

    @Override
    protected boolean clicked(double x, double y, int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT && x >= checkbox.getX() && x < checkbox.getX() + checkWidth() && y >= checkbox.getY()
                && y < checkbox.getY() + 11) {
            applyGlobally = !applyGlobally;
            checkbox.playDownSound(minecraft.getSoundManager());
            return true;
        }
        // a click anywhere in a field's box focuses it, a right click also empties the search
        if (inside(x, y, searchX - 1, 4, searchWidth + 2, 14)) {
            if (button == InputConstants.MOUSE_BUTTON_RIGHT) searchBox.setValue("");
            setFocused(searchBox);
            if (!searchBox.isMouseOver(x, y)) return true;
        }
        // a row cut off by the list's edge can't be clicked outside the list
        if (y < TOP || y > bottom()) {
            for (Row row : rows) {
                show(row.control, false);
                show(row.undo, false);
                show(row.reset, false);
            }
        } else {
            boolean onWidget = false;
            for (Row row : shown) {
                if (!isShown(row.control)) continue;
                if (row.option == null && inside(x, y, controlX, row.y, controlWidth, 18)) {
                    setFocused(row.control);
                    if (!row.control.isMouseOver(x, y)) return true;
                }
                onWidget |= row.control.isMouseOver(x, y) || row.undo.isMouseOver(x, y) || row.reset.isMouseOver(x, y);
            }
            // the scroll bar, or any empty spot of the list, drags it
            if (button == InputConstants.MOUSE_BUTTON_LEFT && maxScroll() > 0 && !onWidget) {
                drag = x >= barX() && x <= barX() + 6 ? Drag.BAR : Drag.LIST;
            }
        }
        return false;
    }

    @Override
    protected void released() {
        drag = Drag.NONE;
    }

    @Override
    protected boolean dragged(double dy) {
        if (drag == Drag.NONE) return false;
        if (drag == Drag.LIST) {
            scroll -= (float) dy;
        } else {
            int track = bottom() - TOP;
            int bar = barLength();
            scroll += (float) (dy * Math.max(1, maxScroll()) / Math.max(1, track - bar));
        }
        clampScroll();
        return true;
    }

    @Override
    protected boolean scrolled(double amount) {
        if (amount == 0 || mouseY < TOP || mouseY > bottom()) return false;
        scroll += amount > 0 ? -SLOT / 2 : SLOT / 2;
        clampScroll();
        return true;
    }

    private void apply() {
        for (PodzolConfig.Option option : PodzolConfig.Option.values()) option.set(values[option.ordinal()]);
        PodzolConfig.pickBlockRange = toSave(range);
        PodzolConfig.save();
        PodzolClient.tellServer();
    }

    @Override
    public void onClose() {
        //#if >=26.2
        minecraft.gui.setScreen(parent);
        //#else
        minecraft.setScreen(parent);
        //#endif
    }
}
