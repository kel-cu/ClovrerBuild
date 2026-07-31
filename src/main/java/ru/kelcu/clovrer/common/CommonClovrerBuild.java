package ru.kelcu.clovrer.common;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import ru.kelcu.clovrer.common.packets.WaypointPayload;

public class CommonClovrerBuild implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(WaypointPayload.TYPE, WaypointPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(WaypointPayload.TYPE, WaypointPayload.CODEC);

    }
}
