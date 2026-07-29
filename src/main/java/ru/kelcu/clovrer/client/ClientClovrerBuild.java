package ru.kelcu.clovrer.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.BlockItem;
import org.lwjgl.glfw.GLFW;
import ru.kelcuprum.alinlib.CommonUtils;
import ru.kelcuprum.alinlib.api.KeyMappingHelper;
import ru.kelcuprum.alinlib.api.events.client.ClientTickEvents;
import ru.kelcuprum.alinlib.api.events.client.GuiRenderEvents;
import ru.kelcuprum.alinlib.gui.GuiUtils;

import java.util.ArrayList;
import java.util.Random;

public class ClientClovrerBuild implements ClientModInitializer {
    private static final Random random = new Random();
    public static boolean isRandomizeBlocks = false;
    public static ArrayList<Integer> blockedSlot = new ArrayList<>();
    @Override
    public void onInitializeClient() {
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

        GuiRenderEvents.RENDER.register((guiGraphics, f) -> {
            if(isRandomizeBlocks){
                int iconSize = 10;
                int xxx = (guiGraphics.guiWidth() / 2) - (iconSize/2);
                int yyy = (guiGraphics.guiHeight() / 2) + 15;
                guiGraphics.blit(RenderPipelines.GUI_TEXTURED, GuiUtils.getResourceLocation("clovrer", "textures/icons/random.png"), xxx, yyy, 0, 0, iconSize, iconSize, iconSize, iconSize, 0x7EFFFFFF);
            }
        });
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
}
