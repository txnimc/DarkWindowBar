package toni.darkwindowbar.platform.fabric;

//? fabric {
import toni.darkwindowbar.DarkWindowBarClient;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DarkWindowBarClient.init();
    }
}
//?}
