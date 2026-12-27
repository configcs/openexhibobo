package net.minecraft.client.renderer.entity;

import client.event.EntityRenderEvent;
import client.event.EventBus;
import client.minecraft.ModelTextureBinding;
import client.minecraft.Shaders;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public abstract class Render implements ModelTextureBinding {
   public static final ResourceLocation shadowTextures = new ResourceLocation("textures/misc/shadow.png");
   public final RenderManager renderManager;
   public float shadowSize;
   public float shadowOpaque = 1.0F;
   public Class c = null;
   public ResourceLocation E = null;
   public static final long bb = 4904967542960816127L;

   public Render(RenderManager var1) {
      this.renderManager = var1;
   }

   public boolean shouldRender(Entity var1, ICamera var2, double var3, double var5, double var7) {
      AxisAlignedBB var9 = var1.getEntityBoundingBox();
      if (var9.hasNaN() || var9.getAverageEdgeLength() == (double)0.0F) {
         var9 = new AxisAlignedBB(var1.posX - (double)2.0F, var1.posY - (double)2.0F, var1.posZ - (double)2.0F, var1.posX + (double)2.0F, var1.posY + (double)2.0F, var1.posZ + (double)2.0F);
      }

      return var1.isInRangeToRender3d(var3, var5, var7) && (var1.ignoreFrustumCheck || var2.isBoundingBoxInFrustum(var9));
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.renderName(var1, var2, var4, var6);
   }

   public void renderName(Entity var1, double var2, double var4, double var6) {
      if (this.canRenderName(var1)) {
         this.renderLivingLabel(var1, var1.getDisplayName().getFormattedText(), var2, var4, var6, 64);
      }

   }

   public boolean canRenderName(Entity var1) {
      return var1.getAlwaysRenderNameTagForRender() && var1.hasCustomName();
   }

   public void renderOffsetLivingLabel(Entity var1, double var2, double var4, double var6, String var8, float var9, double var10) {
      this.renderLivingLabel(var1, var8, var2, var4, var6, 64);
   }

   public abstract ResourceLocation getEntityTexture(Entity var1);

   public boolean bindEntityTexture(Entity var1) {
      ResourceLocation var2 = this.getEntityTexture(var1);
      if (this.E != null) {
         var2 = this.E;
      }

      if (var2 == null) {
         return false;
      } else {
         this.bindTexture(var2);
         return true;
      }
   }

   public void bindTexture(ResourceLocation var1) {
      this.renderManager.renderEngine.bindTexture(var1);
   }

   public void renderEntityOnFire(Entity var1, double var2, double var4, double var6, float var8) {
      GlStateManager.disableLighting();
      TextureMap var10 = Minecraft.getMinecraft().getTextureMapBlocks();
      TextureAtlasSprite var11 = var10.getAtlasSprite("minecraft:blocks/fire_layer_0");
      TextureAtlasSprite var12 = var10.getAtlasSprite("minecraft:blocks/fire_layer_1");
      GlStateManager.pushMatrix();
      GlStateManager.translate((float)var2, (float)var4, (float)var6);
      float var13 = var1.width * 1.4F;
      GlStateManager.scale(var13, var13, var13);
      Tessellator var14 = Tessellator.getInstance();
      WorldRenderer var15 = var14.getWorldRenderer();
      float var16 = 0.5F;
      float var17 = 0.0F;
      float var18 = var1.height / var13;
      float var19 = (float)(var1.posY - var1.getEntityBoundingBox().minY);
      RenderManager var10000 = this.renderManager;
      GlStateManager.rotate(-RenderManager.j, 0.0F, 1.0F, 0.0F);
      GlStateManager.translate(0.0F, 0.0F, -0.3F + (float)((int)var18) * 0.02F);
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      float var20 = 0.0F;
      int var21 = 0;
      boolean var22 = Config.isTextureFilteringEnhanced();
      if (var22) {
         var15.t(EnumWorldBlockLayer.SOLID);
      }

      var15.begin(7, DefaultVertexFormats.POSITION_TEX);

      while(var18 > 0.0F) {
         TextureAtlasSprite var23 = var21 % 2 == 0 ? var11 : var12;
         var15.L(var23);
         this.bindTexture(TextureMap.locationBlocksTexture);
         float var24 = var23.getMinU();
         float var25 = var23.getMinV();
         float var26 = var23.getMaxU();
         float var27 = var23.getMaxV();
         if (var21 / 2 % 2 == 0) {
            float var28 = var26;
            var26 = var24;
            var24 = var28;
         }

         var15.pos((double)(var16 - var17), (double)(0.0F - var19), (double)var20).tex((double)var26, (double)var27).w();
         var15.pos((double)(-var16 - var17), (double)(0.0F - var19), (double)var20).tex((double)var24, (double)var27).w();
         var15.pos((double)(-var16 - var17), (double)(1.4F - var19), (double)var20).tex((double)var24, (double)var25).w();
         var15.pos((double)(var16 - var17), (double)(1.4F - var19), (double)var20).tex((double)var26, (double)var25).w();
         var18 -= 0.45F;
         var19 -= 0.45F;
         var16 *= 0.9F;
         var20 += 0.03F;
         ++var21;
      }

      var14.draw();
      if (var22) {
         var15.t((EnumWorldBlockLayer)null);
         GlStateManager.rebindTexture();
      }

      GlStateManager.popMatrix();
      GlStateManager.enableLighting();
   }

   public void renderShadow(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      if (!Config.isShaders() || !Shaders.shouldSkipDefaultShadow) {
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         this.renderManager.renderEngine.bindTexture(shadowTextures);
         World var11 = this.getWorldFromRenderManager();
         GlStateManager.depthMask(false);
         float var12 = this.shadowSize;
         if (var1 instanceof EntityLiving) {
            EntityLiving var13 = (EntityLiving)var1;
            var12 *= var13.getRenderSizeModifier();
            if (var13.isChild()) {
               var12 *= 0.5F;
            }
         }

         double var36 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * (double)var9;
         double var15 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * (double)var9;
         double var17 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * (double)var9;
         int var19 = MathHelper.floorDouble(var36 - (double)var12);
         int var20 = MathHelper.floorDouble(var36 + (double)var12);
         int var21 = MathHelper.floorDouble(var15 - (double)var12);
         int var22 = MathHelper.floorDouble(var15);
         int var23 = MathHelper.floorDouble(var17 - (double)var12);
         int var24 = MathHelper.floorDouble(var17 + (double)var12);
         double var25 = var2 - var36;
         double var27 = var4 - var15;
         double var29 = var6 - var17;
         Tessellator var31 = Tessellator.getInstance();
         WorldRenderer var32 = var31.getWorldRenderer();
         var32.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

         for(BlockPos var34 : client.util.DecompilerRuntime.<BlockPos>asIterable(BlockPos.getAllInBoxMutable(new BlockPos(var19, var21, var23), new BlockPos(var20, var22, var24)))) {
            Block var35 = var11.getBlockState(var34.down()).getBlock();
            if (var35.getRenderType() != -1 && var11.getLightFromNeighbors(var34) > 3) {
               this.renderShadowBlock(var35, var2, var4, var6, var34, var8, var12, var25, var27, var29);
            }
         }

         var31.draw();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
         GlStateManager.depthMask(true);
      }

   }

   public World getWorldFromRenderManager() {
      return this.renderManager.worldObj;
   }

   public void renderShadowBlock(Block var1, double var2, double var4, double var6, BlockPos var8, float var9, float var10, double var11, double var13, double var15) {
      if (var1.isFullCube()) {
         Tessellator var17 = Tessellator.getInstance();
         WorldRenderer var18 = var17.getWorldRenderer();
         double var19 = ((double)var9 - (var4 - ((double)var8.getY() + var13)) / (double)2.0F) * (double)0.5F * (double)this.getWorldFromRenderManager().getLightBrightness(var8);
         if (var19 >= (double)0.0F) {
            if (var19 > (double)1.0F) {
               var19 = (double)1.0F;
            }

            double var21 = (double)var8.getX() + var1.getBlockBoundsMinX() + var11;
            double var23 = (double)var8.getX() + var1.getBlockBoundsMaxX() + var11;
            double var25 = (double)var8.getY() + var1.getBlockBoundsMinY() + var13 + (double)0.015625F;
            double var27 = (double)var8.getZ() + var1.getBlockBoundsMinZ() + var15;
            double var29 = (double)var8.getZ() + var1.getBlockBoundsMaxZ() + var15;
            float var31 = (float)((var2 - var21) / (double)2.0F / (double)var10 + (double)0.5F);
            float var32 = (float)((var2 - var23) / (double)2.0F / (double)var10 + (double)0.5F);
            float var33 = (float)((var6 - var27) / (double)2.0F / (double)var10 + (double)0.5F);
            float var34 = (float)((var6 - var29) / (double)2.0F / (double)var10 + (double)0.5F);
            var18.pos(var21, var25, var27).tex((double)var31, (double)var33).color(1.0F, 1.0F, 1.0F, (float)var19).w();
            var18.pos(var21, var25, var29).tex((double)var31, (double)var34).color(1.0F, 1.0F, 1.0F, (float)var19).w();
            var18.pos(var23, var25, var29).tex((double)var32, (double)var34).color(1.0F, 1.0F, 1.0F, (float)var19).w();
            var18.pos(var23, var25, var27).tex((double)var32, (double)var33).color(1.0F, 1.0F, 1.0F, (float)var19).w();
         }
      }

   }

   public static void renderOffsetAABB(AxisAlignedBB var0, double var1, double var3, double var5) {
      GlStateManager.disableTexture2D();
      Tessellator var8 = Tessellator.getInstance();
      WorldRenderer var9 = var8.getWorldRenderer();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      var9.setTranslation(var1, var3, var5);
      var9.begin(7, DefaultVertexFormats.POSITION_NORMAL);
      var9.pos(var0.minX, var0.maxY, var0.minZ).normal(0.0F, 0.0F, -1.0F).w();
      var9.pos(var0.maxX, var0.maxY, var0.minZ).normal(0.0F, 0.0F, -1.0F).w();
      var9.pos(var0.maxX, var0.minY, var0.minZ).normal(0.0F, 0.0F, -1.0F).w();
      var9.pos(var0.minX, var0.minY, var0.minZ).normal(0.0F, 0.0F, -1.0F).w();
      var9.pos(var0.minX, var0.minY, var0.maxZ).normal(0.0F, 0.0F, 1.0F).w();
      var9.pos(var0.maxX, var0.minY, var0.maxZ).normal(0.0F, 0.0F, 1.0F).w();
      var9.pos(var0.maxX, var0.maxY, var0.maxZ).normal(0.0F, 0.0F, 1.0F).w();
      var9.pos(var0.minX, var0.maxY, var0.maxZ).normal(0.0F, 0.0F, 1.0F).w();
      var9.pos(var0.minX, var0.minY, var0.minZ).normal(0.0F, -1.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.minY, var0.minZ).normal(0.0F, -1.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.minY, var0.maxZ).normal(0.0F, -1.0F, 0.0F).w();
      var9.pos(var0.minX, var0.minY, var0.maxZ).normal(0.0F, -1.0F, 0.0F).w();
      var9.pos(var0.minX, var0.maxY, var0.maxZ).normal(0.0F, 1.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.maxY, var0.maxZ).normal(0.0F, 1.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.maxY, var0.minZ).normal(0.0F, 1.0F, 0.0F).w();
      var9.pos(var0.minX, var0.maxY, var0.minZ).normal(0.0F, 1.0F, 0.0F).w();
      var9.pos(var0.minX, var0.minY, var0.maxZ).normal(-1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.minX, var0.maxY, var0.maxZ).normal(-1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.minX, var0.maxY, var0.minZ).normal(-1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.minX, var0.minY, var0.minZ).normal(-1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.minY, var0.minZ).normal(1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.maxY, var0.minZ).normal(1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.maxY, var0.maxZ).normal(1.0F, 0.0F, 0.0F).w();
      var9.pos(var0.maxX, var0.minY, var0.maxZ).normal(1.0F, 0.0F, 0.0F).w();
      var8.draw();
      var9.setTranslation((double)0.0F, (double)0.0F, (double)0.0F);
      GlStateManager.enableTexture2D();
   }

   public void doRenderShadowAndFire(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      if (this.renderManager.options != null) {
         if (this.renderManager.options.entityShadows && this.shadowSize > 0.0F && !var1.isInvisible() && this.renderManager.w()) {
            double var10 = this.renderManager.getDistanceToCamera(var1.posX, var1.posY, var1.posZ);
            float var12 = (float)(((double)1.0F - var10 / (double)256.0F) * (double)this.shadowOpaque);
            if (var12 > 0.0F) {
               this.renderShadow(var1, var2, var4, var6, var12, var9);
            }
         }

         if (var1.canRenderOnFire() && (!(var1 instanceof EntityPlayer) || !((EntityPlayer)var1).isSpectator())) {
            this.renderEntityOnFire(var1, var2, var4, var6, var9);
         }
      }

   }

   public FontRenderer getFontRendererFromRenderManager() {
      return this.renderManager.getFontRenderer();
   }

   public void renderLivingLabel(Entity var1, String var2, double var3, double var5, double var7, int var9) {
      double var10 = var1.getDistanceSqToEntity(this.renderManager.livingPlayer);
      EntityRenderEvent var12 = (EntityRenderEvent)((EntityRenderEvent)EventBus.getEventForClass(EntityRenderEvent.class)).getEvent();
      var12.fire(var1, var3, var5, var7);
      if (!var12.isCancelled()) {
         if (var10 <= (double)(var9 * var9)) {
            FontRenderer var13 = this.getFontRendererFromRenderManager();
            float var14 = 1.6F;
            float var15 = 0.016666668F * var14;
            GlStateManager.pushMatrix();
            GlStateManager.translate((float)var3 + 0.0F, (float)var5 + var1.height + 0.5F, (float)var7);
            GL11.glNormal3f(0.0F, 1.0F, 0.0F);
            RenderManager var10000 = this.renderManager;
            GlStateManager.rotate(-RenderManager.j, 0.0F, 1.0F, 0.0F);
            var10000 = this.renderManager;
            GlStateManager.rotate(RenderManager.e, 1.0F, 0.0F, 0.0F);
            GlStateManager.scale(-var15, -var15, var15);
            GlStateManager.disableLighting();
            GlStateManager.depthMask(false);
            GlStateManager.disableDepth();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
            Tessellator var16 = Tessellator.getInstance();
            WorldRenderer var17 = var16.getWorldRenderer();
            byte var18 = 0;
            if (var2.equals("deadmau5")) {
               var18 = -10;
            }

            int var19 = var13.getStringWidthCached(var2) / 2;
            GlStateManager.disableTexture2D();
            var17.begin(7, DefaultVertexFormats.POSITION_COLOR);
            var17.pos((double)(-var19 - 1), (double)(-1 + var18), (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
            var17.pos((double)(-var19 - 1), (double)(8 + var18), (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
            var17.pos((double)(var19 + 1), (double)(8 + var18), (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
            var17.pos((double)(var19 + 1), (double)(-1 + var18), (double)0.0F).color(0.0F, 0.0F, 0.0F, 0.25F).w();
            var16.draw();
            GlStateManager.enableTexture2D();
            var13.drawStringWithShadow(var2, (float)(-var13.getStringWidthCached(var2) / 2), (float)var18, (int)bb);
            GlStateManager.enableDepth();
            GlStateManager.depthMask(true);
            var13.drawStringWithShadow(var2, (float)(-var13.getStringWidthCached(var2) / 2), (float)var18, -1);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            GlStateManager.popMatrix();
         }

      }
   }

   public RenderManager getRenderManager() {
      return this.renderManager;
   }

   public boolean I() {
      return false;
   }

   public void g(Entity var1, double var2, double var4, double var6, float var8, float var9) {
   }

   public Class getEntityClass() {
      return this.c;
   }

   public void setEntityClass(Class var1) {
      this.c = var1;
   }

   public ResourceLocation getTextureLocation() {
      return this.E;
   }

   public void setTextureLocation(ResourceLocation var1) {
      this.E = var1;
   }

   public static void K(RenderBiped var0, ModelBiped var1) {
      var0.modelBipedMain = var1;
   }
}
