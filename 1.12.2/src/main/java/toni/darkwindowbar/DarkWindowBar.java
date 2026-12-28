package toni.darkwindowbar;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLConstructionEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.Display;

/** Makes the game window's title bar dark on Windows. Client-only. */
@Mod(modid = DarkWindowBar.MOD_ID, useMetadata = true, clientSideOnly = true, acceptableRemoteVersions = "*")
public final class DarkWindowBar {
    public static final String MOD_ID = "darkwindowbar";
    public static final Logger LOG = LogManager.getLogger("Dark Window Bar");

    private boolean fullscreen;

    /** The first thing a mod gets to do. The window is open by now, with Forge's loading bar in it. */
    @Mod.EventHandler
    public void construct(FMLConstructionEvent event) {
        fullscreen = Display.isFullscreen();
        DarkTitleBar.applyToOwnWindows();
        MinecraftForge.EVENT_BUS.register(this);
    }

    /** Going to fullscreen or back (F11) makes a new window. */
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Display.isFullscreen() == fullscreen) return;

        fullscreen = Display.isFullscreen();
        DarkTitleBar.applyToOwnWindows();
    }
}
