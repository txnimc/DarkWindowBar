package toni.darkwindowbar;

//? if <1.17 {
/*import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/^* User32's GetWindowRect with plain memory: 1.16.5 ships JNA 4.4 with JNA platform 3.4, whose RECT doesn't work together. ^/
public interface WindowRectApi extends StdCallLibrary {
    WindowRectApi INSTANCE = Native.loadLibrary("user32", WindowRectApi.class, W32APIOptions.DEFAULT_OPTIONS);

    /^* Writes left, top, right and bottom (four ints). ^/
    boolean GetWindowRect(WinDef.HWND window, Pointer rect);
}
*///?}
