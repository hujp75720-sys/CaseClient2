package pl.caseclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.List;

public class Hud {
    private static long lastTime = System.nanoTime();
    private static int frames = 0, fps = 0;

    public static void render(DrawContext ctx, float tickDelta) {
        frames++;
        long now = System.nanoTime();
        if (now - lastTime >= 1_000_000_000L) { fps = frames; frames = 0; lastTime = now; }

        Config c = Config.I;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!c.hud || mc.player == null || mc.options.hudHidden) return;

        List<String> lines = new ArrayList<>();
        if (c.showFps) lines.add("FPS: " + fps);
        if (c.showPing) {
            PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            lines.add("Ping: " + (e == null ? "-" : e.getLatency() + " ms"));
        }
        if (c.showServer) {
            String ip = mc.isInSingleplayer() ? "Singleplayer" : (mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address : "?");
            lines.add("Serwer: " + ip);
        }
        if (c.showCoords) {
            lines.add(String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        }
        if (c.showMacro) {
            if (Macro.recording) lines.add("§cREC §f" + Macro.frames.size() + " ticków");
            else if (Macro.playing) lines.add("§aMakro §f" + (Macro.done + 1) + "/" + (c.repeat == -1 ? "∞" : c.repeat));
        }
        if (lines.isEmpty()) return;

        int accent = Config.accent();
        var tr = mc.textRenderer;
        int w = tr.getWidth("CaseClient");
        for (String s : lines) w = Math.max(w, tr.getWidth(s));
        int x = 4, y = 4, h = 12 + lines.size() * 10 + 4;

        ctx.fill(x, y, x + w + 12, y + h, 0xC0000000);
        ctx.fill(x, y, x + 2, y + h, accent);
        ctx.drawTextWithShadow(tr, "CaseClient", x + 7, y + 4, accent);
        int ty = y + 16;
        for (String s : lines) { ctx.drawTextWithShadow(tr, s, x + 7, ty, 0xFFFFFFFF); ty += 10; }
    }
}
