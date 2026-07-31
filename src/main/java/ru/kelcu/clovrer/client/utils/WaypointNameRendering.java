package ru.kelcu.clovrer.client.utils;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.waypoints.PartialTickSupplier;
import net.minecraft.world.waypoints.TrackedWaypoint;
import ru.kelcu.clovrer.client.ClientClovrerBuild;
import ru.kelcu.clovrer.common.components.UserWaypoint;
import ru.kelcuprum.alinlib.AlinLib;

import java.util.ArrayList;
import java.util.HashMap;

public class WaypointNameRendering {
    public static void renderNames(Minecraft client, GuiGraphicsExtractor graphics, DeltaTracker tickCounter, int centerY) {
        if (!client.options.keyPlayerList.isDown()) return;
        Entity camera = client.getCameraEntity();
        if (camera == null) return;
        Level world = camera.level();
        PartialTickSupplier entityTickProgress = (tickedEntity) -> tickCounter.getGameTimeDeltaPartialTick(
                !world.tickRateManager().isEntityFrozen(tickedEntity)
        );
        HashMap<Integer, ArrayList<Integer>> xses = new HashMap<>();
        for (TrackedWaypoint waypoint : client.player.connection.getWaypointManager().waypoints.values()) {
            UserWaypoint uw = null;
            for(UserWaypoint userWaypoint : ClientClovrerBuild.waypoints){
                if(userWaypoint.getTrackedWaypoint() == waypoint){
                    uw = userWaypoint;
                    break;
                }
            }
            if(uw == null) continue;
            double yaw = waypoint.yawAngleToCamera(client.level, client.gameRenderer.mainCamera(), entityTickProgress);
            if(yaw <= -60 || 60 <= yaw) continue;
            //
            Font font = client.font;
            String t = String.format("%s (%s bl.)", uw.getName(), (int) dist(uw.pos, client.player.position()));
            int width = font.width(t);
            int x = getXFromYaw(graphics, yaw) - width / 2;
            int pY = 0;
            for(int key : xses.keySet()){
                for(int w : xses.get(key)){
                    if((key <= x || key <=x+width) && x <= (key + w)) pY++;
                }
            }
            ArrayList<Integer> w = xses.getOrDefault(x, new ArrayList<>());
            w.add(width);
            xses.put(x, w);
            int y = centerY - 18 -(pY*20);
            renderTooltip(graphics, x+5-5, y-5, width+10, 17);
//            graphics.fill(x + 5 - 2, y - 2, x + width + 5 + 2, y + 9 + 2, ARGB.color(0.5F, CommonColors.BLACK));
            graphics.text(font, t, x + 5, y, CommonColors.BLACK, false);
        }
    }
    public static void renderTooltip(GuiGraphicsExtractor guiGraphics, int x, int y, int width, int height){
        guiGraphics.fill(x+1, y+1, x-1+width, y-1+height, 0xFFffffe1);
        //tochki
        guiGraphics.fill(x+1, y+1, x+2, y+2, 0xFF000000);
        guiGraphics.fill(x-1+width, y+1, x-2+width, y+2, 0xFF000000);
//        guiGraphics.fill(x+width, y+2, x+1+width, y+3, 0xFF000000);

        guiGraphics.fill(x+1, y-1+height, x+2, y-2+height, 0xFF000000);
        guiGraphics.fill(x-1+width, y-1+height, x-2+width, y-2+height, 0xFF000000);
        // poloski
        guiGraphics.fill(x+2, y, x-2+width, y+1, 0xFF000000);
        guiGraphics.fill(x+2, y+height, x-2+width, y-1+height, 0xFF000000);
        guiGraphics.fill(x, y+2, x+1, y-2+height, 0xFF000000);
        guiGraphics.fill(x+width, y+2, x-1+width, y-2+height, 0xFF000000);
    }


    public static float dist(BlockPos pos, Vec3 playerPos) {
        int m = pos.getX() - (int) playerPos.x;
        int n = pos.getZ() - (int) playerPos.z;
        return Mth.sqrt((float) (m * m + n * n));
    }

    private static int getXFromYaw(GuiGraphicsExtractor graphics, double relativeYaw) {
        return Mth.ceil((graphics.guiWidth() - 9) / 2.0F) + (int)(relativeYaw * 173.0 / 2.0 / 60.0);
    }
}