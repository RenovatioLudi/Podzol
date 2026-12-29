package gtnhqol.podzol.client;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
//#endif
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#endif

/**
 * A screen drawn in two passes, {@link #drawContent} under the widgets and {@link #drawOverlay} over them, with plain
 * mouse hooks. The drawing and input calls that differ between Minecraft versions stay in here.
 */
abstract class DrawnScreen extends Screen {

    //#if <=1.21.1
    private static final ResourceLocation DIRT = ResourceLocation.tryParse("minecraft:textures/block/dirt.png");
    protected GuiGraphics graphics;
    //#else
    private static final Identifier DIRT = Identifier.tryParse("minecraft:textures/block/dirt.png");
    protected GuiGraphicsExtractor graphics;
    //#endif
    protected int mouseX;
    protected int mouseY;
    private float partial;

    DrawnScreen(Component title) {
        super(title);
    }

    protected abstract void drawContent();

    protected abstract void drawOverlay();

    /** A press before the widgets get it; true takes it. */
    protected boolean clicked(double x, double y, int button) {
        return false;
    }

    protected void released() {
    }

    protected boolean dragged(double dy) {
        return false;
    }

    protected boolean scrolled(double amount) {
        return false;
    }

    //#if <=1.20.1
    @Override
    public void render(GuiGraphics g, int x, int y, float partialTick) {
        capture(g, x, y, partialTick);
        drawContent();
        super.render(g, x, y, partialTick);
        drawOverlay();
    }

    private void capture(GuiGraphics g, int x, int y, float partialTick) {
        graphics = g;
        mouseX = x;
        mouseY = y;
        partial = partialTick;
    }

    @Override
    public void tick() {
        for (GuiEventListener child : children()) {
            if (child instanceof EditBox box) box.tick();
        }
    }
    //#elif <=1.21.1
    @Override
    public void renderBackground(GuiGraphics g, int x, int y, float partialTick) {
        capture(g, x, y, partialTick);
        super.renderBackground(g, x, y, partialTick);
        drawContent();
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float partialTick) {
        super.render(g, x, y, partialTick);
        capture(g, x, y, partialTick);
        drawOverlay();
    }

    private void capture(GuiGraphics g, int x, int y, float partialTick) {
        graphics = g;
        mouseX = x;
        mouseY = y;
        partial = partialTick;
    }
    //#elif <=26.3
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int x, int y, float partialTick) {
        capture(g, x, y, partialTick);
        super.extractBackground(g, x, y, partialTick);
        drawContent();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int x, int y, float partialTick) {
        super.extractRenderState(g, x, y, partialTick);
        capture(g, x, y, partialTick);
        drawOverlay();
    }

    private void capture(GuiGraphicsExtractor g, int x, int y, float partialTick) {
        graphics = g;
        mouseX = x;
        mouseY = y;
        partial = partialTick;
    }
    //#else
    @Override
    public void extractBackground(GuiGraphicsExtractor g) {
        capture(g);
        super.extractBackground(g);
        drawContent();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        super.extractRenderState(g);
        capture(g);
        drawOverlay();
    }

    private void capture(GuiGraphicsExtractor g) {
        graphics = g;
        mouseX = g.mouseX();
        mouseY = g.mouseY();
        partial = g.partialTicks();
    }
    //#endif

    //#if <=1.21.1
    @Override
    public boolean mouseClicked(double x, double y, int button) {
        unfocusOutside(x, y);
        return clicked(x, y, button) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        released();
        boolean taken = super.mouseReleased(x, y, button);
        unfocusButton();
        return taken;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        return dragged(dy) || super.mouseDragged(x, y, button, dx, dy);
    }
    //#else
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        unfocusOutside(event.x(), event.y());
        return clicked(event.x(), event.y(), event.button()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        released();
        boolean taken = super.mouseReleased(event);
        unfocusButton();
        return taken;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        return dragged(dy) || super.mouseDragged(event, dx, dy);
    }
    //#endif

    //#if <=1.20.1
    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        return scrolled(amount) || super.mouseScrolled(x, y, amount);
    }
    //#else
    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return scrolled(scrollY) || super.mouseScrolled(x, y, scrollX, scrollY);
    }
    //#endif

    /** A clicked button does not stay lit or take Space and Enter, as in 1.7.10. */
    private void unfocusButton() {
        if (getFocused() instanceof Button) setFocused(null);
    }

    /** A text field loses the keyboard when the click is somewhere else, as in 1.7.10. */
    private void unfocusOutside(double x, double y) {
        if (getFocused() instanceof EditBox box && !box.isMouseOver(x, y)) setFocused(null);
    }

    /** {@code visible} is protected from 26.4 on. */
    protected static void show(AbstractWidget widget, boolean visible) {
        //#if <=26.3
        widget.visible = visible;
        //#else
        widget.setVisible(visible);
        //#endif
    }

    protected static boolean isShown(AbstractWidget widget) {
        //#if <=26.3
        return widget.visible;
        //#else
        return widget.isVisible();
        //#endif
    }

    protected void fill(int x0, int y0, int x1, int y1, int color) {
        graphics.fill(x0, y0, x1, y1, color);
    }

    protected void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        graphics.fillGradient(x0, y0, x1, y1, top, bottom);
    }

    /**
     * 1.7.10's options background over {@code y0} to {@code y1}: the dirt texture, 32 gui pixels a tile, shifted up by
     * {@code offset} and tinted to {@code shade} out of 255.
     */
    protected void dirt(int y0, int y1, int offset, int shade) {
        for (int tileY = y0 - Math.floorMod(y0 + offset, 32); tileY < y1; tileY += 32) {
            int top = Math.max(tileY, y0);
            int height = Math.min(tileY + 32, y1) - top;
            int v = top - tileY;
            for (int x = 0; x < width; x += 32) {
                int w = Math.min(32, width - x);
                //#if <=1.21.1
                graphics.blit(DIRT, x, top, w, height, 0, v, w, height, 32, 32);
                //#else
                graphics.blit(DIRT, x, top, x + w, top + height, 0, w / 32.0F, v / 32.0F, (v + height) / 32.0F);
                //#endif
            }
        }
        // black over the picture darkens it exactly as 1.7.10's tint does
        fill(0, y0, width, y1, (255 - shade) << 24);
    }

    protected void scissor(int x0, int y0, int x1, int y1) {
        graphics.enableScissor(x0, y0, x1, y1);
    }

    protected void unscissor() {
        graphics.disableScissor();
    }

    protected void text(Component text, int x, int y, int color) {
        //#if <=1.21.1
        graphics.drawString(font, text, x, y, color | 0xFF000000);
        //#else
        graphics.text(font, text, x, y, color | 0xFF000000);
        //#endif
    }

    /** The text without its shadow. */
    protected void plain(Component text, int x, int y, int color) {
        //#if <=1.21.1
        graphics.drawString(font, text, x, y, color | 0xFF000000, false);
        //#else
        graphics.text(font, text, x, y, color | 0xFF000000, false);
        //#endif
    }

    protected void centered(Component text, int x, int y, int color) {
        text(text, x - font.width(text) / 2, y, color);
    }

    /** The text at twice the size, centred on {@code x}; {@code x} and {@code y} are in doubled pixels. */
    protected void centeredDouble(Component text, int x, int y, int color) {
        //#if <=1.21.1
        graphics.pose().pushPose();
        graphics.pose().scale(2, 2, 1);
        centered(text, x, y, color);
        graphics.pose().popPose();
        //#else
        graphics.pose().pushMatrix();
        graphics.pose().scale(2, 2);
        centered(text, x, y, color);
        graphics.pose().popMatrix();
        //#endif
    }

    /**
     * {@link #centered}, a hundredth of a pixel down and right. At GUI scale 1 a Unifont glyph is drawn at half its size,
     * so every pixel centre falls between two of its texels. The nudge always takes the first, which keeps the shape of
     * the undo arrow; without it only a dot is left.
     */
    protected void centeredNudged(Component text, int x, int y, int color) {
        //#if <=1.21.1
        graphics.pose().pushPose();
        graphics.pose().translate(0.01F, 0.01F, 0);
        centered(text, x, y, color);
        graphics.pose().popPose();
        //#else
        graphics.pose().pushMatrix();
        graphics.pose().translate(0.01F, 0.01F);
        centered(text, x, y, color);
        graphics.pose().popMatrix();
        //#endif
    }

    protected void renderWidget(AbstractWidget widget, int atX, int atY) {
        //#if <=1.21.1
        widget.render(graphics, atX, atY, partial);
        //#elif <=26.3
        widget.extractRenderState(graphics, atX, atY, partial);
        //#else
        widget.extractRenderState(graphics);
        //#endif
    }

    protected void tooltip(List<FormattedCharSequence> lines) {
        //#if <=1.21.1
        graphics.renderTooltip(font, lines, mouseX, mouseY);
        //#else
        graphics.setTooltipForNextFrame(font, lines, mouseX, mouseY);
        //#endif
    }
}
