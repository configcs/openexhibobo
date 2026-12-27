package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.management.FriendManager;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.render.TargetESP;
import exhibition.util.TeamUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

public class PlayerMarkers extends Module {
   public String teamSettingKey = "TEAM";

   public PlayerMarkers(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.teamSettingKey, new Setting(this.teamSettingKey, false, "Teams shit."));
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      Render3DEvent var3 = (Render3DEvent)var1.getEvent();

      for(Entity var5 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.loadedEntityList)) {
         if (var5 instanceof EntityPlayer var6) {
            if ((var6 != mc.thePlayer || mc.gameSettings.thirdPersonView != 0) && !var6.isInvisible()) {
               float var7 = mc.timer.renderPartialTicks;
               double var8 = var6.prevPosX + (var6.posX - var6.prevPosX) * (double)var7 - RenderManager.P;
               double var10 = var6.prevPosY + (var6.posY - var6.prevPosY) * (double)var7 - RenderManager.g + (double)0.5F;
               double var12 = var6.prevPosZ + (var6.posZ - var6.prevPosZ) * (double)var7 - RenderManager.m;
               double var14 = (double)0.0F;
               double var16 = (double)0.0F;
               double var18 = (double)0.0F;
               GlStateManager.pushMatrix();
               GlStateManager.translate(var8, var10, var12);
               float var20 = ((float)(var6.ticksExisted - 1) + (float)(var6.ticksExisted - (var6.ticksExisted - 1)) * var7) * 5.0F;
               GlStateManager.rotate(var20, 0.0F, 1.0F, 0.0F);
               RenderUtil.begin3D();
               int var21 = ColorUtil.toArgb(50, 255, 50);
               if (FriendManager.isFriend(var6.getName())) {
                  var21 = ColorPalette.getColorRGBA_3().toArgb();
               }

               if ((Boolean)((Setting)this.settingMap.get(this.teamSettingKey)).getValue()) {
                  if (TeamUtils.isEntityLivingBase(mc.thePlayer, var6)) {
                     var21 = ColorUtil.toArgb(50, 50, 255, 100);
                  } else {
                     var21 = ColorUtil.toArgb(255, 50, 50);
                  }
               }

               if (Client.getModuleManager().isClass(TargetESP.class) && TargetESP.isEntityPlayer(var6)) {
                  var21 = ColorUtil.toArgb(255, 50, 50);
               }

               RenderUtil.applyColor(ColorUtil.withAlpha(var21, 150));
               GL11.glBegin(4);
               GL11.glVertex3d(var14 - (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 - (double)0.25F);
               GL11.glVertex3d(var14 - (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 + (double)0.25F);
               GL11.glVertex3d(var14, var16 + (double)2.5F, var18);
               GL11.glVertex3d(var14 + (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 + (double)0.25F);
               GL11.glVertex3d(var14 + (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 - (double)0.25F);
               GL11.glVertex3d(var14, var16 + (double)2.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)1.5F, var18);
               GL11.glVertex3d(var14 - (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 - (double)0.25F);
               GL11.glVertex3d(var14 - (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)1.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 + (double)0.25F);
               GL11.glVertex3d(var14 + (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 + (double)0.25F);
               GL11.glVertex3d(var14, var16 + (double)1.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 - (double)0.25F);
               GL11.glVertex3d(var14 + (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)1.5F, var18);
               GL11.glEnd();
               RenderUtil.applyColor(ColorUtil.withAlpha(var21, 200));
               GL11.glBegin(2);
               GL11.glVertex3d(var14 - (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.5F, var18);
               GL11.glVertex3d(var14 + (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)1.5F, var18);
               GL11.glEnd();
               GL11.glBegin(2);
               GL11.glVertex3d(var14, var16 + (double)1.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 + (double)0.25F);
               GL11.glVertex3d(var14, var16 + (double)2.5F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 - (double)0.25F);
               GL11.glEnd();
               GL11.glBegin(2);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 + (double)0.25F);
               GL11.glVertex3d(var14 + (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glVertex3d(var14, var16 + (double)2.0F, var18 - (double)0.25F);
               GL11.glVertex3d(var14 - (double)0.25F, var16 + (double)2.0F, var18);
               GL11.glEnd();
               RenderUtil.end3D();
               GlStateManager.popMatrix();
            }
         }
      }

   }
}
