package ru.kelcu.clovrer.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import ru.kelcu.clovrer.client.utils.TracksWaypoints;
import ru.kelcu.clovrer.common.components.UserWaypoint;
import ru.kelcu.clovrer.common.packets.WaypointPayload;
import ru.kelcuprum.alinlib.CommonUtils;
import ru.kelcuprum.alinlib.api.KeyMappingHelper;
import ru.kelcuprum.alinlib.api.events.client.ClientTickEvents;
import ru.kelcuprum.alinlib.api.events.client.GuiRenderEvents;
import ru.kelcuprum.alinlib.config.Config;
import ru.kelcuprum.alinlib.gui.GuiUtils;

import java.util.ArrayList;
import java.util.List;

public class ClientClovrerBuild implements ClientModInitializer {
    public static boolean isRandomizeBlocks = false;
    public static ArrayList<Integer> blockedSlot = new ArrayList<>();
    public static ArrayList<UserWaypoint> waypoints = new ArrayList<>();
    public static Config config = new Config("./config/clovrer.client.json");
    @Override
    public void onInitializeClient() {
        // -=-=-=- Events
        ClientPlayNetworking.registerGlobalReceiver(WaypointPayload.TYPE, (payload, context) -> {
            waypoints.add(UserWaypoint.of(payload.pos()));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((c, m) -> {
            waypoints.clear();
            TracksWaypoints.resetWaypoints();
        });
        // -=-=-=- Key binds
        KeyMapping randomKey = KeyMappingHelper.register(CommonUtils.getKeyMapping(
                "clovrer.key.random",
                GLFW.GLFW_KEY_UNKNOWN, // The keycode of the key
                "clovrer.name"
        ));
        KeyMapping blockRandomKey = KeyMappingHelper.register(CommonUtils.getKeyMapping(
                "clovrer.key.block_random",
                GLFW.GLFW_KEY_UNKNOWN, // The keycode of the key
                "clovrer.name"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            assert client.player != null;
            TracksWaypoints.updateWaypoints(client.player);

            while (randomKey.consumeClick()) {
                isRandomizeBlocks = !isRandomizeBlocks;
            }
            while (blockRandomKey.consumeClick()){
                if(isRandomizeBlocks) {
                    int slot = client.player.getInventory().getSelectedSlot();
                    if (blockedSlot.contains(slot)) blockedSlot.remove((Object) slot);
                    else blockedSlot.add(slot);
                }
            }
        });

        ClientTickEvents.START_CLIENT_TICK.register((m) -> {
            if(m.player != null){
                List<UserWaypoint> remove = new ArrayList<>();
                for(UserWaypoint blockPos : waypoints){
                    if(!blockPos.removable) continue;
                    if(playerInArea(m.player.position(), blockPos.pos.offset(-5, -5, -5), blockPos.pos.offset(5, 5, 5))){
                        remove.add(blockPos);
                    }
                    sendCuboidParticles(blockPos.pos, blockPos.pos, 0xFFFF00FF);
                }
                waypoints.removeAll(remove);
            }
        });

        GuiRenderEvents.RENDER.register((guiGraphics, f) -> {
            if(isRandomizeBlocks){
                int iconSize = 10;
                int xxx = (guiGraphics.guiWidth() / 2) - (iconSize/2);
                int yyy = (guiGraphics.guiHeight() / 2) + 15;
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, GuiUtils.getResourceLocation("clovrer", "textures/icons/random.png"), xxx, yyy, 0, 0, iconSize, iconSize, iconSize, iconSize, 0x7EFFFFFF);
            }
        });
    }
    public static boolean playerInArea(Vec3 playerPos, BlockPos pos1, BlockPos pos2){
        return ((pos1.getX() <= playerPos.x && playerPos.x <= pos2.getX()+1) &&
                (pos1.getY() <= playerPos.y && playerPos.y <= pos2.getY()+1) &&
                (pos1.getZ() <= playerPos.z && playerPos.z <= pos2.getZ()+1));
    }
    public static void randomizeHotbarSlot(LocalPlayer player) {
        if(!isRandomizeBlocks) return;
        if(blockedSlot.contains(player.getInventory().getSelectedSlot())) return;
        ArrayList<Integer> slots = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            if (player.getInventory().getItem(i).getItem() instanceof BlockItem && !blockedSlot.contains(i)) slots.add(i);
        }
        if (slots.isEmpty()) return;
        player.getInventory().setSelectedSlot(slots.get((int) (slots.size() * Math.random())));
    }


    public static void sendCuboidParticles(BlockPos pos1, BlockPos pos2, int color){
        double x1 = pos1.getX();
        double x2 = pos2.getX();
        double y1 = pos1.getY();
        double y2 = pos2.getY();
        double z1 = pos1.getZ();
        double z2 = pos2.getZ();
        if(x2 < x1) { x1 = pos2.getX(); x2 = pos1.getX(); }
        if(y2 < y1) { y1 = pos2.getY(); y2 = pos1.getY(); }
        if(z2 < z1) { z1 = pos2.getZ(); z2 = pos1.getZ(); }
        x2+=1;
        y2+=1;
        z2+=1;
        sendParticle(x1, y1, z1, color);
        sendParticle(x2, y1, z1, color);
        sendParticle(x2, y1, z2, color);
        sendParticle(x1, y1, z2, color);
        for(double x = x1; x<x2; x+=0.5){
            sendParticle(x, y1, z1, color);
            sendParticle(x, y1, z2, color);
            sendParticle(x, y2, z1, color);
            sendParticle(x, y2, z2, color);
        }

        for(double z = z1; z<z2; z+=0.5){
            sendParticle(x1, y1, z, color);
            sendParticle(x2, y1, z, color);
            sendParticle(x1, y2, z, color);
            sendParticle(x2, y2, z, color);
        }

        for(double y = y1; y<y2; y+=0.5){
            sendParticle(x1, y, z1, color);
            sendParticle(x2, y, z2, color);
            sendParticle(x1, y, z2, color);
            sendParticle(x2, y, z1, color);
        }

        sendParticle(x1, y2, z1, color);
        sendParticle(x2, y2, z1, color);
        sendParticle(x2, y2, z2, color);
        sendParticle(x1, y2, z2, color);
    }
    public static void sendParticle(double x, double y, double z, int color){
        Minecraft.getInstance().level.addParticle(new DustParticleOptions(color, 1.0f), true, true, x, y, z, 0, 0, 0);
    }
}
