package ru.kelcu.clovrer.server.command;

import com.google.common.collect.LinkedHashMultimap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.*;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import ru.kelcu.clovrer.common.components.UserWaypoint;
import ru.kelcu.clovrer.common.packets.WaypointPayload;
import ru.kelcu.clovrer.server.ClovrerBuild;
import ru.kelcuprum.alinlib.WebAPI;
import ru.kelcuprum.alinlib.utils.GsonHelper;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import static com.mojang.brigadier.arguments.DoubleArgumentType.getDouble;
import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.StringArgumentType.*;
import static net.minecraft.commands.Commands.*;
import static net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos;
import static net.minecraft.commands.arguments.coordinates.BlockPosArgument.getBlockPos;

public class ClovrerCommand {
    public static void buildCommand(){
        CommandRegistrationCallback.EVENT.register((dispatcher, s1, s2) -> {
            dispatcher.register(literal("clovrer")
                    .then(literal("head").then(argument("name", GameProfileArgument.gameProfile()).executes((c) -> {
                                        if(c.getSource().isPlayer()) {
                                            Collection<NameAndId> gameProfiles = GameProfileArgument.getGameProfiles(c, "name");
                                            for (NameAndId nameAndId : gameProfiles) {
                                                GameProfile gameProfile = getGameProfile(nameAndId);
                                                ItemStack itemStack = Items.PLAYER_HEAD.getDefaultInstance();
                                                itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(gameProfile));
                                                itemStack.set(DataComponents.ITEM_NAME, Component.literal(nameAndId.name()));
                                                c.getSource().getPlayer().addItem(itemStack);
                                            }
                                        }
                                        return 0;
                                    }))
                            .then(literal("camera").then(argument("name", greedyString()).executes((s) -> {
                                if(s.getSource().isPlayer()){
                                    ItemStack itemStack = Items.PLAYER_HEAD.getDefaultInstance();
                                    itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(getCameraGameProfile()));
                                    itemStack.set(DataComponents.CUSTOM_NAME, Component.literal(String.format("camera:%s", getString(s, "name"))));
                                    itemStack.set(DataComponents.ITEM_NAME, Component.literal(String.format("camera:%s", getString(s, "name"))));
                                    s.getSource().getPlayer().addItem(itemStack);
                                    return 0;
                                } else {
                                    s.getSource().sendFailure(Component.literal("Ты не игрок!"));
                                    return 1;
                                }
                            })).executes((s) -> {
                                if(s.getSource().isPlayer()){
                                    ItemStack itemStack = Items.PLAYER_HEAD.getDefaultInstance();
                                    itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(getCameraGameProfile()));
                                    itemStack.set(DataComponents.CUSTOM_NAME, Component.literal("camera"));
                                    itemStack.set(DataComponents.ITEM_NAME, Component.literal("camera"));
                                    s.getSource().getPlayer().addItem(itemStack);
                                    return 0;
                                } else {
                                    s.getSource().sendFailure(Component.literal("Ты не игрок!"));
                                    return 1;
                                }
                            }))
                            .then(literal("monitor").then(argument("name", greedyString()).executes((s) -> {
                                if(s.getSource().isPlayer()){
                                    ItemStack itemStack = Items.PLAYER_HEAD.getDefaultInstance();
                                    itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(getMonitorGameProfile()));
                                    itemStack.set(DataComponents.CUSTOM_NAME, Component.literal(String.format("monitor:%s", getString(s, "name"))));
                                    itemStack.set(DataComponents.ITEM_NAME, Component.literal(String.format("monitor:%s", getString(s, "name"))));
                                    s.getSource().getPlayer().addItem(itemStack);
                                    return 0;
                                } else {
                                    s.getSource().sendFailure(Component.literal("Ты не игрок!"));
                                    return 1;
                                }
                            })).executes((s) -> {
                                if(s.getSource().isPlayer()){
                                    ItemStack itemStack = Items.PLAYER_HEAD.getDefaultInstance();
                                    itemStack.set(DataComponents.PROFILE, ResolvableProfile.createResolved(getMonitorGameProfile()));
                                    itemStack.set(DataComponents.CUSTOM_NAME, Component.literal("monitor"));
                                    itemStack.set(DataComponents.ITEM_NAME, Component.literal("monitor"));
                                    s.getSource().getPlayer().addItem(itemStack);
                                    return 0;
                                } else {
                                    s.getSource().sendFailure(Component.literal("Ты не игрок!"));
                                    return 1;
                                }
                            }))
                    )
                    .then(literal("dimension").then(argument("level", DimensionArgument.dimension()).executes((c) -> {
                                if(c.getSource().isPlayer()) {
                                    ServerLevel s = DimensionArgument.getDimension(c, "level");
                                    int my = s.getMaxY();
                                    for(int y = my; y>s.getMinY(); y--){
                                        if(!s.getBlockState(new BlockPos(0, y, 0)).isAir()) {
                                            my = y+1;
                                            break;
                                        }
                                    }
                                    c.getSource().getPlayer().teleport(new TeleportTransition(s, new Vec3(0.5, my, 0.5), Vec3.ZERO, 0, 0, TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)));
                                }
                                return 0;
                            })))
                    .then(literal("model").then(argument("name", greedyString()).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            ItemStack itemStack = c.getSource().getPlayer().getItemInHand(InteractionHand.MAIN_HAND);
                            if(!itemStack.is(Items.AIR)){
                                itemStack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(getString(c, "name")), List.of()));
                            }
                        }
                        return 0;
                    })).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            ItemStack itemStack = c.getSource().getPlayer().getItemInHand(InteractionHand.MAIN_HAND);
                            if(!itemStack.is(Items.AIR)){
                                itemStack.remove(DataComponents.CUSTOM_MODEL_DATA);
                            }
                        }
                        return 0;
                    }))

                    .then(literal("size").then(argument("scale", DoubleArgumentType.doubleArg(0, Double.MAX_VALUE)).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            double d = getDouble(c, "scale");
                            c.getSource().getPlayer().getAttribute(Attributes.SCALE).setBaseValue(d);
                        }
                        return 0;
                    })))
                    .then(literal("waypoint")
                            .then(literal("create").then(argument("name", StringArgumentType.string()).then(argument("position", BlockPosArgument.blockPos())
                                    .then(argument("color", HexColorArgument.hexColor()).executes((c) -> {
                                createWaypoint(c, getString(c, "name"), getBlockPos(c, "position"), HexColorArgument.getHexColor(c, "color"));
                                // with color
                                return 0;
                            }))
                                    .executes((c) -> {
                                // without color
                                createWaypoint(c, getString(c, "name"), getBlockPos(c, "position"), 0xFFFFFFFF);
                                return 0;
                            }))))
                            .then(literal("teleport").then(argument("name", string()).suggests(new WaypointSuggestionProvider()).executes((c) -> {
                                UserWaypoint userWaypoint = WaypointsArgumentType.getUserWaypoint(c, "name");
                                if(userWaypoint != null && c.getSource().isPlayer()){
                                    c.getSource().getPlayer().teleportTo(userWaypoint.pos.getX(), userWaypoint.pos.getY(), userWaypoint.pos.getZ());
                                }
                                return 0;
                            })))
                            .then(literal("share").then(argument("player", EntityArgument.player()).then(argument("pos", blockPos()).executes((c) -> {
                                if(c.getSource().isPlayer()) {
                                    try {
                                        ServerPlayer player = EntityArgument.getPlayer(c, "player");
                                        BlockPos blockPos = getBlockPos(c, "pos");
                                        UserWaypoint waypoint = new UserWaypoint("", blockPos, ARGB.color(toVec3(blockPos)), true);
                                        ServerPlayNetworking.send(player, new WaypointPayload(waypoint.toJSON().toString()));
                                        player.sendSystemMessage(Component.empty().append(String.format("Игрок %s поделился местом положения\n- %s %s %s", c.getSource().getPlayer().getDisplayName().getString(), blockPos.getX(), blockPos.getY(), blockPos.getZ()))
                                                .append(Component.literal("\n[Телепортироваться] ").withStyle(Style.EMPTY.withColor(0xFF00FF00).withClickEvent(new ClickEvent.RunCommand(String.format("/tp %s %s %s %s", player.getPlainTextName(), blockPos.getX(), blockPos.getY(), blockPos.getZ())))))
//                                                .append(Component.literal("[Убрать точку]").withStyle(Style.EMPTY.withColor(0xFFFF0000).withClickEvent(new ClickEvent.RunCommand(String.format("/cclovrer waypoint remove %s %s %s", blockPos.getX(), blockPos.getY(), blockPos.getZ())))))
                                        );
                                    } catch (Exception ex){
                                        ex.printStackTrace();
                                    }
                                }
                                return 0;
                            })))))
                    .then(literal("box").then(argument("first", BlockPosArgument.blockPos()).then(argument("last", BlockPosArgument.blockPos()).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            try {
                                BlockPos f = getBlockPos(c, "first");
                                BlockPos l = getBlockPos(c, "last");
                                c.getSource().sendSystemMessage(Component.literal("Размеры: X - "+ (Mth.abs(f.getX()-l.getX())+1) + " блоков. Y - "+ (Mth.abs(f.getY()-l.getY())+1) + " блоков. Z - "+ (Mth.abs(f.getZ()-l.getZ())+1) + " блоков."));
                                ClovrerBuild.playerSizesShowHashMap.put(c.getSource().getPlayer().getUUID(), new ClovrerBuild.PlayerSizesShow(f, l));
                            } catch (Exception ex){
                                ex.printStackTrace();
                            }
                        }
                        return 0;
                    }))).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            try {
                                ClovrerBuild.playerSizesShowHashMap.remove(c.getSource().getPlayer().getUUID());
                            } catch (Exception ex){
                                ex.printStackTrace();
                            }
                        }
                        return 0;
                    }))

                    .then(literal("cylinder").then(argument("center", BlockPosArgument.blockPos()).then(argument("y1", IntegerArgumentType.integer()).then(argument("y2", IntegerArgumentType.integer()).then(argument("radius", DoubleArgumentType.doubleArg()).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            try {
                                BlockPos f = getBlockPos(c, "center");
                                double r = getDouble(c, "radius");
                                int y1 = getInteger(c, "y1");
                                int y2 = getInteger(c, "y2");
                                if(y2 < y1) { y1 = getInteger(c, "y2"); y2 = getInteger(c, "y1"); }
                                ClovrerBuild.playerCylindersHashMap.put(c.getSource().getPlayer().getUUID(), new ClovrerBuild.PlayerCylinders(f, r, y1, y2));
                            } catch (Exception ex){
                                ex.printStackTrace();
                            }
                        }
                        return 0;
                    }))))).executes((c) -> {
                        if(c.getSource().isPlayer()) {
                            try {
                                ClovrerBuild.playerCylindersHashMap.remove(c.getSource().getPlayer().getUUID());
                            } catch (Exception ex){
                                ex.printStackTrace();
                            }
                        }
                        return 0;
                    }))
            );
        });
    }
    public static void createWaypoint(CommandContext<CommandSourceStack> c, String name, BlockPos pos, int color){
        UserWaypoint waypoint = new UserWaypoint(name, pos, color, false);
        JsonObject j = waypoint.toJSON();
        JsonArray jsonArray = ClovrerBuild.config.getJsonArray("waypoints", new JsonArray());
        for(JsonElement je : jsonArray) {
           JsonObject jo = (JsonObject) je;
           if(jo.get("name").getAsString().equals(j.get("name").getAsString())){
               c.getSource().sendFailure(Component.literal(String.format("Точка %s уже существует!", name)));
               return;
           }
        }
        jsonArray.add(j);
        ClovrerBuild.config.setJsonArray("waypoints", jsonArray);
        for(ServerPlayer player : c.getSource().getServer().getPlayerList().getPlayers()) ServerPlayNetworking.send(player, new WaypointPayload(j.toString()));
        c.getSource().sendSystemMessage(Component.literal(String.format("Точка %s была создана и сохранена!", name)));
    }
    public static void sendCuboidParticles(BlockPos pos1, BlockPos pos2, int color, ServerPlayer player){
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
        sendParticle(x1, y1, z1, color, player);
        sendParticle(x2, y1, z1, color, player);
        sendParticle(x2, y1, z2, color, player);
        sendParticle(x1, y1, z2, color, player);
        for(double x = x1; x<x2; x+=0.5){
            sendParticle(x, y1, z1, color, player);
            sendParticle(x, y1, z2, color, player);
            sendParticle(x, y2, z1, color, player);
            sendParticle(x, y2, z2, color, player);
        }

        for(double z = z1; z<z2; z+=0.5){
            sendParticle(x1, y1, z, color, player);
            sendParticle(x2, y1, z, color, player);
            sendParticle(x1, y2, z, color, player);
            sendParticle(x2, y2, z, color, player);
        }

        for(double y = y1; y<y2; y+=0.5){
            sendParticle(x1, y, z1, color, player);
            sendParticle(x2, y, z2, color, player);
            sendParticle(x1, y, z2, color, player);
            sendParticle(x2, y, z1, color, player);
        }

        sendParticle(x1, y2, z1, color, player);
        sendParticle(x2, y2, z1, color, player);
        sendParticle(x2, y2, z2, color, player);
        sendParticle(x1, y2, z2, color, player);
    }
    public static void sendParticle(double x, double y, double z, int color, ServerPlayer player){
        player.level().sendParticles(player, new DustParticleOptions(color, 1.0f), true, true, x, y, z, 0, 0, 0, 0, 1);
    }
    public static void particleCircle(ServerPlayer player, double x, double y, double z, double r, int color){
        long i = System.currentTimeMillis() % 2000;
        long j = i >= 1000 ? -(1000-i) : i-1000;
//        double h = ((double) j /1000);
        double hp = 1 / (r*8);
        for(double h = 0; h<1;h+=hp){
            double xP = r * Math.cos(h*360 * (Math.PI/180));
            double zP = r * Math.sin(h*360 * (Math.PI/180));
            sendParticle(x+xP, y, z+zP, color, player);
        }
    }
    public static void particleCircleTimed(ServerPlayer player, double x, double y, double z, double r, int color){
        long i = System.currentTimeMillis() % 2000;
        long j = i >= 1000 ? -(1000-i) : i-1000;
        double h = ((double) j /1000);
        double xP = r * Math.cos(h*360 * (Math.PI/180));
        double zP = r * Math.sin(h*360 * (Math.PI/180));
        sendParticle(x+xP, y, z+zP, color, player);
    }
    public final static String MOJANG_API = "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false";
    public static GameProfile getGameProfile(NameAndId nai){
        GameProfile gameProfile = new GameProfile(nai.id(), nai.name());
        try {
            JsonObject jsonObject = WebAPI.getJsonObject(String.format(MOJANG_API, nai.id()));
            String base64 = GsonHelper.getStringInJSON("value", jsonObject.getAsJsonArray("properties").get(0).getAsJsonObject());
            JsonObject jsonObject1 = net.minecraft.util.GsonHelper.parse(new String(Base64.getDecoder().decode(base64), StandardCharsets.UTF_8));
            var propertiesMap = gameProfile.properties();
            var newProperties = LinkedHashMultimap.create(propertiesMap);
            newProperties.removeAll("textures");
            String base = Base64.getEncoder().encodeToString(jsonObject1.toString().getBytes(StandardCharsets.UTF_8));
            newProperties.put("textures", new Property("textures",base));
            gameProfile = new GameProfile(gameProfile.id(), gameProfile.name(), new PropertyMap(newProperties));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return gameProfile;
    }

    public static Vec3 toVec3(BlockPos b){
        return new Vec3(b.getX(), b.getY(), b.getZ());
    }

    public static UUID monitorUUID = UUID.randomUUID();
    public static GameProfile getMonitorGameProfile(){
        GameProfile gameProfile = new GameProfile(monitorUUID, "Monitor");
        var propertiesMap = gameProfile.properties();
        var newProperties = LinkedHashMultimap.create(propertiesMap);
        newProperties.removeAll("textures");
        JsonObject textures = new JsonObject();
        JsonObject skin = new JsonObject();
        JsonObject playerData = new JsonObject();

        skin.addProperty("url", "http://textures.minecraft.net/texture/c0eaddb5a1a4c28833d12ac374995d577c41eb6295bd0b05ed73cbcd0f130cde");
        textures.add("SKIN", skin);
        playerData.add("textures", textures);

        String base = Base64.getEncoder().encodeToString(playerData.toString().getBytes(StandardCharsets.UTF_8));
        newProperties.put("textures", new Property("textures",base));
        gameProfile = new GameProfile(gameProfile.id(), gameProfile.name(), new PropertyMap(newProperties));
        return gameProfile;
    }

    public static UUID cameraUUID = UUID.randomUUID();
    public static GameProfile getCameraGameProfile(){
        GameProfile gameProfile = new GameProfile(cameraUUID, "Camera");
        var propertiesMap = gameProfile.properties();
        var newProperties = LinkedHashMultimap.create(propertiesMap);
        newProperties.removeAll("textures");
        JsonObject textures = new JsonObject();
        JsonObject skin = new JsonObject();
        JsonObject playerData = new JsonObject();

        skin.addProperty("url", "http://textures.minecraft.net/texture/1730350b694c1cd6d04f2d7c1bfc8f210697ab47d83437902abb111269bc12d0");
        textures.add("SKIN", skin);
        playerData.add("textures", textures);

        String base = Base64.getEncoder().encodeToString(playerData.toString().getBytes(StandardCharsets.UTF_8));
        newProperties.put("textures", new Property("textures",base));
        gameProfile = new GameProfile(gameProfile.id(), gameProfile.name(), new PropertyMap(newProperties));
        return gameProfile;
    }
}
