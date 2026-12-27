package net.minecraft.client.renderer.tileentity;

import client.minecraft.Reflector;
import client.minecraft.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.BlockRendererDispatcher;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureCompass;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class RenderItemFrame extends Render {
   public static final ResourceLocation mapBackgroundTextures = new ResourceLocation("textures/map/map_background.png");
   public final Minecraft mc = Minecraft.getMinecraft();
   public final ModelResourceLocation itemFrameModel = new ModelResourceLocation("item_frame", "normal");
   public final ModelResourceLocation mapModel = new ModelResourceLocation("item_frame", "map");
   public RenderItem itemRenderer;
   public static double V = (double)4096.0F;
   public static final long b = -258781129174155265L;

   public RenderItemFrame(RenderManager var1, RenderItem var2) {
      super(var1);
      this.itemRenderer = var2;
   }

   public void doRender(EntityItemFrame var1, double var2, double var4, double var6, float var8, float var9) {
      GlStateManager.pushMatrix();
      BlockPos var11 = var1.getHangingPosition();
      double var12 = (double)var11.getX() - var1.posX + var2;
      double var14 = (double)var11.getY() - var1.posY + var4;
      double var16 = (double)var11.getZ() - var1.posZ + var6;
      GlStateManager.translate(var12 + (double)0.5F, var14 + (double)0.5F, var16 + (double)0.5F);
      GlStateManager.rotate(180.0F - var1.rotationYaw, 0.0F, 1.0F, 0.0F);
      this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
      BlockRendererDispatcher var18 = this.mc.getBlockRendererDispatcher();
      ModelManager var19 = var18.getBlockModelShapes().getModelManager();
      IBakedModel var20;
      if (var1.getDisplayedItem() != null && var1.getDisplayedItem().getItem() == Items.filled_map) {
         var20 = var19.getModel(this.mapModel);
      } else {
         var20 = var19.getModel(this.itemFrameModel);
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate(-0.5F, -0.5F, -0.5F);
      var18.getBlockModelRenderer().renderModelBrightnessColor(var20, 1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.popMatrix();
      GlStateManager.translate(0.0F, 0.0F, 0.4375F);
      this.renderItem(var1);
      GlStateManager.popMatrix();
      this.renderName(var1, var2 + (double)((float)var1.facingDirection.G() * 0.3F), var4 - (double)0.25F, var6 + (double)((float)var1.facingDirection.m() * 0.3F));
   }

   public ResourceLocation getEntityTexture(EntityItemFrame var1) {
      return null;
   }

   public void renderItem(EntityItemFrame var1) {
      ItemStack var3 = var1.getDisplayedItem();
      if (var3 != null) {
         if (!this.i(var1)) {
            return;
         }

         if (!Config.zoomActive) {
            EntityPlayerSP var4 = this.mc.thePlayer;
            double var5 = var1.getDistanceSq(var4.posX, var4.posY, var4.posZ);
            if (var5 > (double)4096.0F) {
               return;
            }
         }

         EntityItem var13 = new EntityItem(var1.worldObj, (double)0.0F, (double)0.0F, (double)0.0F, var3);
         Item var14 = var13.getEntityItem().getItem();
         var13.getEntityItem().stackSize = 1;
         var13.hoverStart = 0.0F;
         GlStateManager.pushMatrix();
         GlStateManager.disableLighting();
         int var6 = var1.getRotation();
         if (var14 instanceof ItemMap) {
            var6 = var6 % 4 * 2;
         }

         GlStateManager.rotate((float)var6 * 360.0F / 8.0F, 0.0F, 0.0F, 1.0F);
         if (!Reflector.isReflectorConstructor(Reflector.reflectorConstructor_9, new Object[]{var1, this})) {
            if (var14 instanceof ItemMap) {
               this.renderManager.renderEngine.bindTexture(mapBackgroundTextures);
               GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
               float var15 = 0.0078125F;
               GlStateManager.scale(var15, var15, var15);
               GlStateManager.translate(-64.0F, -64.0F, 0.0F);
               MapData var16 = Items.filled_map.getMapData(var13.getEntityItem(), var1.worldObj);
               GlStateManager.translate(0.0F, 0.0F, -1.0F);
               if (var16 != null) {
                  this.mc.entityRenderer.getMapItemRenderer().renderMap(var16, true);
               }
            } else {
               TextureAtlasSprite var7 = null;
               if (var14 == Items.compass) {
                  var7 = this.mc.getTextureMapBlocks().getAtlasSprite(TextureCompass.locationSprite);
                  this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
                  if (var7 instanceof TextureCompass) {
                     TextureCompass var8 = (TextureCompass)var7;
                     double var9 = var8.currentAngle;
                     double var11 = var8.angleDelta;
                     var8.currentAngle = (double)0.0F;
                     var8.angleDelta = (double)0.0F;
                     var8.updateCompass(var1.worldObj, var1.posX, var1.posZ, (double)MathHelper.wrapAngleTo180_float((float)(180 + var1.facingDirection.getHorizontalIndex() * 90)), false, true);
                     var8.currentAngle = var9;
                     var8.angleDelta = var11;
                  } else {
                     var7 = null;
                  }
               }

               GlStateManager.scale(0.5F, 0.5F, 0.5F);
               if (!this.itemRenderer.shouldRenderItemIn3D(var13.getEntityItem()) || var14 instanceof ItemSkull) {
                  GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
               }

               GlStateManager.pushAttrib();
               RenderHelper.enableStandardItemLighting();
               this.itemRenderer.renderItem(var13.getEntityItem(), ItemCameraTransforms$TransformType.FIXED);
               RenderHelper.disableStandardItemLighting();
               GlStateManager.popAttrib();
               if (var7 != null && var7.getFrameCount() > 0) {
                  var7.updateAnimation();
               }
            }
         }

         GlStateManager.enableLighting();
         GlStateManager.popMatrix();
      }

   }

   public void renderName(EntityItemFrame var1, double var2, double var4, double var6) {
      if (Minecraft.isGuiEnabled() && var1.getDisplayedItem() != null && var1.getDisplayedItem().hasDisplayName() && this.renderManager.pointedEntity == var1) {
         float var9 = 1.6F;
         float var10 = 0.016666668F * var9;
         double var11 = var1.getDistanceSqToEntity(this.renderManager.livingPlayer);
         float var13 = var1.isSneaking() ? 32.0F : 64.0F;
         if (var11 < (double)(var13 * var13)) {
            String var14 = var1.getDisplayedItem().getDisplayName();
            if (var1.isSneaking()) {
               FontRenderer var15 = this.getFontRendererFromRenderManager();
               GlStateManager.pushMatrix();
               GlStateManager.translate((float)var2 + 0.0F, (float)var4 + var1.height + 0.5F, (float)var6);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               RenderManager var10000 = this.renderManager;
               GlStateManager.rotate(-RenderManager.j, 0.0F, 1.0F, 0.0F);
               var10000 = this.renderManager;
               GlStateManager.rotate(RenderManager.e, 1.0F, 0.0F, 0.0F);
               GlStateManager.scale(-var10, -var10, var10);
               GlStateManager.disableLighting();
               GlStateManager.translate(0.0F, 0.25F / var10, 0.0F);
               GlStateManager.depthMask(false);
               GlStateManager.enableBlend();
               GlStateManager.blendFunc(770, 771);
               Tessellator var16 = Tessellator.getInstance();
               WorldRenderer var17 = var16.getWorldRenderer();
               int var18 = var15.getStringWidthCached(var14) / 2;
               GlStateManager.disableTexture2D();
               var17.begin(7, DefaultVertexFormats.POSITION_COLOR);
               var17.pos((double)(-var18 - 1), (double)-1.0F, (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
               var17.pos((double)(-var18 - 1), (double)8.0F, (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
               var17.pos((double)(var18 + 1), (double)8.0F, (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
               var17.pos((double)(var18 + 1), (double)-1.0F, (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
               var16.draw();
               GlStateManager.enableTexture2D();
               GlStateManager.depthMask(true);
               var15.drawStringWithShadow(var14, (float)(-var15.getStringWidthCached(var14) / 2), 0.0F, (int)b);
               GlStateManager.enableLighting();
               GlStateManager.disableBlend();
               GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
               GlStateManager.popMatrix();
            } else {
               this.renderLivingLabel(var1, var14, var2, var4, var6, 64);
            }
         }
      }

   }

   public boolean i(EntityItemFrame var1) {
      if (Shaders.isShadowPass) {
         return false;
      } else {
         if (!Config.zoomActive) {
            Entity var2 = this.mc.getRenderViewEntity();
            double var3 = var1.getDistanceSq(var2.posX, var2.posY, var2.posZ);
            if (var3 > V) {
               return false;
            }
         }

         return true;
      }
   }

   public static void j() {
      Minecraft var0 = Config.getMinecraft();
      double var1 = (double)Config.clamp(var0.gameSettings.fovSetting, 1.0F, 120.0F);
      double var3 = Math.max((double)6.0F * (double)var0.displayHeight / var1, (double)16.0F);
      V = var3 * var3;
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityItemFrame)var1);
   }

   public void renderName(Entity var1, double var2, double var4, double var6) {
      this.renderName((EntityItemFrame)var1, var2, var4, var6);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityItemFrame)var1, var2, var4, var6, var8, var9);
   }

   static {
      V = (double)4096.0F;
   }
}
