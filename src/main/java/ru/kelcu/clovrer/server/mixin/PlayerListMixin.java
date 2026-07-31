package ru.kelcu.clovrer.server.mixin;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.util.CommonColors;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.kelcu.clovrer.utils.TextFormatter;

import java.util.EnumSet;
import java.util.List;

@Mixin(PlayerList.class)
public abstract class PlayerListMixin {
    @Shadow public abstract void broadcastAll(Packet<?> packet);

    @Shadow public abstract List<ServerPlayer> getPlayers();

    @Shadow public abstract int getMaxPlayers();
    @Shadow public abstract int getPlayerCount();

    @Shadow @Final private List<ServerPlayer> players;

    @Shadow
    public abstract MinecraftServer getServer();

    @Unique public int time = 3000;
    @Inject(at=@At("HEAD"), method = "tick", cancellable = true)
    public void tick(CallbackInfo ci){
        if(++time > 20) {
            time = 0;
            this.broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_LATENCY), this.players));
            this.broadcastAll(new ClientboundPlayerInfoUpdatePacket(EnumSet.of(ClientboundPlayerInfoUpdatePacket.Action.UPDATE_DISPLAY_NAME), this.players));
            // Header
            String playersStr = "        [ " + getPlayerCount() + "/" + getMaxPlayers() + " ]        ";
            Component line1 = Component.empty().append("   Творческий сервер \uD83C\uDFA9   ").withStyle(Style.EMPTY.withBold(false));
            Component line2 = Component.empty().append(Component.empty().append("        ").withStyle(Style.EMPTY.withBold(true).withColor(CommonColors.GRAY).withStrikethrough(true)))
                    .append(Component.empty().append("[ ").withStyle(Style.EMPTY.withBold(false).withColor(CommonColors.GRAY).withStrikethrough(false)))
                    .append((getPlayerCount()) + "/" + getMaxPlayers())
                    .append(Component.empty().append(" ]").withStyle(Style.EMPTY.withBold(false).withStrikethrough(false).withColor(CommonColors.GRAY)))
                    .append(Component.empty().append("        ").withStyle(Style.EMPTY.withBold(true).withStrikethrough(true).withColor(CommonColors.GRAY)));
            // Footer
            Component line3 = Component.empty().append(" ".repeat(playersStr.length())).setStyle(Style.EMPTY.withBold(true).withColor(CommonColors.GRAY).withStrikethrough(true));
            double tps = round(TextFormatter.getTps(), 1);
            Component line5 = Component.empty().append(Component.literal(tps+"").setStyle(Style.EMPTY.withColor(tps < 5 ? ChatFormatting.RED : tps < 10 ? ChatFormatting.GOLD : tps < 16 ? ChatFormatting.YELLOW : ChatFormatting.GREEN))).append(" TPS | MSPT: ").append(TextFormatter.getMspt()+"");
            for (ServerPlayer player : getPlayers()) {
                Component line6 = Component.empty().append("Пинг: ").append(Component.empty().append(player.connection.latency()+"ms").setStyle(Style.EMPTY.withColor(player.connection.latency() < 60 ? ChatFormatting.GREEN : player.connection.latency() < 120 ? ChatFormatting.YELLOW : player.connection.latency() < 240 ? ChatFormatting.GOLD: ChatFormatting.RED)));
                player.connection.send(new ClientboundTabListPacket(Component.empty().append("\n").append(line1).append("\n\n").append(line2).append("\n"),
                        Component.empty().append("\n  ").append(line3).append("  \n\n").append(line5).append("\n").append(line6).append("\n")));
            }
        }
        ci.cancel();
    }

    @Unique
    private double round(double value, int places) {
        if (places < 0) throw new IllegalArgumentException();
        long factor = (long) Math.pow(10, places);
        value = value * factor;
        long tmp = Math.round(value);
        return (double) tmp / factor;
    }
}
