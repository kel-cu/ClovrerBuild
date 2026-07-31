package ru.kelcu.clovrer.common.packets;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import ru.kelcu.clovrer.common.components.UserWaypoint;

public record WaypointPayload(String pos) implements CustomPacketPayload {
	public static final Identifier SUMMON_LIGHTNING_PAYLOAD_ID = Identifier.fromNamespaceAndPath("clovrer", "waypoint");

	public static final CustomPacketPayload.Type<WaypointPayload> TYPE = new CustomPacketPayload.Type<>(SUMMON_LIGHTNING_PAYLOAD_ID);

	public static final StreamCodec<RegistryFriendlyByteBuf, WaypointPayload> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, WaypointPayload::pos, WaypointPayload::new);

	@Override
	public @NonNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}