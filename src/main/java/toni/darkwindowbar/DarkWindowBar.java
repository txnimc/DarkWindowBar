package toni.darkwindowbar;

import toni.darkwindowbar.platform.Platform;
import toni.darkwindowbar.playtest.PlaytestBoot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common entry point. Every loader's entry class (platform/<loader>) calls {@link #init} first, on the client and on
 * a dedicated server. Keep loader-specific code out of here: ask {@link Platform#get()} for what differs.
 */
public final class DarkWindowBar {
    public static final String MOD_ID = "darkwindowbar";
    public static final String NAME = "Dark Window Bar";
    public static final Logger LOG = LoggerFactory.getLogger(NAME);

    private DarkWindowBar() {
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        PlaytestBoot.init();
        LOG.info("{} loaded on {}", NAME, platform.loader());
    }
}
