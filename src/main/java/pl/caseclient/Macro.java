package pl.caseclient;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Nagrywanie i odtwarzanie ruchów gracza (WASD, skok, kucanie, sprint, LPM, PPM, rozglądanie, hotbar). */
public class Macro {
    public static class Frame {
        public boolean f, b, l, r, j, s, sp, atk, use;
        public float yaw, pitch;
        public int slot;
    }

    public static List<Frame> frames = new ArrayList<>();
    public static boolean recording, playing, pendingMenu;
    public static int done = 0;
    private static int idx = 0;
    private static boolean prevAtk, prevUse;
    private static boolean pRec, pPlay, pStop;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("caseclient_macro.json"); }

    public static void loadFrames() {
        try {
            if (Files.exists(file())) {
                List<Frame> l = new Gson().fromJson(Files.readString(file()), new TypeToken<List<Frame>>() {}.getType());
                if (l != null) frames = l;
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private static void saveFrames() {
        try { Files.writeString(file(), new Gson().toJson(frames)); } catch (Exception e) { e.printStackTrace(); }
    }

    public static void msg(MinecraftClient mc, String s) {
        if (mc.player != null) mc.player.sendMessage(Text.literal("§5[CaseClient]§r " + s), false);
    }

    private static boolean down(long w, int key) { return key > 0 && GLFW.glfwGetKey(w, key) == GLFW.GLFW_PRESS; }

    /** Wywoływane na początku ticku: bindy + odtwarzanie. */
    public static void startTick(MinecraftClient mc) {
        if (mc.player == null) { if (playing) stopPlay(mc, false); recording = false; return; }

        if (mc.currentScreen == null) {
            long w = mc.getWindow().getHandle();
            boolean r = down(w, Config.I.recordKey), p = down(w, Config.I.playKey), s = down(w, Config.I.stopKey);
            if (r && !pRec) toggleRecord(mc);
            if (p && !pPlay) startPlay(mc, Config.I.repeat);
            if (s && !pStop) stopAll(mc);
            pRec = r; pPlay = p; pStop = s;
        }

        if (playing) {
            if (frames.isEmpty()) { stopPlay(mc, true); return; }
            apply(mc, frames.get(idx));
            idx++;
            if (idx >= frames.size()) {
                done++;
                idx = 0;
                if (Config.I.repeat != -1 && done >= Config.I.repeat) stopPlay(mc, true);
            }
        }
    }

    /** Wywoływane na końcu ticku: nagrywanie. */
    public static void endTick(MinecraftClient mc) {
        if (!recording || mc.player == null) return;
        GameOptions o = mc.options;
        Frame fr = new Frame();
        fr.f = o.forwardKey.isPressed(); fr.b = o.backKey.isPressed();
        fr.l = o.leftKey.isPressed(); fr.r = o.rightKey.isPressed();
        fr.j = o.jumpKey.isPressed(); fr.s = o.sneakKey.isPressed(); fr.sp = o.sprintKey.isPressed();
        fr.atk = o.attackKey.isPressed(); fr.use = o.useKey.isPressed();
        fr.yaw = mc.player.getYaw(); fr.pitch = mc.player.getPitch();
        fr.slot = mc.player.getInventory().selectedSlot;
        frames.add(fr);
    }

    private static void apply(MinecraftClient mc, Frame fr) {
        GameOptions o = mc.options;
        o.forwardKey.setPressed(fr.f); o.backKey.setPressed(fr.b);
        o.leftKey.setPressed(fr.l); o.rightKey.setPressed(fr.r);
        o.jumpKey.setPressed(fr.j); o.sneakKey.setPressed(fr.s); o.sprintKey.setPressed(fr.sp);
        o.attackKey.setPressed(fr.atk); o.useKey.setPressed(fr.use);
        if (fr.atk && !prevAtk) KeyBinding.onKeyPressed(InputUtil.fromTranslationKey(o.attackKey.getBoundKeyTranslationKey()));
        if (fr.use && !prevUse) KeyBinding.onKeyPressed(InputUtil.fromTranslationKey(o.useKey.getBoundKeyTranslationKey()));
        prevAtk = fr.atk; prevUse = fr.use;
        mc.player.setYaw(fr.yaw); mc.player.setPitch(fr.pitch);
        mc.player.getInventory().selectedSlot = Math.max(0, Math.min(8, fr.slot));
    }

    public static void toggleRecord(MinecraftClient mc) {
        if (playing) stopPlay(mc, false);
        if (!recording) {
            frames = new ArrayList<>();
            recording = true;
            msg(mc, "§cNagrywanie rozpoczęte...");
        } else {
            recording = false;
            saveFrames();
            msg(mc, "§aZapisano nagranie (" + frames.size() + " ticków, ~" + (frames.size() / 20) + " s).");
        }
    }

    public static void startPlay(MinecraftClient mc, int repeat) {
        if (frames.isEmpty()) { msg(mc, "§eBrak nagrania. Użyj /CaseClient nagraj <klawisz>."); return; }
        if (recording) { recording = false; saveFrames(); }
        Config.I.repeat = repeat;
        idx = 0; done = 0; prevAtk = false; prevUse = false;
        playing = true;
        msg(mc, "§aStart makra (" + (repeat == -1 ? "∞" : repeat + "x") + ").");
    }

    public static void stopPlay(MinecraftClient mc, boolean announce) {
        if (!playing) return;
        playing = false;
        GameOptions o = mc.options;
        o.forwardKey.setPressed(false); o.backKey.setPressed(false); o.leftKey.setPressed(false); o.rightKey.setPressed(false);
        o.jumpKey.setPressed(false); o.sneakKey.setPressed(false); o.sprintKey.setPressed(false);
        o.attackKey.setPressed(false); o.useKey.setPressed(false);
        KeyBinding.updatePressedStates();
        if (announce) msg(mc, "§eMakro zatrzymane (wykonano " + done + "x).");
    }

    public static void stopAll(MinecraftClient mc) {
        if (recording) { recording = false; saveFrames(); msg(mc, "§aNagrywanie zatrzymane i zapisane."); }
        stopPlay(mc, true);
    }

    /** "r", "left_shift", "f6"... -> kod GLFW lub -1 */
    public static int parseKey(String name) {
        try {
            String n = name.toLowerCase().replace('_', '.');
            return InputUtil.fromTranslationKey("key.keyboard." + n).getCode();
        } catch (Exception e) { return -1; }
    }

    /** "10", "1/10", "infinity" -> liczba powtórzeń (-1 = nieskończoność) lub 0 gdy błąd */
    public static int parseCount(String s) {
        s = s.toLowerCase();
        if (s.startsWith("inf") || s.equals("nieskonczonosc") || s.equals("∞")) return -1;
        try {
            if (s.contains("/")) s = s.substring(s.indexOf('/') + 1);
            return Math.max(0, Integer.parseInt(s));
        } catch (Exception e) { return 0; }
    }
}
