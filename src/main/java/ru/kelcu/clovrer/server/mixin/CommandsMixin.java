package ru.kelcu.clovrer.server.mixin;

import net.minecraft.commands.Commands;
import net.minecraft.server.commands.GameModeCommand;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionProviderCheck;
import net.minecraft.server.permissions.PermissionSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER;

@Mixin(Commands.class)
public class CommandsMixin {
    @Shadow
    @Final
    public static PermissionCheck LEVEL_GAMEMASTERS;

    @Shadow
    @Final
    public static PermissionCheck LEVEL_ALL;

    @Inject(method = "hasPermission", at = @At("HEAD"), cancellable = true)
    private static void hasPermissions(PermissionCheck permission, CallbackInfoReturnable<PermissionProviderCheck<?>> cir){
        if(permission == LEVEL_GAMEMASTERS || permission == GameModeCommand.PERMISSION_CHECK) cir.setReturnValue(new PermissionProviderCheck<>(LEVEL_ALL));
    }
}
