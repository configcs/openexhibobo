package net.minecraft.client.renderer.entity;

import client.event.EntityRenderEvent;
import client.event.EventBus;
import client.event.RenderEntityEvent;
import client.minecraft.EmissiveTextures;
import client.minecraft.Reflector;
import client.minecraft.Shaders;
import client.module.misc.Performance;
import client.util.CustomEntityModelLoader;
import com.google.common.collect.Lists;
import exhibition.Client;
import exhibition.module.impl.render.SilentView;
import java.nio.FloatBuffer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelSpider;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Team$EnumVisible;
import net.minecraft.src.Config;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public abstract class RendererLivingEntity extends Render {
   public static final Logger logger = LogManager.getLogger();
   public static final DynamicTexture textureBrightness = new DynamicTexture(16, 16);
   public ModelBase mainModel;
   public FloatBuffer brightnessBuffer = GLAllocation.createDirectFloatBuffer(4);
   public List layerRenderers = Lists.newArrayList();
   public boolean renderOutlines = false;
   public static float NAME_TAG_RANGE = 64.0F;
   public static float NAME_TAG_RANGE_SNEAK = 32.0F;
   public EntityLivingBase m;
   public float e;
   public float F;
   public float U;
   public float i;
   public float j;
   public float G;
   public float u;
   public boolean s;
   public boolean P;
   public static final boolean B = Boolean.getBoolean("animate.model.living");
   public SilentView H;
   public static boolean Q = false;
   public static boolean f = true;

   public RendererLivingEntity(RenderManager var1, ModelBase var2, float var3) {
      super(var1);
      this.mainModel = var2;
      this.shadowSize = var3;
      this.s = this.mainModel instanceof ModelSpider;
   }

   public boolean addLayer(LayerRenderer var1) {
      return this.layerRenderers.add(var1);
   }

   public boolean removeLayer(LayerRenderer var1) {
      return this.layerRenderers.remove(var1);
   }

   public ModelBase getMainModel() {
      return this.mainModel;
   }

   public float interpolateRotation(float var1, float var2, float var3) {
      float var5 = var2 - var1;

      while (var5 < -180.0F) {
         var5 += 360.0F;
      }

      while (var5 >= 180.0F) {
         var5 -= 360.0F;
      }

      return var1 + var3 * var5;
   }

   public void transformHeldFull3DItemLayer() {
   }

   public void doRender(EntityLivingBase var1, double var2, double var4, double var6, float var8, float var9) {
      if (!Reflector.reflectorConstructor_10.exists()
         || !Reflector.isReflectorConstructor(Reflector.reflectorConstructor_10, new Object[]{var1, this, var2, var4, var6})) {
         if (B) {
            var1.limbSwingAmount = 1.0F;
         }

         GlStateManager.pushMatrix();
         boolean var11 = Performance.enabled && (Boolean)Performance.entitybackfacecull.getValue();
         if (var1 instanceof EntityPlayer && Performance.enabled && (Boolean)Performance.playerbackfacecull.getValue()) {
            var11 = true;
         }

         if (var11) {
            GlStateManager.enableCull();
         } else {
            GlStateManager.disableCull();
         }

         this.mainModel.swingProgress = this.getSwingProgress(var1, var9);
         this.mainModel.isRiding = var1.isRiding();
         RenderEntityEvent var12 = (RenderEntityEvent)EventBus.getEventForClass(RenderEntityEvent.class);
         if (Reflector.reflectorMethod_36.exists()) {
            this.mainModel.isRiding = var1.isRiding()
               && var1.ridingEntity != null
               && Reflector.invokeBoolean(var1.ridingEntity, Reflector.reflectorMethod_36, new Object[0]);
         }

         this.mainModel.isChild = var1.isChild();
         if (this.H == null) {
            this.H = (SilentView)Client.getModuleManager().getObjectForClass(SilentView.class);
         }

         boolean var13 = this.H.isSilentRotationActive() && var1 instanceof EntityPlayerSP;

         try {
            float var14 = var1.prevRenderYawOffset;
            float var15 = var1.prevRotationYawHead;
            float var16 = var1.prevRotationPitch;
            if (this.H.lastSilentPitch != -1337.0F && var1 instanceof EntityPlayerSP) {
               var16 = this.H.lastSilentPitch;
               float var17 = MathHelper.wrapAngleTo180_float(var14 - this.H.lastSilentYaw);
               var14 += var17;
               var15 += var17;
            }

            float var27 = var13 ? this.H.interpolateSilentYaw(var9) : this.interpolateRotation(var14, var1.renderYawOffset, var9);
            float var18 = var13 ? this.H.interpolateSilentYaw(var9) : this.interpolateRotation(var15, var1.rotationYawHead, var9);
            float var19 = var18 - var27;
            if (this.mainModel.isRiding && var1.ridingEntity instanceof EntityLivingBase var20) {
               var27 = this.interpolateRotation(var20.prevRenderYawOffset, var20.renderYawOffset, var9);
               var19 = var18 - var27;
               float var21 = MathHelper.wrapAngleTo180_float(var19);
               if (var21 < -85.0F) {
                  var21 = -85.0F;
               }

               if (var21 >= 85.0F) {
                  var21 = 85.0F;
               }

               var27 = var18 - var21;
               if (var21 * var21 > 2500.0F) {
                  var27 += var21 * 0.2F;
               }

               var19 = var18 - var27;
            }

            float var30 = var16 + (var1.rotationPitch - var16) * var9;
            if (var13) {
               var30 = this.H.interpolateSilentPitch(var9);
            }

            this.renderLivingAt(var1, var2, var4, var6);
            float var31 = this.handleRotationFloat(var1, var9);
            this.rotateCorpse(var1, var30, var27, var9);
            GlStateManager.enableRescaleNormal();
            GlStateManager.scale(-1.0F, -1.0F, 1.0F);
            this.preRenderCallback(var1, var9);
            float var22 = 0.0625F;
            GlStateManager.translate(0.0F, -1.5078125F, 0.0F);
            float var23 = var1.q9 + (var1.limbSwingAmount - var1.q9) * var9;
            float var24 = var1.limbSwing - var1.limbSwingAmount * (1.0F - var9);
            if (var1 instanceof EntityPlayer && !Q) {
               var12.dispatch(var1, true, var24, var23, var31, var19, var30, var27, 0.0625F);
               if (var12.isCancelled()) {
                  return;
               }
            }

            if (var1.isChild()) {
               var24 *= 3.0F;
            }

            if (var23 > 1.0F) {
               var23 = 1.0F;
            }

            GlStateManager.enableAlpha();
            this.mainModel.setLivingAnimations(var1, var24, var23, var9);
            this.mainModel.setRotationAngles(var24, var23, var31, var19, var30, 0.0625F, var1);
            if (CustomEntityModelLoader.isEnabled()) {
               this.m = var1;
               this.e = var24;
               this.F = var23;
               this.U = var30;
               this.i = var19;
               this.j = var31;
               this.G = var22;
               this.u = var9;
            }

            if (this.renderOutlines) {
               boolean var32 = this.setScoreTeamColor(var1);
               this.renderModel(var1, var24, var23, var31, var19, var30, 0.0625F);
               if (var32) {
                  this.unsetScoreTeamColor();
               }
            } else {
               boolean var25 = this.setDoRenderBrightness(var1, var9);
               if (EmissiveTextures.isEnabled()) {
                  EmissiveTextures.beginEmissivePass();
               }

               if (this.s) {
                  GlStateManager.pushMatrix();
               }

               this.renderModel(var1, var24, var23, var31, var19, var30, 0.0625F);
               if (this.s) {
                  GlStateManager.popMatrix();
               }

               if (EmissiveTextures.isEnabled()) {
                  if (EmissiveTextures.isEmissiveTextureFound()) {
                     this.s = true;
                     EmissiveTextures.setFullBright();
                     GlStateManager.pushMatrix();
                     this.renderModel(var1, var24, var23, var31, var19, var30, var22);
                     GlStateManager.popMatrix();
                     EmissiveTextures.restoreLightmap();
                  }

                  EmissiveTextures.endEmissivePass();
               }

               if (var25) {
                  this.unsetBrightness();
               }

               GlStateManager.depthMask(true);
               if (!(var1 instanceof EntityPlayer) || !((EntityPlayer)var1).isSpectator()) {
                  this.renderLayers(var1, var24, var23, var9, var31, var19, var30, 0.0625F);
               }
            }

            if (CustomEntityModelLoader.isEnabled()) {
               this.m = null;
            }

            GlStateManager.disableRescaleNormal();
         } catch (Exception var26) {
            logger.error("Couldn't render entity", var26);
         }

         if (f) {
            GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
            GlStateManager.enableTexture2D();
            GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
            GlStateManager.enableCull();
         }

         GlStateManager.popMatrix();
         if (!this.renderOutlines) {
            super.doRender(var1, var2, var4, var6, var8, var9);
         }

         if (Reflector.reflectorConstructor_11.exists()) {
            Reflector.isReflectorConstructor(Reflector.reflectorConstructor_11, new Object[]{var1, this, var2, var4, var6});
         }

         if (!Q) {
            var12.dispatch(var1, false);
         }
      }
   }

   public boolean setScoreTeamColor(EntityLivingBase var1) {
      int var2 = 16777215;
      if (var1 instanceof EntityPlayer) {
         ScorePlayerTeam var3 = (ScorePlayerTeam)var1.getTeam();
         if (var3 != null) {
            String var4 = FontRenderer.getFormatFromString(var3.getColorPrefix());
            if (var4.length() >= 2) {
               var2 = this.getFontRendererFromRenderManager().getColorCode(var4.charAt(1));
            }
         }
      }

      float var6 = (var2 >> 16 & 0xFF) / 255.0F;
      float var7 = (var2 >> 8 & 0xFF) / 255.0F;
      float var5 = (var2 & 0xFF) / 255.0F;
      GlStateManager.disableLighting();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.color(var6, var7, var5, 1.0F);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.disableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      return true;
   }

   public void unsetScoreTeamColor() {
      GlStateManager.enableLighting();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.enableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.enableTexture2D();
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
   }

   public void renderModel(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7) {
      boolean var8 = !var1.isInvisible();
      boolean var9 = !var8 && !var1.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer);
      if (var8 || var9) {
         if (!this.bindEntityTexture(var1)) {
            return;
         }

         if (var9) {
            GlStateManager.pushMatrix();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 0.15F);
            GlStateManager.depthMask(false);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc(770, 771);
            GlStateManager.alphaFunc(516, 0.003921569F);
         }

         this.mainModel.render(var1, var2, var3, var4, var5, var6, var7);
         if (var9) {
            GlStateManager.disableBlend();
            GlStateManager.alphaFunc(516, 0.1F);
            GlStateManager.popMatrix();
            GlStateManager.depthMask(true);
         }
      }
   }

   public boolean setDoRenderBrightness(EntityLivingBase var1, float var2) {
      return this.setBrightness(var1, var2, true);
   }

   public boolean setBrightness(EntityLivingBase var1, float var2, boolean var3) {
      float var5 = var1.getBrightness(var2);
      int var6 = this.getColorMultiplier(var1, var5, var2);
      boolean var7 = (var6 >> 24 & 0xFF) > 0;
      boolean var8 = (var1.hurtTime > 0 || var1.deathTime > 0) && !Q;
      if (!var7 && !var8) {
         return false;
      }

      if (!var7 && !var3) {
         return false;
      }

      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.enableTexture2D();
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.defaultTexUnit);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.g);
      GL11.glTexEnvi(8960, OpenGlHelper.x, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 7681);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.defaultTexUnit);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GlStateManager.enableTexture2D();
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, OpenGlHelper.GL_INTERPOLATE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.GL_CONSTANT);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE2_RGB, OpenGlHelper.GL_CONSTANT);
      GL11.glTexEnvi(8960, OpenGlHelper.x, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND2_RGB, 770);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 7681);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      this.brightnessBuffer.position(0);
      if (var8) {
         this.brightnessBuffer.put(1.0F);
         this.brightnessBuffer.put(0.0F);
         this.brightnessBuffer.put(0.0F);
         this.brightnessBuffer.put(0.3F);
         if (Config.isShaders()) {
            Shaders.setEntityColor(1.0F, 0.0F, 0.0F, 0.3F);
         }
      } else {
         float var9 = (var6 >> 24 & 0xFF) / 255.0F;
         float var10 = (var6 >> 16 & 0xFF) / 255.0F;
         float var11 = (var6 >> 8 & 0xFF) / 255.0F;
         float var12 = (var6 & 0xFF) / 255.0F;
         this.brightnessBuffer.put(var10);
         this.brightnessBuffer.put(var11);
         this.brightnessBuffer.put(var12);
         this.brightnessBuffer.put(1.0F - var9);
         if (Config.isShaders()) {
            Shaders.setEntityColor(var10, var11, var12, 1.0F - var9);
         }
      }

      this.brightnessBuffer.flip();
      GL11.glTexEnv(8960, 8705, this.brightnessBuffer);
      GlStateManager.setActiveTexture(OpenGlHelper.GL_TEXTURE2);
      GlStateManager.enableTexture2D();
      GlStateManager.bindTexture(textureBrightness.getGlTextureId());
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.lightmapTexUnit);
      GL11.glTexEnvi(8960, OpenGlHelper.x, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 7681);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      return true;
   }

   public void unsetBrightness() {
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      GlStateManager.enableTexture2D();
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, OpenGlHelper.defaultTexUnit);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.g);
      GL11.glTexEnvi(8960, OpenGlHelper.x, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, OpenGlHelper.defaultTexUnit);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_ALPHA, OpenGlHelper.g);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_ALPHA, 770);
      GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.x, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, 5890);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, 5890);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.setActiveTexture(OpenGlHelper.GL_TEXTURE2);
      GlStateManager.disableTexture2D();
      GlStateManager.bindTexture(0);
      GL11.glTexEnvi(8960, 8704, OpenGlHelper.GL_COMBINE);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_RGB, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.x, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND1_RGB, 768);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_RGB, 5890);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE1_RGB, OpenGlHelper.GL_PREVIOUS);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_COMBINE_ALPHA, 8448);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_OPERAND0_ALPHA, 770);
      GL11.glTexEnvi(8960, OpenGlHelper.GL_SOURCE0_ALPHA, 5890);
      GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
      if (Config.isShaders()) {
         Shaders.setEntityColor(0.0F, 0.0F, 0.0F, 0.0F);
      }
   }

   public void renderLivingAt(EntityLivingBase var1, double var2, double var4, double var6) {
      GlStateManager.translate((float)var2, (float)var4, (float)var6);
   }

   public void rotateCorpse(EntityLivingBase var1, float var2, float var3, float var4) {
      GlStateManager.rotate(180.0F - var3, 0.0F, 1.0F, 0.0F);
      if (var1.deathTime > 0) {
         float var6 = (var1.deathTime + var4 - 1.0F) / 20.0F * 1.6F;
         var6 = MathHelper.sqrt_float(var6);
         if (var6 > 1.0F) {
            var6 = 1.0F;
         }

         GlStateManager.rotate(var6 * this.getDeathMaxRotation(var1), 0.0F, 0.0F, 1.0F);
      } else {
         String var8 = EnumChatFormatting.getTextWithoutFormattingCodes(var1.getName());
         if (var8 != null
            && (var8.equals("Dinnerbone") || var8.equals("Grumm"))
            && (!(var1 instanceof EntityPlayer) || ((EntityPlayer)var1).isWearing(EnumPlayerModelParts.CAPE))) {
            GlStateManager.translate(0.0F, var1.height + 0.1F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
         }
      }
   }

   public float getSwingProgress(EntityLivingBase var1, float var2) {
      return var1.getSwingProgress(var2);
   }

   public float handleRotationFloat(EntityLivingBase var1, float var2) {
      return var1.ticksExisted + var2;
   }

   public void renderLayers(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      for (LayerRenderer var11 : client.util.DecompilerRuntime.<LayerRenderer>asIterable(this.layerRenderers)) {
         if (!Q) {
            boolean var12 = this.setBrightness(var1, var4, var11.shouldCombineTextures());
            if (EmissiveTextures.isEnabled()) {
               EmissiveTextures.beginEmissivePass();
            }

            if (this.P) {
               GlStateManager.pushMatrix();
            }

            if (f) {
               var11.doRenderLayer(var1, var2, var3, var4, var5, var6, var7, var8);
            }

            if (this.P) {
               GlStateManager.popMatrix();
            }

            if (EmissiveTextures.isEnabled()) {
               if (EmissiveTextures.isEmissiveTextureFound()) {
                  this.P = true;
                  EmissiveTextures.setFullBright();
                  GlStateManager.pushMatrix();
                  var11.doRenderLayer(var1, var2, var3, var4, var5, var6, var7, var8);
                  GlStateManager.popMatrix();
                  EmissiveTextures.restoreLightmap();
               }

               EmissiveTextures.endEmissivePass();
            }

            if (var12) {
               this.unsetBrightness();
            }
         }
      }
   }

   public float getDeathMaxRotation(EntityLivingBase var1) {
      return 90.0F;
   }

   public int getColorMultiplier(EntityLivingBase var1, float var2, float var3) {
      return 0;
   }

   public void preRenderCallback(EntityLivingBase var1, float var2) {
   }

   public void renderName(EntityLivingBase var1, double var2, double var4, double var6) {
      if (!Reflector.reflectorConstructor_12.exists()
         || !Reflector.isReflectorConstructor(Reflector.reflectorConstructor_12, new Object[]{var1, this, var2, var4, var6})) {
         EntityRenderEvent var9 = (EntityRenderEvent)((EntityRenderEvent)EventBus.getEventForClass(EntityRenderEvent.class)).getEvent();
         var9.fire(var1, var2, var4, var6);
         if (var9.isCancelled()) {
            return;
         }

         if (this.canRenderName(var1)) {
            double var10 = var1.getDistanceSqToEntity(this.renderManager.livingPlayer);
            float var12 = var1.isSneaking() ? NAME_TAG_RANGE_SNEAK : NAME_TAG_RANGE;
            if (var10 < var12 * var12) {
               String var13 = var1.getDisplayName().getFormattedText();
               float var14 = 0.02666667F;
               GlStateManager.alphaFunc(516, 0.1F);
               if (var1.isSneaking()) {
                  FontRenderer var15 = this.getFontRendererFromRenderManager();
                  GlStateManager.pushMatrix();
                  GlStateManager.translate((float)var2, (float)var4 + var1.height + 0.5F - (var1.isChild() ? var1.height / 2.0F : 0.0F), (float)var6);
                  GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(-RenderManager.j, 0.0F, 1.0F, 0.0F);
                  GlStateManager.rotate(RenderManager.e, 1.0F, 0.0F, 0.0F);
                  GlStateManager.scale(-0.02666667F, -0.02666667F, 0.02666667F);
                  GlStateManager.translate(0.0F, 9.374999F, 0.0F);
                  GlStateManager.disableLighting();
                  GlStateManager.depthMask(false);
                  GlStateManager.enableBlend();
                  GlStateManager.disableTexture2D();
                  GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
                  int var16 = var15.getStringWidthCached(var13) / 2;
                  Tessellator var17 = Tessellator.getInstance();
                  WorldRenderer var18 = var17.getWorldRenderer();
                  var18.begin(7, DefaultVertexFormats.POSITION_COLOR);
                  var18.pos(-var16 - 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).w();
                  var18.pos(-var16 - 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).w();
                  var18.pos(var16 + 1, 8.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).w();
                  var18.pos(var16 + 1, -1.0, 0.0).color(0.0F, 0.0F, 0.0F, 0.25F).w();
                  var17.draw();
                  GlStateManager.enableTexture2D();
                  GlStateManager.depthMask(true);
                  var15.drawStringWithShadow(var13, -var15.getStringWidthCached(var13) / 2, 0.0F, 553648127);
                  GlStateManager.enableLighting();
                  GlStateManager.disableBlend();
                  GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                  GlStateManager.popMatrix();
               } else {
                  this.renderOffsetLivingLabel(var1, var2, var4 - (var1.isChild() ? var1.height / 2.0F : 0.0), var6, var13, 0.02666667F, var10);
               }
            }
         }

         if (Reflector.reflectorConstructor_13.exists()) {
            Reflector.isReflectorConstructor(Reflector.reflectorConstructor_13, new Object[]{var1, this, var2, var4, var6});
         }
      }
   }

   public boolean canRenderName(EntityLivingBase var1) {
      EntityPlayerSP var2 = Minecraft.getMinecraft().thePlayer;
      if (var1 instanceof EntityPlayer && var1 != var2) {
         Team var3 = var1.getTeam();
         Team var4 = var2.getTeam();
         if (var3 != null) {
            Team$EnumVisible var5 = var3.L();
            switch (RendererLivingEntity$1.$SwitchMap$net$minecraft$scoreboard$Team$EnumVisible[var5.ordinal()]) {
               case 1:
                  return true;
               case 2:
                  return false;
               case 3:
                  return var4 == null || var3.isSameTeam(var4);
               case 4:
                  return var4 == null || !var3.isSameTeam(var4);
               default:
                  return true;
            }
         }
      }

      return Minecraft.isGuiEnabled() && var1 != this.renderManager.livingPlayer && !var1.isInvisibleToPlayer(var2) && var1.riddenByEntity == null;
   }

   public void setRenderOutlines(boolean var1) {
      this.renderOutlines = var1;
   }

   public List t() {
      return this.layerRenderers;
   }

   @Override
   public boolean canRenderName(Entity param1) {
      return this.canRenderName((EntityLivingBase)param1);
   }

   @Override
   public void renderName(Entity param1, double nullx, double nullxx, double nullxxx) {
      this.renderName((EntityLivingBase)param1, nullx, nullxx, nullxxx);
   }

   @Override
   public void doRender(Entity param1, double nullx, double nullxx, double nullxxx, float nullxxxx, float nullxxxxx) {
      this.doRender((EntityLivingBase)param1, nullx, nullxx, nullxxx, nullxxxx, nullxxxxx);
   }

   static {
      int[] var14 = textureBrightness.getTextureData();

      for (int var15 = 0; var15 < 256; var15++) {
         var14[var15] = -1;
      }

      textureBrightness.updateDynamicTexture();
   }
}
