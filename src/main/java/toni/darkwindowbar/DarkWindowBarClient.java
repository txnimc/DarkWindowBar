package toni.darkwindowbar;

import toni.darkwindowbar.platform.Platform;
import toni.darkwindowbar.playtest.PlaytestChecks;

/** Client-only setup, called by each loader's client entry after {@link DarkWindowBar#init}. Never runs on a dedicated server. */
public final class DarkWindowBarClient {
    private DarkWindowBarClient() {
    }

    public static void init() {
        // Checks a playtest script can run with `java <name>` (dev/playtest/README.md). Registering is free; they only
        // run during a playtest. Add one for each feature you want checked from inside the game.
        PlaytestChecks.register("mod_loaded", () -> PlaytestChecks.result(Platform.get() != null,
            "platform " + (Platform.get() == null ? "missing" : Platform.get().loader())));
        // what Windows itself reports for the game window, read back after the mod asked for the dark title bar
        PlaytestChecks.register("dark_bar", () -> {
            boolean windows = org.lwjgl.system.Platform.get() == org.lwjgl.system.Platform.WINDOWS;
            boolean dark = DarkTitleBar.isDark(net.minecraft.client.Minecraft.getInstance().getWindow().handle());
            return PlaytestChecks.result(windows ? dark && DarkTitleBar.applied() : !DarkTitleBar.applied(),
                DarkTitleBar.detail() + ", Windows reports " + (dark ? "dark" : "light"));
        });
        DarkWindowBar.LOG.info("{} client ready", DarkWindowBar.NAME);
    }
}
