package pl.caseclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class MenuScreen extends Screen {
    private static final int PW = 340, PH = 250;
    private int px, py;

    public MenuScreen() { super(Text.literal("CaseClient")); }

    private Text label(String name, boolean on) { return Text.literal(name + ": " + (on ? "§aON" : "§cOFF")); }

    private void toggle(String name, int x, int y, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(label(name, get.getAsBoolean()), b -> {
            set.accept(!get.getAsBoolean());
            b.setMessage(label(name, get.getAsBoolean()));
        }).dimensions(x, y, 100, 20).build());
    }

    @Override
    protected void init() {
        px = (width - PW) / 2;
        py = (height - PH) / 2;
        Config c = Config.I;
        int x0 = px + 12, y0 = py + 148;
        toggle("HUD", x0, y0, () -> c.hud, v -> c.hud = v);
        toggle("FPS", x0 + 106, y0, () -> c.showFps, v -> c.showFps = v);
        toggle("Ping", x0 + 212, y0, () -> c.showPing, v -> c.showPing = v);
        toggle("Serwer", x0, y0 + 24, () -> c.showServer, v -> c.showServer = v);
        toggle("XYZ", x0 + 106, y0 + 24, () -> c.showCoords, v -> c.showCoords = v);
        toggle("Makro", x0 + 212, y0 + 24, () -> c.showMacro, v -> c.showMacro = v);
    }

    private int cardX(int i) { return px + 12 + (i % 3) * 106; }
    private int cardY(int i) { return py + 44 + (i / 3) * 34; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        renderBackground(ctx);
        int accent = Config.accent();
        ctx.fill(px, py, px + PW, py + PH, 0xF2080808);
        ctx.fill(px, py, px + PW, py + 2, accent);
        // logo: czarne tło, fioletowe C
        ctx.fill(px + 12, py + 10, px + 32, py + 30, 0xFF000000);
        ctx.drawBorder(px + 12, py + 10, 20, 20, 0xFF9B59F5);
        ctx.drawText(textRenderer, "C", px + 20, py + 16, 0xFF9B59F5, false);
        ctx.drawText(textRenderer, "CaseClient", px + 38, py + 14, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "Motyw (akcent + kolor panelu)", px + 12, py + 34, 0xFFAAAAAA, false);

        for (int i = 0; i < Config.THEME_NAMES.length; i++) {
            int x = cardX(i), y = cardY(i), col = Config.THEME_COLORS[i];
            boolean active = Config.I.theme == i;
            boolean hover = mx >= x && mx < x + 100 && my >= y && my < y + 28;
            ctx.fill(x, y, x + 100, y + 28, hover ? 0xFF1C1C1C : 0xFF121212);
            if (active) ctx.drawBorder(x, y, 100, 28, col);
            ctx.fill(x + 5, y + 5, x + 23, y + 23, col);
            ctx.drawText(textRenderer, Config.THEME_NAMES[i], x + 29, y + 6, 0xFFFFFFFF, false);
            ctx.drawText(textRenderer, active ? "Aktywny" : "Kliknij", x + 29, y + 16, active ? col : 0xFF777777, false);
        }

        ctx.drawText(textRenderer, "/CaseClient nagraj|zacznij|stop <klawisz>", px + 12, py + 202, 0xFF888888, false);
        ctx.drawText(textRenderer, "/CaseClient start <ilość|infinity>", px + 12, py + 214, 0xFF888888, false);
        ctx.drawText(textRenderer, "Powtórzenia: " + (Config.I.repeat == -1 ? "infinity" : Config.I.repeat + "x"), px + 12, py + 230, accent, false);
        super.render(ctx, mx, my, delta);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < Config.THEME_NAMES.length; i++) {
            int x = cardX(i), y = cardY(i);
            if (mx >= x && mx < x + 100 && my >= y && my < y + 28) { Config.I.theme = i; return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
