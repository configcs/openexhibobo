package exhibition.module.impl.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.management.FriendManager;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderPoint;
import client.util.RenderUtil;
import client.util.ScissorUtil;
import client.util.Setting;
import client.util.SmoothTransition;
import exhibition.module.impl.combat.AntiBot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class Indicators extends Module {
   public Map renderPoints = new HashMap();
   public SmoothTransition smoothTransition = new SmoothTransition(0.0F);
   public String radiusKey = "RADIUS";
   public String invisiblesKey = "INVISIBLES";
   public Setting vischeck = new Setting("VISCHECK", true, "Show only when visible.");
   boolean expanded = true;
   public final RenderPoint renderPoint = new RenderPoint(new double[]{(double)-1337.0F, (double)-1337.0F, (double)-1337.0F, (double)-1337.0F});

   public Indicators(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.radiusKey, new Setting(this.radiusKey, 100, "Radius for indicators.", (double)5.0F, (double)15.0F, (double)100.0F));
      this.settingMap.put(this.invisiblesKey, new Setting(this.invisiblesKey, false, "Show invisibles."));
      this.settingMap.put(this.vischeck.getText(), this.vischeck);
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof Render3DEvent) {
         this.updateRenderPoints();
      } else {
         if (this.expanded && this.smoothTransition.getIntValue() >= 300.0F) {
            this.expanded = false;
         } else if (!this.expanded && this.smoothTransition.getIntValue() <= 25.0F) {
            this.expanded = true;
         }

         this.smoothTransition.update(this.expanded ? 300.0F : 25.0F, 10);
         int var3 = (int)this.smoothTransition.getIntValue();
         if (var3 > 255) {
            var3 = 255;
         } else if (var3 < 0) {
            var3 = 0;
         }

         RenderGuiEvent var4 = (RenderGuiEvent)var1.getEvent();
         ScaledResolution var5 = var4.getScaledResolution();
         double var6 = var5.getScaledWidth_double() / (double)2.0F;
         double var8 = var5.getScaledHeight_double() / (double)2.0F;
         ArrayList var10 = new ArrayList();

         for(Map.Entry var12 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.renderPoints.entrySet())) {
            if (!mc.theWorld.getLoadedEntityList().contains(var12.getKey())) {
               var10.add((Entity)var12.getKey());
            }
         }

         var10.forEach((java.lang.Object p0) -> this.lambda$onEvent$0(((net.minecraft.entity.Entity) p0)));
         GlStateManager.pushMatrix();

         for(Entity var33 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
            boolean var13 = mc.thePlayer.canEntityBeSeen(var33);
            if (var33 instanceof EntityPlayer && !(var33 instanceof EntityPlayerSP) && (!(Boolean)this.vischeck.getValue() || var13)) {
               double[] var14 = ((RenderPoint)this.renderPoints.getOrDefault(var33, this.renderPoint)).valArray;
               if (var14[0] != (double)-1337.0F && !AntiBot.isEntity(var33) && ((Boolean)((Setting)this.settingMap.get(this.invisiblesKey)).getValue() && var33.isInvisible() && !AntiBot.isEntity(var33) || !var33.isInvisible()) && (!this.matches(var14[0] / (double)var5.getScaleFactor(), var14[1] / (double)var5.getScaleFactor(), var5) || var14[2] > (double)1.0F)) {
                  float var15 = this.calculateAngle(var6, var14[0] / (double)var5.getScaleFactor(), var8, var14[1] / (double)var5.getScaleFactor()) + (float)(var14[2] > (double)1.0F ? 180 : 0);
                  double var16 = var5.getScaledWidth_double() / (double)2.0F - (double)20.0F;
                  double var18 = var5.getScaledHeight_double() / (double)2.0F - (double)20.0F;
                  double var20 = var16 * ((double)Math.min(((Number)((Setting)this.settingMap.get(this.radiusKey)).getValue()).intValue(), 100) / (double)100.0F);
                  double var22 = var18 * ((double)Math.min(((Number)((Setting)this.settingMap.get(this.radiusKey)).getValue()).intValue(), 100) / (double)100.0F);
                  double var24 = Math.sqrt((double)1.0F / ((double)1.0F / (var20 * var20) + Math.pow(Math.tan(Math.toRadians((double)var15)), (double)2.0F) / (var22 * var22)));
                  double var26 = Math.tan(Math.toRadians((double)var15)) * var24;
                  float var28 = MathHelper.wrapAngleTo180_float(var15 + 90.0F);
                  if (var28 < 0.0F) {
                     var24 = -var24;
                     if (var28 > -180.0F) {
                        var26 = -var26;
                     }
                  }

                  GlStateManager.pushMatrix();
                  GlStateManager.translate(var24 + var6, var26 + var8, (double)0.0F);
                  GlStateManager.rotate(var15 - 90.0F, 0.0F, 0.0F, 1.0F);
                  int var29 = var13 ? ColorPalette.getColorRGBA_5().toArgb() : ColorPalette.getColorRGBA_6().toArgb();
                  if (FriendManager.isFriend(var33.getName())) {
                     var29 = var13 ? ColorPalette.getColorRGBA_3().toArgb() : ColorPalette.getColorRGBA_4().toArgb();
                  }

                  int var31 = ColorUtil.withAlpha(var29, var3);
                  GL11.glPushMatrix();
                  RenderUtil.begin2D();
                  GL11.glLineWidth(2.5F);
                  RenderUtil.applyColor(ColorUtil.grayscale(0, var3));
                  GL11.glBegin(2);
                  GL11.glVertex2f(-6.5F, -0.5F);
                  GL11.glVertex2f(0.0F, 14.5F);
                  GL11.glVertex2f(6.5F, -0.5F);
                  GL11.glEnd();
                  RenderUtil.applyColor(var31);
                  GL11.glLineWidth(1.0F);
                  ScissorUtil.clearDepthIfEmpty();
                  ScissorUtil.beginScissor();
                  GL11.glBegin(9);
                  GL11.glVertex2f(-6.0F, 0.0F);
                  GL11.glVertex2f(0.0F, 14.0F);
                  GL11.glVertex2f(6.0F, 0.0F);
                  GL11.glEnd();
                  ScissorUtil.applyDepthFunc(513);
                  GL11.glBegin(2);
                  GL11.glVertex2f(-6.0F, 0.0F);
                  GL11.glVertex2f(0.0F, 14.0F);
                  GL11.glVertex2f(6.0F, 0.0F);
                  GL11.glEnd();
                  ScissorUtil.endScissor();
                  GL11.glBegin(9);
                  GL11.glVertex2f(-6.0F, 0.0F);
                  GL11.glVertex2f(0.0F, 14.0F);
                  GL11.glVertex2f(6.0F, 0.0F);
                  GL11.glEnd();
                  RenderUtil.end2D();
                  GL11.glPopMatrix();
                  RenderUtil.applyColor(-1);
                  GlStateManager.popMatrix();
               }
            }
         }

         GlStateManager.popMatrix();
      }

   }

   public void updateRenderPoints() {
      float var2 = mc.timer.renderPartialTicks;

      for(Entity var4 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
         double var5 = var4.lastTickPosX + (var4.posX - var4.lastTickPosX) * (double)var2 - mc.getRenderManager().viewerPosX;
         double var7 = var4.lastTickPosY + (double)1.0F + (var4.posY - var4.lastTickPosY) * (double)var2 - mc.getRenderManager().viewerPosY;
         double var9 = var4.lastTickPosZ + (var4.posZ - var4.lastTickPosZ) * (double)var2 - mc.getRenderManager().viewerPosZ;
         if (var4 instanceof EntityPlayer && var4 != mc.thePlayer) {
            RenderPoint var11;
            if (this.renderPoints.containsKey(var4)) {
               var11 = (RenderPoint)this.renderPoints.get(var4);
            } else {
               var11 = new RenderPoint(new double[4]);
               this.renderPoints.put(var4, var11);
            }

            RenderUtil.projectToRenderPoint(var5, var7, var9, var11);
            if (var11.valArray[0] == (double)-1337.0F) {
               this.renderPoints.remove(var4);
            }
         }
      }

   }

   public float calculateAngle(double var1, double var3, double var5, double var7) {
      return (float)Math.toDegrees(Math.atan2(var7 - var5, var3 - var1));
   }

   public boolean matches(double var1, double var3, ScaledResolution var5) {
      return var1 > (double)0.0F && var3 > (double)0.0F && var1 < (double)var5.getScaledWidth() && var3 < (double)var5.getScaledHeight();
   }

   public void lambda$onEvent$0(Entity var1) {
      this.renderPoints.remove(var1);
   }
}
