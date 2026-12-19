package pl.caseclient;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class CaseClient implements ClientModInitializer {
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        Config.load();
        Macro.loadFrames();

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.caseclient.menu",
                InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.caseclient"));

        HudRenderCallback.EVENT.register(Hud::render);

        ClientTickEvents.START_CLIENT_TICK.register(Macro::startTick);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            Macro.endTick(mc);
            while (menuKey.wasPressed()) mc.setScreen(new MenuScreen());
            if (Macro.pendingMenu && mc.currentScreen == null) { Macro.pendingMenu = false; mc.setScreen(new MenuScreen()); }
        });

        ClientCommandRegistrationCallback.EVENT.register((d, reg) -> {
            register(d, "CaseClient");
            register(d, "caseclient");
        });
    }

    private static void reply(CommandContext<FabricClientCommandSource> c, String s) {
        c.getSource().sendFeedback(Text.literal("§5[CaseClient]§r " + s));
    }

    private static int bind(CommandContext<FabricClientCommandSource> c, String what) {
        String name = StringArgumentType.getString(c, "bind");
        int code = Macro.parseKey(name);
        if (code <= 0) { reply(c, "§cNieznany klawisz: " + name + " (np. r, g, f6, left_shift)"); return 0; }
        switch (what) {
            case "nagraj" -> Config.I.recordKey = code;
            case "zacznij" -> Config.I.playKey = code;
            default -> Config.I.stopKey = code;
        }
        Config.save();
        reply(c, "§aUstawiono bind §f" + what + " §a= §f" + name.toUpperCase());
        return 1;
    }

    private static int start(CommandContext<FabricClientCommandSource> c, int count) {
        if (count == 0) { reply(c, "§cPodaj liczbę (np. 10, 1/10) lub infinity."); return 0; }
        Macro.startPlay(MinecraftClient.getInstance(), count);
        return 1;
    }

    private static void register(CommandDispatcher<FabricClientCommandSource> d, String name) {
        d.register(literal(name)
                .then(literal("nagraj")
                        .executes(c -> { Macro.toggleRecord(MinecraftClient.getInstance()); return 1; })
                        .then(argument("bind", StringArgumentType.word()).executes(c -> bind(c, "nagraj"))))
                .then(literal("zacznij")
                        .then(argument("bind", StringArgumentType.word()).executes(c -> bind(c, "zacznij"))))
                .then(literal("stop")
                        .executes(c -> { Macro.stopAll(MinecraftClient.getInstance()); return 1; })
                        .then(argument("bind", StringArgumentType.word()).executes(c -> bind(c, "stop"))))
                .then(literal("start")
                        .executes(c -> start(c, Config.I.repeat))
                        .then(argument("ilosc", StringArgumentType.word())
                                .executes(c -> start(c, Macro.parseCount(StringArgumentType.getString(c, "ilosc"))))))
                .then(literal("powtorz")
                        .then(argument("ilosc", StringArgumentType.word()).executes(c -> {
                            int n = Macro.parseCount(StringArgumentType.getString(c, "ilosc"));
                            if (n == 0) { reply(c, "§cPodaj liczbę lub infinity."); return 0; }
                            Config.I.repeat = n; Config.save();
                            reply(c, "§aPowtórzenia: §f" + (n == -1 ? "infinity" : n + "x"));
                            return 1;
                        })))
                .then(literal("menu").executes(c -> { Macro.pendingMenu = true; return 1; }))
                .executes(c -> { Macro.pendingMenu = true; return 1; }));
    }
}
