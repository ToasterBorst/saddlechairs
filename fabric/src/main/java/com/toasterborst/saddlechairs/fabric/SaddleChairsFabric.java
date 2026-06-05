package com.toasterborst.saddlechairs.fabric;

import com.toasterborst.saddlechairs.SaddleChairsConstants;
import com.toasterborst.saddlechairs.chair.ChairManager;
import com.toasterborst.saddlechairs.config.SaddleChairsConfig;
import com.toasterborst.saddlechairs.handler.ChairInteractionHandler;
import com.toasterborst.saddlechairs.pack.ResourcePackServer;
import com.toasterborst.saddlechairs.util.SaddleDisplayUtil;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;

import java.nio.file.Path;
import java.util.Optional;

public class SaddleChairsFabric implements ModInitializer {

    private final ResourcePackServer packServer = new ResourcePackServer();
    private SaddleChairsConfig config;

    @Override
    public void onInitialize() {
        SaddleChairsConstants.LOGGER.info("SaddleChairs initializing (Fabric)...");

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            Path configDir = server.getServerDirectory().resolve("config");
            config = SaddleChairsConfig.load(configDir);

            SaddleDisplayUtil.setUseCustomModel(config.enableResourcePackServer);
            SaddleDisplayUtil.setFallbackItem(config.getFallbackDisplayItem());
            ChairInteractionHandler.setChairItem(config.getChairItem());

            ChairManager.init(server);
            SaddleChairsConstants.LOGGER.info("SaddleChairs loaded {} chairs", ChairManager.instance().getChairCount());

            if (config.enableResourcePackServer) {
                int mcPort = server.getPort();
                int packPort = config.resourcePackPort > 0
                        ? config.resourcePackPort
                        : (mcPort > 0 ? mcPort + 1 : 25566);
                packServer.start(packPort);
            }
        });

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ChairManager.shutdown();
            packServer.stop();
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ChairManager manager = ChairManager.instanceOrNull();
            if (manager != null) {
                manager.tickActiveSeats(server);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (!packServer.isRunning()) return;

            String serverIp = server.getLocalIp();
            String url = packServer.getUrl(serverIp);

            ClientboundResourcePackPushPacket packet = new ClientboundResourcePackPushPacket(
                    packServer.getPackUuid(),
                    url,
                    packServer.getHash(),
                    true,
                    Optional.of(Component.literal("SaddleChairs requires a small visual pack (~2KB)"))
            );
            handler.send(packet);
        });

        UseBlockCallback.EVENT.register(ChairInteractionHandler::onUseBlock);
        PlayerBlockBreakEvents.AFTER.register(ChairInteractionHandler::onBlockBreak);

        SaddleChairsConstants.LOGGER.info("SaddleChairs initialized!");
    }
}
