package ru.kelcu.clovrer.client.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.kelcu.clovrer.client.ClientClovrerBuild;
import ru.kelcuprum.alinlib.gui.GuiUtils;

@Mixin(Hud.class)
public class HudMixin {
    @Redirect(method = "extractItemHotbar", at= @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/client/DeltaTracker;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;I)V", ordinal = 0))
    public void extractSlot(Hud instance, GuiGraphicsExtractor graphics, int x, int y, DeltaTracker deltaTracker, Player player, ItemStack itemStack, int seed){
        instance.extractSlot(graphics, x, y, deltaTracker, player, itemStack, seed);
        if(ClientClovrerBuild.isRandomizeBlocks) {
            int screenCenter = graphics.guiWidth() / 2;
            int x1 = screenCenter - 90 + 2;
            int slot = (x - x1) / 20;
            if (ClientClovrerBuild.blockedSlot.contains(slot))
                graphics.blit(RenderPipelines.GUI_TEXTURED, GuiUtils.getResourceLocation("textures/gui/sprites/player_list/remove_player.png"), x+2, y+2, 0, 0, 8, 7, 8 ,7);
        }
    }
}
