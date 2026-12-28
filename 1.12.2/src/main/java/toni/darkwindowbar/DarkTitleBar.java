package toni.darkwindowbar;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Asks Windows to draw the game window's title bar dark. Does nothing on other systems; any failure is logged and the
 * game goes on.
 */
public final class DarkTitleBar {
    /** The window class of LWJGL 2. */
    private static final String GAME_WINDOW_CLASS = "LWJGL";

    private DarkTitleBar() {
    }

    /** Every game window of this process that has a title bar. Returns how many are dark now. */
    public static int applyToOwnWindows() {
        if (!isWindows()) return 0;

        int dark = 0;
        try {
            for (Pointer window : ownWindows()) {
                if (isDark(window)) {
                    dark++;
                } else if (set(window, WinApi.Dwm.DWMWA_USE_IMMERSIVE_DARK_MODE) || set(window, WinApi.Dwm.DWMWA_USE_IMMERSIVE_DARK_MODE_OLD)) {
                    dark++;
                    repaintTitleBar(window);
                } else {
                    DarkWindowBar.LOG.warn("Dark Window Bar needs Windows 10 version 1809 or newer");
                }
            }
        } catch (RuntimeException | LinkageError e) {
            DarkWindowBar.LOG.warn("Dark Window Bar could not set the dark title bar", e);
        }
        return dark;
    }

    static boolean isWindows() {
        return System.getProperty("os.name", "").startsWith("Windows");
    }

    private static List<Pointer> ownWindows() {
        int process = WinApi.Kernel32.INSTANCE.GetCurrentProcessId();
        List<Pointer> found = new ArrayList<>();
        WinApi.User32.INSTANCE.EnumWindows((window, data) -> {
            IntByReference owner = new IntByReference();
            WinApi.User32.INSTANCE.GetWindowThreadProcessId(window, owner);
            if (owner.getValue() == process && hasTitleBar(window) && className(window).equals(GAME_WINDOW_CLASS)) found.add(window);
            return true;
        }, null);
        return found;
    }

    private static boolean hasTitleBar(Pointer window) {
        return (WinApi.User32.INSTANCE.GetWindowLongA(window, -16) & 0x00C00000) == 0x00C00000; // GWL_STYLE, WS_CAPTION
    }

    private static String className(Pointer window) {
        byte[] name = new byte[64];
        return WinApi.User32.INSTANCE.GetClassNameA(window, name, name.length) > 0 ? Native.toString(name) : "";
    }

    private static boolean set(Pointer window, int attribute) {
        return WinApi.Dwm.INSTANCE.DwmSetWindowAttribute(window, attribute, new IntByReference(1), 4) == 0;
    }

    private static boolean isDark(Pointer window) {
        for (int attribute : new int[] {WinApi.Dwm.DWMWA_USE_IMMERSIVE_DARK_MODE, WinApi.Dwm.DWMWA_USE_IMMERSIVE_DARK_MODE_OLD}) {
            IntByReference value = new IntByReference(0);
            if (WinApi.Dwm.INSTANCE.DwmGetWindowAttribute(window, attribute, value, 4) == 0 && value.getValue() != 0) return true;
        }
        return false;
    }

    /**
     * Windows 10 only repaints the title bar when the window changes size: nudge a normal window by a pixel and back.
     * A maximized window is left alone (its size must not change).
     */
    private static void repaintTitleBar(Pointer window) {
        if ((WinApi.User32.INSTANCE.GetWindowLongA(window, -16) & 0x01000000) != 0) return; // WS_MAXIMIZE
        WinApi.Rect rect = new WinApi.Rect();
        if (!WinApi.User32.INSTANCE.GetWindowRect(window, rect)) return;
        int width = rect.right - rect.left, height = rect.bottom - rect.top;
        if (width <= 0 || height <= 0) return;
        int flags = 0x0002 | 0x0004 | 0x0010; // SWP_NOMOVE | SWP_NOZORDER | SWP_NOACTIVATE
        WinApi.User32.INSTANCE.SetWindowPos(window, null, 0, 0, width + 1, height, flags);
        WinApi.User32.INSTANCE.SetWindowPos(window, null, 0, 0, width, height, flags);
    }

    /** "2 game windows, 1 dark": what Windows itself reports (for the playtests). */
    public static String report() {
        int dark = 0;
        List<Pointer> windows = ownWindows();
        for (Pointer window : windows) if (isDark(window)) dark++;
        return windows.size() + " game window(s), " + dark + " dark";
    }
}
