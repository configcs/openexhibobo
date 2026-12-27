package exhibition.module.impl.render;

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
import exhibition.util.TeamUtils;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class Box extends Module {
   public String filledKey = "FILLED";
   public String teamKey = "TEAM";

   public Box(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.filledKey, new Setting(this.filledKey, false, "Fill in box."));
      this.settingMap.put(this.teamKey, new Setting(this.teamKey, false, "Teams shit."));
      this.settingMap.put("PLAYERS", new Setting("PLAYERS", true, "Render on Players."));
      this.settingMap.put("ANIMALS", new Setting("ANIMALS", false, "Render on Animals."));
      this.settingMap.put("MOBS", new Setting("MOBS", false, "Render on Mobs."));
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      Render3DEvent var3 = (Render3DEvent)var1;

      for(Object var5 : mc.theWorld.getLoadedEntityList()) {
         if (var5 instanceof EntityLivingBase var6 && var5 != mc.thePlayer) {
            if (this.isEntityLivingBase(var6)) {
               GL11.glPushMatrix();
               RenderUtil.begin3D();
               mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
               int var7 = ColorPalette.getColorRGBA_5().toArgb();
               if (FriendManager.isFriend(var6.getName())) {
                  var7 = mc.thePlayer.canEntityBeSeen(var6) ? ColorPalette.getColorRGBA_3().toArgb() : ColorPalette.getColorRGBA_4().toArgb();
               } else if (!mc.thePlayer.canEntityBeSeen(var6)) {
                  var7 = ColorPalette.getColorRGBA_6().toArgb();
               }

               if ((Boolean)((Setting)this.settingMap.get(this.teamKey)).getValue() && var6 instanceof EntityPlayer) {
                  if (TeamUtils.isEntityLivingBase(mc.thePlayer, (EntityPlayer)var6)) {
                     var7 = ColorUtil.toArgb(20, 40, 255, 100);
                  } else {
                     var7 = ColorUtil.toArgb(255, 40, 20, 100);
                  }
               }

               double var8 = var6.prevPosX + (var6.posX - var6.prevPosX) * (double)var3.partialTicks - RenderManager.P;
               double var10 = var6.prevPosY + (var6.posY - var6.prevPosY) * (double)var3.partialTicks - RenderManager.g;
               double var12 = var6.prevPosZ + (var6.posZ - var6.prevPosZ) * (double)var3.partialTicks - RenderManager.m;
               GlStateManager.translate(var8, var10, var12);
               GlStateManager.rotate(-(var6.prevRenderYawOffset + (var6.renderYawOffset - var6.prevRenderYawOffset) * var3.partialTicks), 0.0F, 1.0F, 0.0F);
               if (var6.deathTime > 0) {
                  float var14 = ((float)var6.deathTime + var3.partialTicks - 1.0F) / 20.0F * 1.6F;
                  var14 = MathHelper.sqrt_float(var14);
                  if (var14 > 1.0F) {
                     var14 = 1.0F;
                  }

                  GlStateManager.rotate(-(var14 * 90.0F), 0.0F, 0.0F, 1.0F);
               }

               float var18 = var6.getCollisionBorderSize();
               AxisAlignedBB var15 = var6.getEntityBoundingBox();
               AxisAlignedBB var16 = (new AxisAlignedBB(var15.minX - var6.posX, var15.minY - var6.posY, var15.minZ - var6.posZ, var15.maxX - var6.posX, var15.maxY - var6.posY, var15.maxZ - var6.posZ)).p((double)var18, (double)var18, (double)var18);
               if ((Boolean)((Setting)this.settingMap.get(this.filledKey)).getValue()) {
                  RenderUtil.drawBoundingBoxStub(var16, var7, true);
                  RenderUtil.applyColor(var7);
                  GL11.glLineWidth(2.0F);
                  RenderUtil.drawBoundingBoxOutline(var16);
               } else {
                  RenderUtil.applyColor(var7);
                  GL11.glLineWidth(2.0F);
                  RenderUtil.drawBoundingBoxOutline(var16);
               }

               RenderUtil.end3D();
               GL11.glPopMatrix();
            }
         }
      }

   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      boolean var10000;
      if (var1.isInvisible() || (!(var1 instanceof EntityPlayer) || var1 == mc.thePlayer || !(Boolean)((Setting)this.settingMap.get("PLAYERS")).getValue()) && (!(var1 instanceof EntityMob) && !(var1 instanceof EntitySlime) && !(var1 instanceof EntityGhast) && !(var1 instanceof EntityDragon) || !(Boolean)((Setting)this.settingMap.get("MOBS")).getValue()) && (!(var1 instanceof EntityAnimal) || !(Boolean)((Setting)this.settingMap.get("ANIMALS")).getValue())) {
         var10000 = false;
      } else {
         var10000 = true;
      }

      return var10000;
   }
}
