package ol1v3.antique.playtest;

import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.Display;
import toni.darkwindowbar.DarkTitleBar;

/**
 * What Windows reports for the game window, also after going to fullscreen and back. The bar itself is not in
 * the game's screenshots: look at it by hand (runClient).
 */
final class ModTest {
    static void client(Playtest t) {
        t.modLoaded("darkwindowbar");
        dark(t, "title bar is dark");
        t.step("fullscreen", () -> toggle(true)).pause(40);
        t.step("back to a window", () -> toggle(false)).pause(40);
        dark(t, "title bar is dark after fullscreen");
    }

    private static String toggle(boolean fullscreen) {
        Minecraft.getMinecraft().toggleFullscreen();
        Playtest.same(fullscreen, Display.isFullscreen(), "fullscreen");
        return null;
    }

    private static void dark(Playtest t, String name) {
        t.step(name, () -> {
            Playtest.same("1 game window(s), 1 dark", DarkTitleBar.report(), "Windows reports");
            return DarkTitleBar.report();
        });
    }
}
