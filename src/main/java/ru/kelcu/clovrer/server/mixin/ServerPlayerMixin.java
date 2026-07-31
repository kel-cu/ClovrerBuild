package ru.kelcu.clovrer.server.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.world.level.Level.*;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "getTabListDisplayName", at=@At("HEAD"), cancellable = true)
    public void getTabListDisplayName(CallbackInfoReturnable<Component> cir){
        ServerPlayer player = (ServerPlayer) (Object) this;
        Component name = player.getName();
        ResourceKey<Level> l = player.level().dimension();
        int color = l == NETHER ? 0xFFfc1a47 : l == END ? 0xFFab0ffc : 0xFF79c738;
        MutableComponent t = Component.empty().append(Component.literal(" ● ").setStyle(Style.EMPTY.withColor(color == 0 ? -1 : color))).append(name);
        if (color == 0) t.setStyle(Style.EMPTY.withObfuscated(true));
        if (player.isDeadOrDying()) t.append(" ☠");
        cir.setReturnValue(t);
    }
}
