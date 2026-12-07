package toni.darkwindowbar;

import com.sun.jna.Memory;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.User32;
import org.lwjgl.system.Platform;

/**
 * Asks Windows to draw the game window's title bar dark. Client only, called once when the window exists
 * (mixin/client/WindowCreateMixin). Does nothing on other systems; any failure is logged and the game goes on.
 */
public final class DarkTitleBar {
    /** null until tried; then whether Windows accepted the request (for the log and the playtests). */
    private static volatile Boolean applied;
    private static volatile String detail = "not tried";

    private DarkTitleBar() {
    }

    public static void apply(long window) {
        if (Platform.get() != Platform.WINDOWS) {
            applied = false;
            detail = "not Windows";
            DarkWindowBar.LOG.info("Dark Window Bar only does something on Windows");
            return;
        }
        try {
            WinDef.HWND hwnd = hwnd(window);
            boolean ok = set(hwnd, DwmApi.DWMWA_USE_IMMERSIVE_DARK_MODE) || set(hwnd, DwmApi.DWMWA_USE_IMMERSIVE_DARK_MODE_OLD);
            applied = ok;
            detail = ok ? "dark title bar set" : "Windows refused: needs Windows 10 version 1809 or newer";
            if (!ok) {
                DarkWindowBar.LOG.warn("Dark Window Bar needs Windows 10 version 1809 or newer");
                return;
            }
            repaintTitleBar(hwnd);
        } catch (RuntimeException | LinkageError e) {
            applied = false;
            detail = "failed: " + e;
            DarkWindowBar.LOG.warn("Dark Window Bar could not set the dark title bar", e);
        }
    }

    /** The game's window handle (SDL since 26.3, GLFW before) to the Windows one. */
    private static WinDef.HWND hwnd(long window) {
        //? if >=26.3 {
        long hwnd = org.lwjgl.sdl.SDLProperties.SDL_GetPointerProperty(org.lwjgl.sdl.SDLVideo.SDL_GetWindowProperties(window),
            org.lwjgl.sdl.SDLVideo.SDL_PROP_WINDOW_WIN32_HWND_POINTER, 0L);
        //?} else {
        /*long hwnd = org.lwjgl.glfw.GLFWNativeWin32.glfwGetWin32Window(window);
        *///?}
        if (hwnd == 0L) throw new IllegalStateException("the game window has no Windows handle");
        return new WinDef.HWND(Pointer.createConstant(hwnd));
    }

    private static boolean set(WinDef.HWND hwnd, int attribute) {
        Memory value = new Memory(4);
        value.setInt(0L, 1);
        return DwmApi.INSTANCE.DwmSetWindowAttribute(hwnd, new WinDef.DWORD(attribute), new WinDef.LPVOID(value),
            new WinDef.DWORD(4L)).intValue() == 0;
    }

    /**
     * Windows 10 only repaints the title bar when the window changes size: nudge a normal window by a pixel and back.
     * Fullscreen, borderless and maximized windows are left alone (no title bar, or a size that must not change).
     */
    private static void repaintTitleBar(WinDef.HWND hwnd) {
        int style = User32.INSTANCE.GetWindowLong(hwnd, -16); // GWL_STYLE
        boolean caption = (style & 0x00C00000) == 0x00C00000; // WS_CAPTION
        boolean maximized = (style & 0x01000000) != 0; // WS_MAXIMIZE
        if (!caption || maximized) return;
        WinDef.RECT rect = new WinDef.RECT();
        if (!User32.INSTANCE.GetWindowRect(hwnd, rect)) return;
        int width = rect.right - rect.left;
        int height = rect.bottom - rect.top;
        if (width <= 0 || height <= 0) return;
        int flags = 0x0002 | 0x0004 | 0x0010; // SWP_NOMOVE | SWP_NOZORDER | SWP_NOACTIVATE
        User32.INSTANCE.SetWindowPos(hwnd, null, 0, 0, width + 1, height, flags);
        User32.INSTANCE.SetWindowPos(hwnd, null, 0, 0, width, height, flags);
    }

    /** What Windows reports for the window now: true when its title bar is in dark mode. */
    public static boolean isDark(long window) {
        if (Platform.get() != Platform.WINDOWS) return false;
        WinDef.HWND hwnd = hwnd(window);
        for (int attribute : new int[] {DwmApi.DWMWA_USE_IMMERSIVE_DARK_MODE, DwmApi.DWMWA_USE_IMMERSIVE_DARK_MODE_OLD}) {
            Memory value = new Memory(4);
            value.setInt(0L, 0);
            int result = DwmApi.INSTANCE.DwmGetWindowAttribute(hwnd, new WinDef.DWORD(attribute), new WinDef.LPVOID(value),
                new WinDef.DWORD(4L)).intValue();
            if (result == 0 && value.getInt(0L) != 0) return true;
        }
        return false;
    }

    public static String detail() {
        return detail;
    }

    public static boolean applied() {
        return Boolean.TRUE.equals(applied);
    }
}
