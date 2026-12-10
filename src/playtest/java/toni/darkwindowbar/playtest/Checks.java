package toni.darkwindowbar.playtest;

import toni.darkwindowbar.*;
import toni.darkwindowbar.platform.Platform;
import ol1v3.comparator.api.CheckSet;

/** Dark Window Bar's playtest checks (`java <name>` in dev/playtest scripts). Only part of dev runs, never of the release jar. */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        // what Windows itself reports for the game window, read back after the mod asked for the dark title bar
        ol1v3.comparator.api.Checks.register("dark_bar", () -> {
            boolean windows = org.lwjgl.system.Platform.get() == org.lwjgl.system.Platform.WINDOWS;
            boolean dark = DarkTitleBar.isDark(net.minecraft.client.Minecraft.getInstance().getWindow().handle());
            return ol1v3.comparator.api.Checks.result(windows ? dark && DarkTitleBar.applied() : !DarkTitleBar.applied(),
                DarkTitleBar.detail() + ", Windows reports " + (dark ? "dark" : "light"));
        });
        // the search the early loading screen path uses (GLFW / SDL window class, this process) finds the game window
        ol1v3.comparator.api.Checks.register("finds_window", () -> {
            int found = DarkTitleBar.ownGameWindows();
            return ol1v3.comparator.api.Checks.result(found >= 1, found + " game window(s) of this process found");
        });
    }
}
