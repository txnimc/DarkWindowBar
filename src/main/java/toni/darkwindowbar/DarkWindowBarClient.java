package toni.darkwindowbar;

import toni.darkwindowbar.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link DarkWindowBar#init}. Never runs on a dedicated server. */
public final class DarkWindowBarClient {
    private DarkWindowBarClient() {
    }

    public static void init() {
        DarkWindowBar.LOG.info("{} client ready", DarkWindowBar.NAME);
    }
}
