package toni.darkwindowbar;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import java.util.Arrays;
import java.util.List;

/** The few Windows calls needed, through the JNA that ships with the game. Only loaded on Windows. */
interface WinApi {
    interface Dwm extends StdCallLibrary {
        Dwm INSTANCE = (Dwm) Native.loadLibrary("dwmapi", Dwm.class);

        /** Windows 10 20H1 and newer, Windows 11. */
        int DWMWA_USE_IMMERSIVE_DARK_MODE = 20;
        /** The same attribute on Windows 10 1809 to 1909, where it was not documented yet. */
        int DWMWA_USE_IMMERSIVE_DARK_MODE_OLD = 19;

        int DwmSetWindowAttribute(Pointer window, int attribute, IntByReference value, int size);

        int DwmGetWindowAttribute(Pointer window, int attribute, IntByReference value, int size);
    }

    interface User32 extends StdCallLibrary {
        User32 INSTANCE = (User32) Native.loadLibrary("user32", User32.class);

        interface EnumWindowsCallback extends StdCallCallback {
            boolean callback(Pointer window, Pointer data);
        }

        boolean EnumWindows(EnumWindowsCallback callback, Pointer data);

        int GetWindowThreadProcessId(Pointer window, IntByReference process);

        int GetClassNameA(Pointer window, byte[] name, int length);

        int GetWindowLongA(Pointer window, int index);

        boolean GetWindowRect(Pointer window, Rect rect);

        boolean SetWindowPos(Pointer window, Pointer after, int x, int y, int width, int height, int flags);
    }

    interface Kernel32 extends StdCallLibrary {
        Kernel32 INSTANCE = (Kernel32) Native.loadLibrary("kernel32", Kernel32.class);

        int GetCurrentProcessId();
    }

    class Rect extends Structure {
        public int left, top, right, bottom;

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("left", "top", "right", "bottom");
        }
    }
}
