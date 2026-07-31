package ru.kelcu.clovrer.server.mixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.status.ServerStatus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.CommonColors;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(MinecraftServer.class)
public class MinecraftServerMixin {
    @Redirect(method = "buildServerStatus", at = @At(value = "NEW", target = "(Lnet/minecraft/network/chat/Component;Ljava/util/Optional;Ljava/util/Optional;Ljava/util/Optional;Z)Lnet/minecraft/network/protocol/status/ServerStatus;"))
    public ServerStatus buildServerStatus(Component description, Optional optional, Optional optional2, Optional optional3, boolean bl) {
        MutableComponent component1 = Component.empty();

            int lineWidth = 53;
            long dayTime = ((MinecraftServer) ((Object) this)).overworld().getGameTime() % 24000;
            String time = dayTime < 0 ? "" : dayTime < 6000 ? "утро" : dayTime < 12000 ?
                    "день" : dayTime < 16500 ? "вечер" : "ночь";
            int timeColor = dayTime < 0 ? 0xFFFFFFFF : dayTime < 6000 ? 0xFFf1ae31 : dayTime < 12000 ?
                    0xFF79c738 : dayTime < 16500 ? 0xFFff366e : 0xffab2b4e;

            String line1 = "Творческий сервер";
            String line2 = "На сервере сейчас ";
            String repeat1 = " ".repeat((lineWidth - line1.length()) / 2);
            String repeat2 = " ".repeat((lineWidth - line2.length() - time.length()) / 2);
            component1.append(repeat1).append(Component.empty().append(line1).setStyle(Style.EMPTY.withColor(FabricLoader.getInstance().isDevelopmentEnvironment() ? CommonColors.YELLOW : 0xFF7f916f).withUnderlined(true))).append(repeat1).append("\n");
            component1.append(repeat2).append(line2).append(Component.empty().append(time).setStyle(Style.EMPTY.withColor(timeColor).withUnderlined(true))).append(repeat2);
        return new ServerStatus(component1, optional, optional2, optional3, bl);
    }
}
