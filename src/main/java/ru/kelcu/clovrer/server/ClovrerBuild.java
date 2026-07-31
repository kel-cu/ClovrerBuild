package ru.kelcu.clovrer.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.OpCommand;
import net.minecraft.server.commands.TeleportCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import ru.kelcu.clovrer.common.packets.WaypointPayload;
import ru.kelcu.clovrer.server.command.ClovrerCommand;
import ru.kelcu.clovrer.utils.TextFormatter;
import ru.kelcuprum.alinlib.config.Config;

import java.util.HashMap;
import java.util.UUID;

import static ru.kelcu.clovrer.utils.TextFormatter.interpolate;

public class ClovrerBuild implements DedicatedServerModInitializer {
    public static MinecraftServer server;
    public static Config config = new Config("./config/clovrer.server.json");
    @Override
    public void onInitializeServer() {
        ServerTickEvents.START_SERVER_TICK.register(TextFormatter::onTick);
        ServerLifecycleEvents.SERVER_STARTING.register((s) -> {
            server = s;
        });
        ServerPlayerEvents.JOIN.register((p) -> {
            JsonArray j = config.getJsonArray("waypoints").getAsJsonArray();
            for(JsonElement je : j){
                JsonObject jo = (JsonObject) je;
                ServerPlayNetworking.send(p, new WaypointPayload(jo.toString()));
            }
        });
        ServerTickEvents.START_LEVEL_TICK.register(this::showAttacks);
        ClovrerCommand.buildCommand();
    }
    public static HashMap<UUID, PlayerSizesShow> playerSizesShowHashMap = new HashMap<>();
    public static HashMap<UUID, PlayerCylinders> playerCylindersHashMap = new HashMap<>();
    public record PlayerSizesShow(BlockPos f, BlockPos l){}
    public record PlayerCylinders(BlockPos b, double r, int y1, int y2){}
    public void showAttacks(ServerLevel s){
        if(server == null) return;
        PlayerList players = s.getServer().getPlayerList();
        for(ServerPlayer player : players.getPlayers()){
            if(playerSizesShowHashMap.containsKey(player.getUUID()) && s.getGameTime() % 5 == 0){
                PlayerSizesShow p = playerSizesShowHashMap.get(player.getUUID());
                long t = s.getGameTime() % 200;
                float pr = t <= 100 ? t/100.0f : 1f - ((t-100)/100.0f);
                ClovrerCommand.sendCuboidParticles(p.f, p.l, interpolate(0xFFFFFFFF, 0xFF00FF00, pr), player);
            }
            if(playerCylindersHashMap.containsKey(player.getUUID())){
                PlayerCylinders p = playerCylindersHashMap.get(player.getUUID());
                long t = s.getGameTime() % 200;
                float pr = t <= 100 ? t/100.0f : 1f - ((t-100)/100.0f);
                for(double y = p.y1; y <= p.y2; y+=1){
                    if(s.getGameTime() % 5 != 0) ClovrerCommand.particleCircle(player, p.b.getX()+0.5, y, p.b.getZ()+0.5, p.r, interpolate(0xFFFFFFFF, 0xFF00FF00, pr));
                }
                ClovrerCommand.particleCircleTimed(player, p.b.getX()+0.5, p.y1(), p.b.getZ()+0.5, p.r, interpolate(0xFFFFFFFF, 0xFF00FF00, pr));
                ClovrerCommand.sendParticle(p.b.getX()+0.5, p.y1(), p.b.getZ()+0.5, 0xFFFFFFFF, player);
                ClovrerCommand.sendParticle(p.b.getX()+0.5, p.y2(), p.b.getZ()+0.5, 0xFF00FF00, player);
                ClovrerCommand.particleCircleTimed(player, p.b.getX()+0.5, p.y2(), p.b.getZ()+0.5, p.r, interpolate(0xFFFFFFFF, 0xFF00FF00, pr));
            }
        }
    }

    public static String[] getWaypointsName(){
        JsonArray ja = config.getJsonArray("waypoints", new JsonArray());
        String[] names = new String[ja.size()];
        int i = 0;
        for(JsonElement je : ja){
            JsonObject j = (JsonObject) je;
            names[i] = j.get("name").getAsString();
            i++;
        }
        return names;
    }

}
