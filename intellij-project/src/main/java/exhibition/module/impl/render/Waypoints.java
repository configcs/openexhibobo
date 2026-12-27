package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.management.waypoints.Waypoint;
import client.misc.GlStateBuffers;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class Waypoints extends Module {
   public double fovScale;
   public static Map projectedWaypoints = new HashMap();
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public String arrowsKey = "ARROWS";
   public String radiusKey = "RADIUS";
   boolean isExpanding = true;

   public Waypoints(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.arrowsKey, new Setting(this.arrowsKey, true, "Shows arrows for out of FOV waypoints."));
      this.settingMap.put(this.radiusKey, new Setting(this.radiusKey, 100, "Radius for arrows.", (double)5.0F, (double)15.0F, (double)100.0F));
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof Render3DEvent) {
         this.updateProjections();
      } else {
         RenderGuiEvent var3 = (RenderGuiEvent)var1.getEvent();
         GlStateManager.pushMatrix();
         ScaledResolution var4 = var3.getScaledResolution();
         double var5 = var4.getScaledWidth_double() / (double)2.0F;
         double var7 = var4.getScaledHeight_double() / (double)2.0F;

         for(Waypoint var10 : client.util.DecompilerRuntime.<Waypoint>asIterable(projectedWaypoints.keySet())) {
            double[] var11 = ((GlStateBuffers)projectedWaypoints.get(var10)).valArray;
            if (mc.getCurrentServerData() != null) {
               if (!var10.getText_2().equals(mc.getCurrentServerData().serverIP)) {
                  continue;
               }
            } else if (!var10.getText_2().equals("SINGLEPLAYER")) {
               continue;
            }

            if (this.matches(var11[0] / (double)var4.getScaleFactor(), var11[1] / (double)var4.getScaleFactor(), var4, var10) && var11[2] < (double)1.0F) {
               GlStateManager.pushMatrix();
               String var32 = "§l" + var10.getText() + " §a" + (int)mc.thePlayer.getDistance(var10.getVec3().xCoord, var10.getVec3().yCoord, var10.getVec3().zCoord) + "m ";
               TTFFontRenderer var33 = Client.tTFFontRenderer_10;
               GlStateManager.translate(var11[0] / (double)var4.getScaleFactor(), var11[1] / (double)var4.getScaleFactor(), (double)0.0F);
               this.applyFovScale();
               GlStateManager.translate((double)0.0F, (double)-2.5F, (double)0.0F);
               float var14 = var33.getStringWidth(var32);
               RenderUtil.drawBorderedRect((double)(-var14 / 2.0F - 3.0F), (double)-12.0F, (double)(var14 / 2.0F + 3.0F), (double)1.0F, (double)0.5F, ColorUtil.grayscale(0, 100), var10.getColor());
               GlStateManager.color(1.0F, 1.0F, 1.0F);
               var33.drawStringWithShadow(var32, (double)(-var14 / 2.0F), (double)-9.5F, -1);
               GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
               RenderUtil.drawCircleOutline(3.0F, 0.0F, 4.0F, 3, var10.getColor());
               RenderUtil.drawCircleOutline(3.0F, 0.0F, 3.0F, 3, var10.getColor());
               RenderUtil.drawCircleOutline(3.0F, 0.0F, 2.0F, 3, var10.getColor());
               RenderUtil.drawCircleOutline(3.0F, 0.0F, 1.0F, 3, var10.getColor());
               GlStateManager.popMatrix();
            } else if ((Boolean)((Setting)this.settingMap.get(this.arrowsKey)).getValue()) {
               float var12 = this.computeWaypointAngle(var5, var11[0] / (double)var4.getScaleFactor(), var7, var11[1] / (double)var4.getScaleFactor()) + (float)(var11[2] > (double)1.0F ? 180 : 0);
               double var13 = var4.getScaledWidth_double() / (double)2.0F - (double)20.0F;
               double var15 = var4.getScaledHeight_double() / (double)2.0F - (double)20.0F;
               double var17 = var13 * ((double)Math.min(((Number)((Setting)this.settingMap.get(this.radiusKey)).getValue()).intValue(), 100) / (double)100.0F);
               double var19 = var15 * ((double)Math.min(((Number)((Setting)this.settingMap.get(this.radiusKey)).getValue()).intValue(), 100) / (double)100.0F);
               double var21 = Math.sqrt((double)1.0F / ((double)1.0F / (var17 * var17) + Math.pow(Math.tan(Math.toRadians((double)var12)), (double)2.0F) / (var19 * var19)));
               double var23 = Math.tan(Math.toRadians((double)var12)) * var21;
               float var25 = MathHelper.wrapAngleTo180_float(var12 + 90.0F);
               if (var25 < 0.0F) {
                  var21 = -var21;
                  if (var25 > -180.0F) {
                     var23 = -var23;
                  }
               }

               GlStateManager.pushMatrix();
               GlStateManager.translate(var21 + var5, var23 + var7, (double)0.0F);
               GlStateManager.rotate(var12, 0.0F, 0.0F, 1.0F);
               GlStateManager.scale(1.5F, 1.0F, 1.0F);
               if (this.isExpanding && this.smoothTransition.getIntValue() >= 300.0F) {
                  this.isExpanding = false;
               } else if (!this.isExpanding && this.smoothTransition.getIntValue() <= 25.0F) {
                  this.isExpanding = true;
               }

               this.smoothTransition.update(this.isExpanding ? 300.0F : 25.0F, 3);
               int var26 = (int)this.smoothTransition.getIntValue();
               if (var26 > 255) {
                  var26 = 255;
               } else if (var26 < 0) {
                  var26 = 0;
               }

               int var28 = var10.getColor() >> 16 & 255;
               int var29 = var10.getColor() >> 8 & 255;
               int var30 = var10.getColor() & 255;
               int var31 = ColorUtil.toArgb(var28, var29, var30, var26);
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 6.0F, 3, ColorUtil.grayscale(0, var26));
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 5.0F, 3, var31);
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 4.0F, 3, var31);
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 3.0F, 3, var31);
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 2.0F, 3, var31);
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 1.0F, 3, var31);
               RenderUtil.drawCircleOutline(0.0F, 0.0F, 0.0F, 3, var31);
               GlStateManager.popMatrix();
            }
         }

         GlStateManager.popMatrix();
      }

   }

   public double[] computeValArray(double var1, double var3) {
      return null;
   }

   public void applyFovScale() {
      float var1 = 1.0F;
      float var2 = var1 * (mc.gameSettings.fovSetting / (mc.gameSettings.fovSetting * mc.thePlayer.getFovModifier()));
      if (this.fovScale == (double)0.0F || Double.isNaN(this.fovScale)) {
         this.fovScale = (double)var2;
      }

      this.fovScale += ((double)var2 - this.fovScale) / ((double)Minecraft.getDebugFPS() * 0.7);
      var1 = (float)((double)var1 * this.fovScale);
      var1 *= (float)(mc.currentScreen == null && GameSettings.isKeyDown(mc.gameSettings.O1) ? 3 : 1);
      GlStateManager.scale(var1, var1, var1);
   }

   public void updateProjections() {
      projectedWaypoints.clear();

      for(Waypoint var3 : client.util.DecompilerRuntime.<Waypoint>asIterable(Client.waypointManager.getWaypoints())) {
         double var4 = var3.getVec3().xCoord - mc.getRenderManager().viewerPosX;
         double var6 = var3.getVec3().yCoord - mc.getRenderManager().viewerPosY;
         double var8 = var3.getVec3().zCoord - mc.getRenderManager().viewerPosZ;
         var6 += 0.2;
         GlStateBuffers var10;
         if (projectedWaypoints.containsKey(var3)) {
            var10 = (GlStateBuffers)projectedWaypoints.get(var3);
         } else {
            var10 = new GlStateBuffers(new double[4]);
            projectedWaypoints.put(var3, var10);
         }

         this.projectWaypoint(var4, var6, var8, var10);
         if (var10.valArray[0] == (double)-1337.0F) {
            projectedWaypoints.remove(var3);
         }
      }

   }

   public void projectWaypoint(double var1, double var3, double var5, GlStateBuffers var7) {
      GL11.glGetFloat(2982, var7.floatBuffer_2);
      GL11.glGetFloat(2983, var7.floatBuffer_3);
      GL11.glGetInteger(2978, var7.intBuffer);
      boolean var9 = GLU.gluProject((float)var1, (float)var3, (float)var5, var7.floatBuffer_2, var7.floatBuffer_3, var7.intBuffer, var7.floatBuffer);
      if (var9) {
         var7.valArray[0] = (double)var7.floatBuffer.get(0);
         var7.valArray[1] = (double)((float)Display.getHeight() - var7.floatBuffer.get(1));
         var7.valArray[2] = (double)var7.floatBuffer.get(2);
      } else {
         var7.valArray[0] = var7.valArray[1] = var7.valArray[2] = (double)-1337.0F;
      }

   }

   public float computeWaypointAngle(double var1, double var3, double var5, double var7) {
      return (float)Math.toDegrees(Math.atan2(var7 - var5, var3 - var1));
   }

   public boolean matches(double var1, double var3, ScaledResolution var5, Waypoint var6) {
      return var1 > (double)0.0F && var3 > (double)0.0F && var1 < (double)var5.getScaledWidth() && var3 < (double)var5.getScaledHeight();
   }
}
