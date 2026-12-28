package toni.darkwindowbar;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.win32.W32APIOptions;

/** The two calls needed from Windows' dwmapi.dll (JNA ships with the game). Only loaded on Windows. */
public interface DwmApi extends StdCallLibrary {
    //? if >=1.17 {
    DwmApi INSTANCE = Native.load("dwmapi", DwmApi.class, W32APIOptions.DEFAULT_OPTIONS);
    //?} else {
    /*// JNA 4.4 (with JNA platform 3.4) on 1.16.5
    DwmApi INSTANCE = Native.loadLibrary("dwmapi", DwmApi.class, W32APIOptions.DEFAULT_OPTIONS);
    *///?}

    /** Windows 10 20H1 and newer, Windows 11. */
    int DWMWA_USE_IMMERSIVE_DARK_MODE = 20;
    /** The same attribute on Windows 10 1809 to 1909, where it was not documented yet. */
    int DWMWA_USE_IMMERSIVE_DARK_MODE_OLD = 19;

    WinNT.HRESULT DwmSetWindowAttribute(WinDef.HWND window, WinDef.DWORD attribute, Pointer value, WinDef.DWORD size);

    WinNT.HRESULT DwmGetWindowAttribute(WinDef.HWND window, WinDef.DWORD attribute, Pointer value, WinDef.DWORD size);
}
