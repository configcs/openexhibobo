package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.event.RenderEntityEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class SilentView extends Module {
   public Setting ghost = new Setting("GHOST", true, "Renders a ghost model of your silent view.");
   public float prevSilentYaw;
   public float silentYaw;
   public float prevSilentPitch;
   public float silentPitch;
   public boolean isSilentRotating = false;
   public float lastSilentYaw = -1337.0F;
   public float lastSilentPitch = -1337.0F;

   public SilentView(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.ghost);
   }

   public Category getCategory() {
      return Category.category_8;
   }

   public void onEnable() {
      if (mc.thePlayer != null) {
         this.prevSilentYaw = mc.thePlayer.rotationYaw;
         this.prevSilentPitch = mc.thePlayer.rotationPitch;
      }

   }

   public void onDisable() {
      this.lastSilentYaw = -1337.0F;
      this.lastSilentPitch = -1337.0F;
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, Render3DEvent.class, RenderEntityEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
         if (var3.isPost() && !var3.isCancelled()) {
            if (var3.getAmount() == mc.thePlayer.rotationYaw && var3.getAmount_2() == mc.thePlayer.rotationPitch) {
               if (this.isSilentRotating) {
                  this.lastSilentYaw = this.silentYaw;
                  this.lastSilentPitch = this.silentPitch;
                  this.isSilentRotating = false;
               } else {
                  this.lastSilentYaw = -1337.0F;
                  this.lastSilentPitch = -1337.0F;
               }

               this.prevSilentYaw = mc.thePlayer.rotationYaw;
               this.prevSilentPitch = mc.thePlayer.rotationPitch;
               this.silentYaw = mc.thePlayer.rotationYaw;
               this.silentPitch = mc.thePlayer.rotationPitch;
            } else {
               this.prevSilentYaw = this.silentYaw;
               this.prevSilentPitch = this.silentPitch;
               this.silentYaw = this.prevSilentYaw + MathHelper.wrapAngleTo180_float(var3.getAmount() - this.prevSilentYaw);
               this.silentPitch = var3.getAmount_2();
               if (this.silentPitch > 360.0F) {
               }

               this.isSilentRotating = true;
            }
         }
      }

      if (var1 instanceof Render3DEvent && (Boolean)this.ghost.getValue() && this.isSilentRotating && mc.gameSettings.thirdPersonView != 0) {
         Render3DEvent var15 = (Render3DEvent)var1.getEvent();
         RenderUtil.begin3D();
         mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
         float var4 = mc.thePlayer.prevRotationYawHead;
         float var5 = mc.thePlayer.rotationYawHead;
         float var6 = mc.thePlayer.prevRenderYawOffset;
         float var7 = mc.thePlayer.renderYawOffset;
         float var8 = mc.thePlayer.prevRotationPitch;
         float var9 = mc.thePlayer.rotationPitch;
         mc.thePlayer.prevRotationYawHead = this.interpolateSilentYaw(var15.partialTicks);
         mc.thePlayer.rotationYawHead = this.interpolateSilentYaw(var15.partialTicks);
         mc.thePlayer.prevRenderYawOffset = this.interpolateSilentYaw(var15.partialTicks);
         mc.thePlayer.renderYawOffset = this.interpolateSilentYaw(var15.partialTicks);
         mc.thePlayer.prevRotationPitch = this.interpolateSilentPitch(var15.partialTicks);
         mc.thePlayer.rotationPitch = this.interpolateSilentPitch(var15.partialTicks);
         RendererLivingEntity.f = false;
         RendererLivingEntity.Q = true;

         try {
            Render var10 = mc.getRenderManager().getEntityRenderObject(mc.thePlayer);
            if (var10 != null && mc.getRenderManager().renderEngine != null && var10 instanceof RenderPlayer) {
               RenderPlayer var11 = (RenderPlayer)var10;
               GL11.glPushMatrix();
               GL11.glDisable(3553);
               GL11.glEnable(3042);
               boolean var12 = false;
               Chams var13 = (Chams)Client.getModuleManager().getObjectForClass(Chams.class);
               if ((Boolean)var13.computeSetting("FLAT").getValue() && GL11.glIsEnabled(2896)) {
                  var12 = true;
                  GL11.glDisable(2896);
               }

               RenderUtil.applyColor(ColorUtil.withAlpha(ColorPalette.getColorRGBA_3().toArgb(), 100));
               RendererLivingEntity.Q = true;
               var11.doRender((AbstractClientPlayer)mc.thePlayer, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F, var15.partialTicks);
               RendererLivingEntity.Q = false;
               GL11.glDisable(3042);
               GL11.glEnable(3553);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               if ((Boolean)var13.computeSetting("FLAT").getValue() && var12) {
                  GL11.glEnable(2896);
               }

               GL11.glPopMatrix();
            }
         } catch (Exception var14) {
         }

         RendererLivingEntity.Q = false;
         RendererLivingEntity.f = true;
         mc.thePlayer.prevRotationYawHead = var4;
         mc.thePlayer.rotationYawHead = var5;
         mc.thePlayer.prevRenderYawOffset = var6;
         mc.thePlayer.renderYawOffset = var7;
         mc.thePlayer.prevRotationPitch = var8;
         mc.thePlayer.rotationPitch = var9;
         RenderUtil.end3D();
      }

      if (var1 instanceof RenderEntityEvent) {
         RenderEntityEvent var16 = (RenderEntityEvent)var1.getEvent();
         if (this.isGhostActive() && var16.getEntityLivingBase() == mc.thePlayer) {
            if (var16.isPreRender()) {
               GL11.glEnable(3042);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F);
            } else {
               GL11.glDisable(3042);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }

   }

   public boolean isGhostActive() {
      return this.isSilentRotating && (Boolean)this.ghost.getValue();
   }

   public boolean isSilentRotationActive() {
      return this.isSilentRotating && !(Boolean)this.ghost.getValue();
   }

   public float interpolateSilentYaw(float var1) {
      return this.prevSilentYaw + (this.silentYaw - this.prevSilentYaw) * var1;
   }

   public float interpolateSilentPitch(float var1) {
      return this.prevSilentPitch + (this.silentPitch - this.prevSilentPitch) * var1;
   }
}
