package com.toasterborst.saddlechairs.neoforge;

import com.toasterborst.saddlechairs.SaddleChairsConstants;
import com.toasterborst.saddlechairs.chair.ChairManager;
import com.toasterborst.saddlechairs.config.SaddleChairsConfig;
import com.toasterborst.saddlechairs.handler.ChairInteractionHandler;
import com.toasterborst.saddlechairs.pack.ResourcePackServer;
import com.toasterborst.saddlechairs.util.SaddleDisplayUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.nio.file.Path;
import java.util.Optional;

@Mod(SaddleChairsConstants.MOD_ID)
public class SaddleChairsNeoForge {

    private final ResourcePackServer packServer = new ResourcePackServer();
    private SaddleChairsConfig config;

    public SaddleChairsNeoForge() {
        SaddleChairsConstants.LOGGER.info("SaddleChairs initializing (NeoForge)...");
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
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
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        ChairManager.shutdown();
        packServer.stop();
    }

    @SubscribeEvent
    public void onServerTick(ServerTickEvent.Post event) {
        ChairManager manager = ChairManager.instanceOrNull();
        if (manager != null) {
            manager.tickActiveSeats(event.getServer());
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!packServer.isRunning()) return;
        if (!(event.getEntity() instanceof ServerPlayer serverPlayer)) return;

        MinecraftServer server = serverPlayer.level().getServer();
        if (server == null) return;

        String serverIp = server.getLocalIp();
        String url = packServer.getUrl(serverIp);

        ClientboundResourcePackPushPacket packet = new ClientboundResourcePackPushPacket(
                packServer.getPackUuid(),
                url,
                packServer.getHash(),
                true,
                Optional.of(Component.literal("SaddleChairs requires a small visual pack (~2KB)"))
        );
        serverPlayer.connection.send(packet);
    }

    @SubscribeEvent
    public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        InteractionResult result = ChairInteractionHandler.onUseBlock(
                event.getEntity(),
                event.getLevel(),
                event.getHand(),
                event.getHitVec()
        );
        if (result != InteractionResult.PASS) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof net.minecraft.world.level.Level level) {
            ChairInteractionHandler.onBlockBreak(
                    level,
                    event.getPlayer(),
                    event.getPos(),
                    event.getState(),
                    null
            );
        }
    }
}
