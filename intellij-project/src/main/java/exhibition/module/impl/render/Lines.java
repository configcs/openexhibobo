package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.util.HypixelUtil;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySign;
import org.lwjgl.opengl.GL11;

public class Lines extends Module {
   public String chestKey = "CHEST";
   public String signKey = "SIGN";
   public String spawnerKey = "SPAWNER";
   public String playerKey = "PLAYER";

   public Lines(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.signKey, new Setting(this.signKey, false, "Draw lines at signs."));
      this.settingMap.put(this.chestKey, new Setting(this.chestKey, true, "Draw lines at chests."));
      this.settingMap.put(this.spawnerKey, new Setting(this.spawnerKey, false, "Draw lines at spawners."));
      this.settingMap.put(this.playerKey, new Setting(this.playerKey, false, "Draw lines on players."));
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      Render3DEvent var3 = (Render3DEvent)var1;
      boolean var4 = mc.gameSettings.viewBobbing;
      GL11.glLoadIdentity();
      mc.gameSettings.viewBobbing = false;
      mc.entityRenderer.orientCamera(mc.timer.renderPartialTicks);
      boolean var5 = HypixelUtil.isScoreboardTitleContaining("PIT");

      for(Object var7 : mc.theWorld.c) {
         int var8 = -1;
         TileEntity var9 = (TileEntity)var7;
         if (!var5 || var9.getPos().getX() != 20 || var9.getPos().getY() < 66) {
            if (var7 instanceof TileEntityChest && (Boolean)((Setting)this.settingMap.get(this.chestKey)).getValue() && ((TileEntityChest)var7).getChestType() == 0 && !((TileEntityChest)var7).G && !(((TileEntityChest)var7).lidAngle > 0.0F)) {
               var8 = ColorUtil.toArgb(114, 0, 187);
            }

            if (var7 instanceof TileEntityMobSpawner && (Boolean)((Setting)this.settingMap.get(this.spawnerKey)).getValue()) {
               var8 = ColorUtil.toArgb(255, 156, 0);
            }

            if (var7 instanceof TileEntitySign && (Boolean)((Setting)this.settingMap.get(this.signKey)).getValue()) {
               var8 = ColorUtil.toArgb(130, 162, 0);
            }

            if (var8 != -1) {
               float var10 = (float)((double)((float)var9.getPos().getX()) + (double)0.5F - RenderManager.P);
               float var11 = (float)((double)((float)var9.getPos().getY()) + (double)0.5F - RenderManager.g);
               float var12 = (float)((double)((float)var9.getPos().getZ()) + (double)0.5F - RenderManager.m);
               RenderUtil.drawLineFromPlayer((double)var10, (double)var11, (double)var12, var8);
            }
         }
      }

      for(Entity var14 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.playerEntities)) {
         if (var14 instanceof EntityPlayer && var14 != mc.thePlayer && (Boolean)((Setting)this.settingMap.get(this.playerKey)).getValue()) {
            int var15 = ColorUtil.grayscale(240);
            float var16 = (float)((double)((float)(var14.lastTickPosX + (var14.posX - var14.lastTickPosX) * (double)mc.timer.renderPartialTicks)) - RenderManager.P);
            float var17 = (float)((double)((float)(var14.lastTickPosY + (var14.posY - var14.lastTickPosY) * (double)mc.timer.renderPartialTicks)) - RenderManager.g);
            float var18 = (float)((double)((float)(var14.lastTickPosZ + (var14.posZ - var14.lastTickPosZ) * (double)mc.timer.renderPartialTicks)) - RenderManager.m);
            RenderUtil.drawLineFromPlayer((double)var16, (double)var17, (double)var18, var15);
         }
      }

      mc.gameSettings.viewBobbing = var4;
   }
}
