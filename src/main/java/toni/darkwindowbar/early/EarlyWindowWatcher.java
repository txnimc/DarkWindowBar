package toni.darkwindowbar.early;

//? if neoforge && >=26.1 {
/*import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforgespi.earlywindow.GraphicsBootstrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/^*
 * NeoForge 26.1+ only, and only in the release jar's outer shell (mod.gradle.kts): NeoForge runs graphics bootstrappers
 * just before it opens its early loading screen window, long before any mod loads. This one starts a short-lived
 * thread that waits for that window and makes its title bar dark the moment it exists, so it is dark from the first
 * frame. The real mod (nested in the shell) takes over once the game runs.
 *
 * Loaded by NeoForge's early service class loader, apart from the mod: it uses nothing of the mod's own classes.
 ^/
public final class EarlyWindowWatcher implements GraphicsBootstrapper {
    private static final Logger LOG = LoggerFactory.getLogger("Dark Window Bar");
    /^* GLFW's window class (26.1, 26.2) and SDL's (26.3 and newer). ^/
    private static final List<String> GAME_WINDOW_CLASSES = List.of("GLFW30", "SDL_app");
    private static final long GIVE_UP_AFTER_MS = 60_000L;

    @Override
    public String name() {
        return "darkwindowbar";
    }

    @Override
    public void bootstrap(String[] arguments) {
        if (!System.getProperty("os.name", "").startsWith("Windows")) return;
        Thread thread = new Thread(EarlyWindowWatcher::watch, "Dark Window Bar early window");
        thread.setDaemon(true);
        thread.start();
    }

    private static void watch() {
        try {
            long end = System.currentTimeMillis() + GIVE_UP_AFTER_MS;
            while (System.currentTimeMillis() < end) {
                for (WinDef.HWND hwnd : gameWindows()) {
                    if (!isDark(hwnd)) makeDark(hwnd);
                    return; // the early window is the game's window from here on: one is all there is
                }
                Thread.sleep(2L);
            }
        } catch (InterruptedException ignored) {
        } catch (RuntimeException | LinkageError e) {
            LOG.warn("Dark Window Bar could not set the dark title bar on the loading screen", e);
        }
    }

    private static List<WinDef.HWND> gameWindows() {
        int process = Kernel32.INSTANCE.GetCurrentProcessId();
        List<WinDef.HWND> found = new ArrayList<>();
        User32.INSTANCE.EnumWindows((hwnd, data) -> {
            IntByReference owner = new IntByReference();
            User32.INSTANCE.GetWindowThreadProcessId(hwnd, owner);
            if (owner.getValue() == process && (User32.INSTANCE.GetWindowLong(hwnd, -16) & 0x00C00000) == 0x00C00000) {
                char[] name = new char[64];
                int length = User32.INSTANCE.GetClassName(hwnd, name, name.length);
                if (GAME_WINDOW_CLASSES.contains(new String(name, 0, Math.max(length, 0)))) found.add(hwnd);
            }
            return true;
        }, null);
        return found;
    }

    private static void makeDark(WinDef.HWND hwnd) {
        if (!set(hwnd, 20) && !set(hwnd, 19)) {
            LOG.warn("Dark Window Bar needs Windows 10 version 1809 or newer");
            return;
        }
        LOG.info("Dark Window Bar set the dark title bar on the loading screen");
        // Windows 10 repaints the title bar only on a size change: nudge a shown, normal window a pixel and back
        if (!User32.INSTANCE.IsWindowVisible(hwnd)) return;
        int style = User32.INSTANCE.GetWindowLong(hwnd, -16);
        if ((style & 0x01000000) != 0) return; // maximized
        WinDef.RECT rect = new WinDef.RECT();
        if (!User32.INSTANCE.GetWindowRect(hwnd, rect)) return;
        int width = rect.right - rect.left;
        int height = rect.bottom - rect.top;
        if (width <= 0 || height <= 0) return;
        int flags = 0x0002 | 0x0004 | 0x0010; // SWP_NOMOVE | SWP_NOZORDER | SWP_NOACTIVATE
        User32.INSTANCE.SetWindowPos(hwnd, null, 0, 0, width + 1, height, flags);
        User32.INSTANCE.SetWindowPos(hwnd, null, 0, 0, width, height, flags);
    }

    private static boolean set(WinDef.HWND hwnd, int attribute) {
        Memory value = new Memory(4);
        value.setInt(0L, 1);
        return Dwm.INSTANCE.DwmSetWindowAttribute(hwnd, new WinDef.DWORD(attribute), new WinDef.LPVOID(value),
            new WinDef.DWORD(4L)).intValue() == 0;
    }

    private static boolean isDark(WinDef.HWND hwnd) {
        for (int attribute : new int[] {20, 19}) {
            Memory value = new Memory(4);
            value.setInt(0L, 0);
            int result = Dwm.INSTANCE.DwmGetWindowAttribute(hwnd, new WinDef.DWORD(attribute), new WinDef.LPVOID(value),
                new WinDef.DWORD(4L)).intValue();
            if (result == 0 && value.getInt(0L) != 0) return true;
        }
        return false;
    }

    /^* dwmapi.dll: a copy of the mod's DwmApi, since this class must not use the mod's classes. ^/
    private interface Dwm extends StdCallLibrary {
        Dwm INSTANCE = Native.load("dwmapi", Dwm.class, W32APIOptions.DEFAULT_OPTIONS);

        WinNT.HRESULT DwmSetWindowAttribute(WinDef.HWND window, WinDef.DWORD attribute, WinDef.LPVOID value, WinDef.DWORD size);

        WinNT.HRESULT DwmGetWindowAttribute(WinDef.HWND window, WinDef.DWORD attribute, WinDef.LPVOID value, WinDef.DWORD size);
    }
}
*///?}
