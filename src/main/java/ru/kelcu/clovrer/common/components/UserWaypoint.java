package ru.kelcu.clovrer.common.components;

import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.FriendlyByteBufs;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointStyleAssets;
import org.jspecify.annotations.NonNull;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class UserWaypoint {
    public String name;
    public BlockPos pos;
    public int color;
    public boolean removable;
    public final Either<UUID, String> uuid;
    public UserWaypoint(String name, BlockPos pos, int color, boolean removable){
        this.name = name;
        this.pos = pos;
        this.color = color;
        this.removable = removable;
        this.uuid =  Either.right("point" + pos);
    }
    public static final StreamCodec<ByteBuf, UserWaypoint> STREAM_CODEC = new StreamCodec<ByteBuf, UserWaypoint>() {
        public @NonNull UserWaypoint decode(final ByteBuf input) {
            return of(input.toString(StandardCharsets.UTF_8));
        }

        public void encode(final ByteBuf output, final UserWaypoint value) {
            output.writeBytes(value.toJSON().toString().getBytes(StandardCharsets.UTF_8));
        }
    };
    public String getName(){
        return name.isBlank() ? String.format("%s %s %s", pos.getX(), pos.getY(), pos.getZ()) : name;
    }
    public static UserWaypoint of(String data){
        JsonObject j = GsonHelper.parse(data);
        return new UserWaypoint(j.get("name").getAsString(), BlockPos.of(j.get("pos").getAsLong()), j.get("color").getAsInt(), j.get("removable").getAsBoolean());
    }
    public static final ResourceKey<WaypointStyleAsset> STATIC_WAYPOINT = WaypointStyleAssets.createId("static_waypoint");

    private TrackedWaypoint.Vec3iWaypoint tpoint = null;
    public TrackedWaypoint getTrackedWaypoint(){
        if(tpoint != null) return tpoint;
        Waypoint.Icon icon = new Waypoint.Icon();
        icon.style = removable ? WaypointStyleAssets.BOWTIE : STATIC_WAYPOINT;
        icon.color = java.util.Optional.of(color);
        tpoint = new TrackedWaypoint.Vec3iWaypoint(uuid, icon, bufFromPos(pos));
        return tpoint;
    }

    public JsonObject toJSON(){
        JsonObject j = new JsonObject();
        j.addProperty("name", name);
        j.addProperty("pos", pos.asLong());
        j.addProperty("color", color);
        j.addProperty("removable", removable);
        return j;
    }

    private static FriendlyByteBuf bufFromPos(BlockPos pos) {
        FriendlyByteBuf buf = FriendlyByteBufs.create();
        buf.writeVarInt(pos.getX());
        buf.writeVarInt(pos.getY());
        buf.writeVarInt(pos.getZ());
        return buf;
    }
}
