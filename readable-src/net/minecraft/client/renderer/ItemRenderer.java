package net.minecraft.client.renderer;

import client.minecraft.DynamicLights;
import client.minecraft.Reflector;
import client.minecraft.Shaders;
import client.module.combat.KillAura;
import client.util.ColorPalette;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.gta.ZombieAim;
import exhibition.module.impl.other.Animations;
import exhibition.module.impl.render.Chams;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.MapData;
import org.lwjgl.opengl.GL11;

public class ItemRenderer {
   public static final ResourceLocation RES_MAP_BACKGROUND = new ResourceLocation("textures/map/map_background.png");
   public static final ResourceLocation RES_UNDERWATER_OVERLAY = new ResourceLocation("textures/misc/underwater.png");
   public final Minecraft mc;
   public ItemStack itemToRender;
   public float equippedProgress;
   public float W;
   public final RenderManager renderManager;
   public final RenderItem itemRenderer;
   public int equippedItemSlot = -1;
   public static final long c = -3875821325914144769L;

   public ItemRenderer(Minecraft var1) {
      this.mc = var1;
      this.renderManager = var1.getRenderManager();
      this.itemRenderer = var1.getRenderItem();
   }

   public void renderItem(EntityLivingBase var1, ItemStack var2, ItemCameraTransforms$TransformType var3) {
      if (var2 != null) {
         Item var4 = var2.getItem();
         Block var5 = Block.getBlockFromItem(var4);
         GlStateManager.pushMatrix();
         if (this.itemRenderer.shouldRenderItemIn3D(var2)) {
            GlStateManager.scale(2.0F, 2.0F, 2.0F);
            if (this.isBlockTranslucent(var5) && (!Config.isShaders() || !Shaders.renderItemKeepDepthMask)) {
               GlStateManager.depthMask(false);
            }
         }

         this.itemRenderer.renderItemModelForEntity(var2, var1, var3);
         if (this.isBlockTranslucent(var5)) {
            GlStateManager.depthMask(true);
         }

         GlStateManager.popMatrix();
      }
   }

   public boolean isBlockTranslucent(Block var1) {
      return var1 != null && var1.getBlockLayer() == EnumWorldBlockLayer.TRANSLUCENT;
   }

   public void rotateArroundXAndY(float var1, float var2) {
      GlStateManager.pushMatrix();
      GlStateManager.rotate(var1, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(var2, 0.0F, 1.0F, 0.0F);
      RenderHelper.enableStandardItemLighting();
      GlStateManager.popMatrix();
   }

   public void setLightMapFromPlayer(AbstractClientPlayer var1) {
      int var2 = this.mc.theWorld.getCombinedLight(new BlockPos(var1.posX, var1.posY + var1.getEyeHeight(), var1.posZ), 0);
      if (Config.isDynamicLights()) {
         var2 = DynamicLights.combineEntityLight(this.mc.getRenderViewEntity(), var2);
      }

      float var3 = var2 & (int)c;
      float var4 = var2 >> 16;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, var3, var4);
   }

   public void rotateWithPlayerRotations(EntityPlayerSP var1, float var2) {
      float var3 = var1.prevRenderArmPitch + (var1.renderArmPitch - var1.prevRenderArmPitch) * var2;
      float var4 = var1.prevRenderArmYaw + (var1.renderArmYaw - var1.prevRenderArmYaw) * var2;
      GlStateManager.rotate((var1.rotationPitch - var3) * 0.1F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate((var1.rotationYaw - var4) * 0.1F, 0.0F, 1.0F, 0.0F);
   }

   public float getMapAngleFromPitch(float var1) {
      float var2 = 1.0F - var1 / 45.0F + 0.1F;
      var2 = MathHelper.clamp_float(var2, 0.0F, 1.0F);
      return -MathHelper.cos(var2 * (float) Math.PI) * 0.5F + 0.5F;
   }

   public void renderRightArm(RenderPlayer var1) {
      GlStateManager.pushMatrix();
      GlStateManager.rotate(54.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(64.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(-62.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.translate(0.25F, -0.85F, 0.75F);
      var1.g(this.mc.thePlayer);
      GlStateManager.popMatrix();
   }

   public void renderLeftArm(RenderPlayer var1) {
      GlStateManager.pushMatrix();
      GlStateManager.rotate(92.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(45.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(41.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.translate(-0.3F, -1.1F, 0.45F);
      var1.l(this.mc.thePlayer);
      GlStateManager.popMatrix();
   }

   public void renderPlayerArms(AbstractClientPlayer var1) {
      this.mc.getTextureManager().bindTexture(var1.getLocationSkin());
      Render var2 = this.renderManager.getEntityRenderObject(this.mc.thePlayer);
      RenderPlayer var3 = (RenderPlayer)var2;
      if (!var1.isInvisible()) {
         GlStateManager.disableCull();
         this.renderRightArm(var3);
         this.renderLeftArm(var3);
         GlStateManager.enableCull();
      }
   }

   public void renderItemMap(AbstractClientPlayer var1, float var2, float var3, float var4) {
      float var5 = -0.4F * MathHelper.sin(MathHelper.sqrt_float(var4) * (float) Math.PI);
      float var6 = 0.2F * MathHelper.sin(MathHelper.sqrt_float(var4) * (float) Math.PI * 2.0F);
      float var7 = -0.2F * MathHelper.sin(var4 * (float) Math.PI);
      GlStateManager.translate(var5, var6, var7);
      float var8 = this.getMapAngleFromPitch(var2);
      GlStateManager.translate(0.0F, 0.04F, -0.72F);
      GlStateManager.translate(0.0F, var3 * -1.2F, 0.0F);
      GlStateManager.translate(0.0F, var8 * -0.5F, 0.0F);
      GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var8 * -85.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(0.0F, 1.0F, 0.0F, 0.0F);
      this.renderPlayerArms(var1);
      float var9 = MathHelper.sin(var4 * var4 * (float) Math.PI);
      float var10 = MathHelper.sin(MathHelper.sqrt_float(var4) * (float) Math.PI);
      GlStateManager.rotate(var9 * -20.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var10 * -20.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(var10 * -80.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(0.38F, 0.38F, 0.38F);
      GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(180.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(0.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(-1.0F, -1.0F, 0.0F);
      GlStateManager.scale(0.015625F, 0.015625F, 0.015625F);
      this.mc.getTextureManager().bindTexture(RES_MAP_BACKGROUND);
      Tessellator var11 = Tessellator.getInstance();
      WorldRenderer var12 = var11.getWorldRenderer();
      GL11.glNormal3f(0.0F, 0.0F, -1.0F);
      var12.begin(7, DefaultVertexFormats.POSITION_TEX);
      var12.pos(-7.0, 135.0, 0.0).tex(0.0, 1.0).w();
      var12.pos(135.0, 135.0, 0.0).tex(1.0, 1.0).w();
      var12.pos(135.0, -7.0, 0.0).tex(1.0, 0.0).w();
      var12.pos(-7.0, -7.0, 0.0).tex(0.0, 0.0).w();
      var11.draw();
      MapData var13 = Items.filled_map.getMapData(this.itemToRender, this.mc.theWorld);
      if (var13 != null) {
         this.mc.entityRenderer.getMapItemRenderer().renderMap(var13, false);
      }
   }

   public void renderPlayerArm(AbstractClientPlayer var1, float var2, float var3) {
      float var5 = -0.3F * MathHelper.sin(MathHelper.sqrt_float(var3) * (float) Math.PI);
      float var6 = 0.4F * MathHelper.sin(MathHelper.sqrt_float(var3) * (float) Math.PI * 2.0F);
      float var7 = -0.4F * MathHelper.sin(var3 * (float) Math.PI);
      GlStateManager.translate(var5, var6, var7);
      GlStateManager.translate(0.64000005F, -0.6F, -0.71999997F);
      GlStateManager.translate(0.0F, var2 * -0.6F, 0.0F);
      GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
      float var8 = MathHelper.sin(var3 * var3 * (float) Math.PI);
      float var9 = MathHelper.sin(MathHelper.sqrt_float(var3) * (float) Math.PI);
      GlStateManager.rotate(var9 * 70.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var8 * -20.0F, 0.0F, 0.0F, 1.0F);
      this.mc.getTextureManager().bindTexture(var1.getLocationSkin());
      GlStateManager.translate(-1.0F, 3.6F, 3.5F);
      GlStateManager.rotate(120.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(200.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(-135.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.scale(1.0F, 1.0F, 1.0F);
      GlStateManager.translate(5.6F, 0.0F, 0.0F);
      Render var10 = this.renderManager.getEntityRenderObject(this.mc.thePlayer);
      GlStateManager.disableCull();
      RenderPlayer var11 = (RenderPlayer)var10;
      Chams var12 = (Chams)Client.getModuleManager().getObjectForClass(Chams.class);
      if (var12.isHandRenderEnabled()) {
         GL11.glPushMatrix();
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         if ((Boolean)((Setting)var12.getSettingMap().get("FLAT")).getValue()) {
            GlStateManager.disableLighting();
            GL11.glDisable(2896);
         }

         if (((ModeSetting)var12.computeSetting("COLOR").getValue()).getText_2().equalsIgnoreCase("Rainbow")) {
            var12.applyColor();
         } else {
            RenderUtil.applyColor(ColorPalette.getColorRGBA_3().toArgb());
         }

         var11.g(this.mc.thePlayer);
         if ((Boolean)((Setting)var12.getSettingMap().get("FLAT")).getValue()) {
            GlStateManager.enableLighting();
         }

         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      } else if (!var1.isInvisible()) {
         GlStateManager.disableCull();
         var11.g(this.mc.thePlayer);
         GlStateManager.enableCull();
      }

      GlStateManager.enableCull();
   }

   public void doItemUsedTransformations(float var1) {
      float var2 = -0.4F * MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
      float var3 = 0.2F * MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI * 2.0F);
      float var4 = -0.2F * MathHelper.sin(var1 * (float) Math.PI);
      GlStateManager.translate(var2, var3, var4);
   }

   public void performDrinking(AbstractClientPlayer var1, float var2) {
      float var3 = var1.getItemInUseCount() - var2 + 1.0F;
      float var4 = var3 / this.itemToRender.getMaxItemUseDuration();
      float var5 = MathHelper.abs(MathHelper.cos(var3 / 4.0F * (float) Math.PI) * 0.1F);
      if (var4 >= 0.8F) {
         var5 = 0.0F;
      }

      GlStateManager.translate(0.0F, var5, 0.0F);
      float var6 = 1.0F - (float)Math.pow(var4, 27.0);
      GlStateManager.translate(var6 * 0.6F, var6 * -0.5F, var6 * 0.0F);
      GlStateManager.rotate(var6 * 90.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var6 * 10.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(var6 * 30.0F, 0.0F, 0.0F, 1.0F);
   }

   public void transformFirstPersonItem(float var1, float var2) {
      GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
      GlStateManager.translate(0.0F, var1 * -0.6F, 0.0F);
      GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
      float var3 = MathHelper.sin(var2 * var2 * (float) Math.PI);
      float var4 = MathHelper.sin(MathHelper.sqrt_float(var2) * (float) Math.PI);
      GlStateManager.rotate(var3 * -20.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(var4 * -20.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(var4 * -80.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.scale(0.4F, 0.4F, 0.4F);
   }

   public void doBowTransformations(float var1, AbstractClientPlayer var2) {
      GlStateManager.rotate(-18.0F, 0.0F, 0.0F, 1.0F);
      GlStateManager.rotate(-12.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-8.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.translate(-0.9F, 0.2F, 0.0F);
      float var3 = this.itemToRender.getMaxItemUseDuration() - (var2.getItemInUseCount() - var1 + 1.0F);
      float var4 = var3 / 20.0F;
      var4 = (var4 * var4 + var4 * 2.0F) / 3.0F;
      if (var4 > 1.0F) {
         var4 = 1.0F;
      }

      if (var4 > 0.1F) {
         float var5 = MathHelper.sin((var3 - 0.1F) * 1.3F);
         float var6 = var4 - 0.1F;
         float var7 = var5 * var6;
         GlStateManager.translate(var7 * 0.0F, var7 * 0.01F, var7 * 0.0F);
      }

      GlStateManager.translate(var4 * 0.0F, var4 * 0.0F, var4 * 0.1F);
      GlStateManager.scale(1.0F, 1.0F, 1.0F + var4 * 0.2F);
   }

   public void doBlockTransformations() {
      GlStateManager.translate(-0.5F, 0.2F, 0.0F);
      GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
      GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
      GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);
   }

   public void renderItemInFirstPerson(float var1) {
      if (!Config.isShaders() || !Shaders.isSkipRenderHand()) {
         float var3 = 1.0F - (this.W + (this.equippedProgress - this.W) * var1);
         EntityPlayerSP var4 = this.mc.thePlayer;
         float var5 = var4.getSwingProgress(var1);
         float var6 = var4.prevRotationPitch + (var4.rotationPitch - var4.prevRotationPitch) * var1;
         float var7 = var4.prevRotationYaw + (var4.rotationYaw - var4.prevRotationYaw) * var1;
         this.rotateArroundXAndY(var6, var7);
         this.setLightMapFromPlayer(var4);
         this.rotateWithPlayerRotations(var4, var1);
         GlStateManager.enableRescaleNormal();
         GlStateManager.pushMatrix();
         boolean var8 = (Client.getModuleManager().isClass(Aimbot.class) || Client.getModuleManager().isClass(ZombieAim.class))
            && this.itemToRender != null
            && this.itemToRender.isItemStackDamageable();
         KillAura var9 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
         if (this.itemToRender == null) {
            if (!var4.isInvisible()) {
               this.renderPlayerArm(var4, var3, var5);
            }
         } else {
            EnumAction var10 = EnumAction.NONE;
            if (this.itemToRender.getItem() instanceof ItemMap) {
               this.renderItemMap(var4, var6, var3, var5);
            } else if (var4.getItemInUseCount() > 0) {
               var10 = this.itemToRender.getItemUseAction();
               switch (ItemRenderer$1.$SwitchMap$net$minecraft$item$EnumAction[var10.ordinal()]) {
                  case 1:
                     this.transformFirstPersonItem(var3, 0.0F);
                     break;
                  case 2:
                  case 3:
                     this.performDrinking(var4, var1);
                     this.transformFirstPersonItem(var3, var5);
                     break;
                  case 4:
                     this.o(var5, var3);
                     break;
                  case 5:
                     this.transformFirstPersonItem(var3, var5);
                     this.doBowTransformations(var1, var4);
               }
            } else if (var9.isEnabled() && var9.isBlockingActive()) {
               var10 = EnumAction.BLOCK;
               this.o(var5, var3);
            } else if (var8) {
               if (!this.itemToRender.isItemDamaged()) {
                  GlStateManager.translate(0.56F, -0.52F, -0.91999996F);
                  if (this.itemToRender.getItem().isFull3D() && Item.getIdFromItem(this.itemToRender.getItem()) == 290) {
                     GlStateManager.translate(-0.3, 0.25, -0.21999997F);
                     GlStateManager.rotate(85.0F, 0.0F, 0.0F, 1.0F);
                  }

                  GlStateManager.translate(this.equippedProgress * -0.02F, this.equippedProgress * 0.02F, this.equippedProgress * 0.15F);
                  if (this.itemToRender.getItem().isFull3D() && Item.getIdFromItem(this.itemToRender.getItem()) == 290) {
                     GlStateManager.rotate(this.equippedProgress * 8.0F, 1.0F, 0.0F, 0.0F);
                  }

                  GlStateManager.rotate(this.equippedProgress * 1.0F, 1.0F, 0.0F, 0.0F);
                  GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
                  GlStateManager.scale(0.4F, 0.4F, 0.4F);
               } else {
                  GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);
                  this.transformFirstPersonItem(0.0F, 0.0F);
               }
            } else {
               this.doItemUsedTransformations(var5);
               this.transformFirstPersonItem(var3, var5);
            }

            this.renderItem(var4, this.itemToRender, ItemCameraTransforms$TransformType.FIRST_PERSON);
         }

         GlStateManager.popMatrix();
         GlStateManager.disableRescaleNormal();
         RenderHelper.disableStandardItemLighting();
      }
   }

   public void o(float var1, float var2) {
      Animations var4 = (Animations)((Animations)Client.getModuleManager().getObjectForClass(Animations.class)).getModule();
      switch (var4.getModeName()) {
         case "Swing":
            this.transformFirstPersonItem(var2 / 2.0F, var1);
            this.doBlockTransformations();
            break;
         case "E":
            this.transformFirstPersonItem(var2 / 2.5F, 0.0F);
            float var14 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.translate(-0.1, 0.075, -0.1);
            GlStateManager.translate(0.0, -var14 * 0.1, 0.0);
            GlStateManager.rotate(var14 * 30.0F, -0.5F, 0.0F, 0.0F);
            this.doBlockTransformations();
            break;
         case "Swack":
            this.transformFirstPersonItem(var2 / 2.0F, 0.0F);
            float var13 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.translate(0.0, var13 * 0.4, -var13 * 0.1);
            GlStateManager.rotate(var13 * 25.0F, -0.5F, 0.0F, 1.0F);
            this.doBlockTransformations();
            break;
         case "Swung":
            this.transformFirstPersonItem(var2 / 2.0F, 0.0F);
            float var12 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.rotate(var12 * 15.0F, 0.0F, -1.0F, 0.0F);
            this.doBlockTransformations();
            break;
         case "Swong":
            this.transformFirstPersonItem(var2 / 2.0F, 0.0F);
            float var11 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.rotate(-var11 * 60.0F / 2.0F, var11 / 2.0F, -0.0F, 9.0F);
            GlStateManager.rotate(-var11 * 50.0F, 1.0F, var11 / 2.0F, -0.0F);
            this.doBlockTransformations();
            break;
         case "Swonk":
            this.transformFirstPersonItem(var2 / 2.0F, 0.0F);
            float var10 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.rotate(var10 * 30.0F / 1.75F, -var10, -0.0F, 9.0F);
            this.doBlockTransformations();
            break;
         case "Swang":
            this.transformFirstPersonItem(var2 / 2.0F, var1);
            float var9 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.rotate(var9 * 30.0F / 2.0F, -var9, -0.0F, 9.0F);
            GlStateManager.rotate(var9 * 40.0F, 1.0F, -var9 / 2.0F, -0.0F);
            this.doBlockTransformations();
            break;
         case "Swank":
            this.transformFirstPersonItem(var2 / 2.0F, var1);
            float var8 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.rotate(var8 * 30.0F, -var8, -0.0F, 9.0F);
            GlStateManager.rotate(var8 * 40.0F, 1.0F, -var8, -0.0F);
            this.doBlockTransformations();
            break;
         case "Slide":
            GlStateManager.translate(0.0F, 0.18F, 0.0F);
            this.transformFirstPersonItem(0.0F, 0.0F);
            float var7 = MathHelper.sin(MathHelper.sqrt_float(var1) * (float) Math.PI);
            GlStateManager.rotate(-var7 * 70.0F / 2.0F, -8.0F, -0.0F, 9.0F);
            GlStateManager.rotate(-var7 * 70.0F, 1.0F, -0.4F, -0.0F);
            this.doBlockTransformations();
            break;
         case "1.7":
            GlStateManager.translate(0.0F, 0.0F, 0.0F);
            this.transformFirstPersonItem(var2, var1);
            this.doBlockTransformations();
            break;
         case "1.8 (Loser)":
            this.transformFirstPersonItem(var2 / 2.0F, 0.0F);
            this.doBlockTransformations();
      }

      GL11.glTranslated(
         ((Number)Animations.x.getValue()).floatValue(), ((Number)Animations.y.getValue()).floatValue(), ((Number)Animations.z.getValue()).floatValue()
      );
   }

   public void renderOverlays(float var1) {
      GlStateManager.disableAlpha();
      if (this.mc.thePlayer.isEntityInsideOpaqueBlock()) {
         IBlockState var3 = this.mc.theWorld.getBlockState(new BlockPos(this.mc.thePlayer));
         BlockPos var4 = new BlockPos(this.mc.thePlayer);
         EntityPlayerSP var5 = this.mc.thePlayer;

         for (int var6 = 0; var6 < 8; var6++) {
            double var7 = var5.posX + ((var6 >> 0) % 2 - 0.5F) * var5.width * 0.8F;
            double var9 = var5.posY + ((var6 >> 1) % 2 - 0.5F) * 0.1F;
            double var11 = var5.posZ + ((var6 >> 2) % 2 - 0.5F) * var5.width * 0.8F;
            BlockPos var13 = new BlockPos(var7, var9 + var5.getEyeHeight(), var11);
            IBlockState var14 = this.mc.theWorld.getBlockState(var13);
            if (var14.getBlock().isVisuallyOpaque()) {
               var3 = var14;
               var4 = var13;
            }
         }

         if (var3.getBlock().getRenderType() != -1) {
            Object var15 = Reflector.getObjectForReflectorField(Reflector.reflectorField_21);
            if (!Reflector.isReflectorMethod(Reflector.reflectorMethod_41, new Object[]{this.mc.thePlayer, var1, var15, var3, var4})) {
               this.renderBlockInHand(var1, this.mc.getBlockRendererDispatcher().getBlockModelShapes().getTexture(var3));
            }
         }
      }

      if (!this.mc.thePlayer.isSpectator()) {
         if (this.mc.thePlayer.isInsideOfMaterial(Material.water)
            && !Reflector.isReflectorMethod(Reflector.reflectorMethod_43, new Object[]{this.mc.thePlayer, var1})) {
            this.renderWaterOverlayTexture(var1);
         }

         if (this.mc.thePlayer.isBurning() && !Reflector.isReflectorMethod(Reflector.reflectorMethod_42, new Object[]{this.mc.thePlayer, var1})) {
            this.renderFireInFirstPerson(var1);
         }
      }

      GlStateManager.enableAlpha();
   }

   public void renderBlockInHand(float var1, TextureAtlasSprite var2) {
      this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
      Tessellator var3 = Tessellator.getInstance();
      WorldRenderer var4 = var3.getWorldRenderer();
      float var5 = 0.1F;
      GlStateManager.color(0.1F, 0.1F, 0.1F, 0.5F);
      GlStateManager.pushMatrix();
      float var6 = -1.0F;
      float var7 = 1.0F;
      float var8 = -1.0F;
      float var9 = 1.0F;
      float var10 = -0.5F;
      float var11 = var2.getMinU();
      float var12 = var2.getMaxU();
      float var13 = var2.getMinV();
      float var14 = var2.getMaxV();
      var4.begin(7, DefaultVertexFormats.POSITION_TEX);
      var4.pos(-1.0, -1.0, -0.5).tex(var12, var14).w();
      var4.pos(1.0, -1.0, -0.5).tex(var11, var14).w();
      var4.pos(1.0, 1.0, -0.5).tex(var11, var13).w();
      var4.pos(-1.0, 1.0, -0.5).tex(var12, var13).w();
      var3.draw();
      GlStateManager.popMatrix();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void renderWaterOverlayTexture(float var1) {
      if (!Config.isShaders() || Shaders.isUnderwaterOverlay()) {
         this.mc.getTextureManager().bindTexture(RES_UNDERWATER_OVERLAY);
         Tessellator var2 = Tessellator.getInstance();
         WorldRenderer var3 = var2.getWorldRenderer();
         float var4 = this.mc.thePlayer.getBrightness(var1);
         GlStateManager.color(var4, var4, var4, 0.5F);
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.pushMatrix();
         float var5 = 4.0F;
         float var6 = -1.0F;
         float var7 = 1.0F;
         float var8 = -1.0F;
         float var9 = 1.0F;
         float var10 = -0.5F;
         float var11 = -this.mc.thePlayer.rotationYaw / 64.0F;
         float var12 = this.mc.thePlayer.rotationPitch / 64.0F;
         var3.begin(7, DefaultVertexFormats.POSITION_TEX);
         var3.pos(-1.0, -1.0, -0.5).tex(4.0F + var11, 4.0F + var12).w();
         var3.pos(1.0, -1.0, -0.5).tex(0.0F + var11, 4.0F + var12).w();
         var3.pos(1.0, 1.0, -0.5).tex(0.0F + var11, 0.0F + var12).w();
         var3.pos(-1.0, 1.0, -0.5).tex(4.0F + var11, 0.0F + var12).w();
         var2.draw();
         GlStateManager.popMatrix();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.disableBlend();
      }
   }

   public void renderFireInFirstPerson(float var1) {
      Tessellator var3 = Tessellator.getInstance();
      WorldRenderer var4 = var3.getWorldRenderer();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 0.9F);
      GlStateManager.depthFunc(519);
      GlStateManager.depthMask(false);
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      float var5 = 1.0F;

      for (int var6 = 0; var6 < 2; var6++) {
         GlStateManager.pushMatrix();
         TextureAtlasSprite var7 = this.mc.getTextureMapBlocks().getAtlasSprite("minecraft:blocks/fire_layer_1");
         this.mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         float var8 = var7.getMinU();
         float var9 = var7.getMaxU();
         float var10 = var7.getMinV();
         float var11 = var7.getMaxV();
         float var12 = (0.0F - var5) / 2.0F;
         float var13 = var12 + var5;
         float var14 = 0.0F - var5 / 2.0F;
         float var15 = var14 + var5;
         float var16 = -0.5F;
         GlStateManager.translate(-(var6 * 2 - 1) * 0.24F, -0.3F, 0.0F);
         GlStateManager.rotate((var6 * 2 - 1) * 10.0F, 0.0F, 1.0F, 0.0F);
         var4.begin(7, DefaultVertexFormats.POSITION_TEX);
         var4.L(var7);
         var4.pos(var12, var14, var16).tex(var9, var11).w();
         var4.pos(var13, var14, var16).tex(var8, var11).w();
         var4.pos(var13, var15, var16).tex(var8, var10).w();
         var4.pos(var12, var15, var16).tex(var9, var10).w();
         var3.draw();
         GlStateManager.popMatrix();
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.disableBlend();
      GlStateManager.depthMask(true);
      GlStateManager.depthFunc(515);
   }

   public void updateEquippedItem() {
      this.W = this.equippedProgress;
      EntityPlayerSP var2 = this.mc.thePlayer;
      ItemStack var3 = var2.inventory.getCurrentItem();
      boolean var4 = false;
      if (this.itemToRender != null && var3 != null) {
         if (!this.itemToRender.getIsItemStackEqual(var3)) {
            if (Reflector.reflectorMethod_78.exists()) {
               boolean var5 = Reflector.invokeBoolean(
                  this.itemToRender.getItem(),
                  Reflector.reflectorMethod_78,
                  new Object[]{this.itemToRender, var3, this.equippedItemSlot != var2.inventory.currentItem}
               );
               if (!var5) {
                  this.itemToRender = var3;
                  this.equippedItemSlot = var2.inventory.currentItem;
                  return;
               }
            }

            var4 = true;
         }
      } else if (this.itemToRender == null && var3 == null) {
         var4 = false;
      } else {
         var4 = true;
      }

      float var8 = 0.4F;
      float var6 = var4 ? 0.0F : 1.0F;
      float var7 = MathHelper.clamp_float(var6 - this.equippedProgress, -var8, var8);
      this.equippedProgress += var7;
      if (this.equippedProgress < 0.1F) {
         this.itemToRender = var3;
         this.equippedItemSlot = var2.inventory.currentItem;
         if (Config.isShaders()) {
            Shaders.processItemStack(var3);
         }
      }
   }

   public void a() {
      this.equippedProgress = 0.0F;
   }

   public void q() {
      this.equippedProgress = 0.0F;
   }
}
