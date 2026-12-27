package net.minecraft.client.renderer.entity.layers;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StringUtils;

public class LayerCustomHead implements LayerRenderer {
   public final ModelRenderer A;

   public LayerCustomHead(ModelRenderer var1) {
      this.A = var1;
   }

   public void doRenderLayer(EntityLivingBase var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
      ItemStack var10 = var1.getCurrentArmor(3);
      if (var10 != null && var10.getItem() != null) {
         Item var11 = var10.getItem();
         Minecraft var12 = Minecraft.getMinecraft();
         GlStateManager.pushMatrix();
         if (var1.isSneaking()) {
            GlStateManager.translate(0.0F, 0.2F, 0.0F);
         }

         boolean var13 = var1 instanceof EntityVillager || var1 instanceof EntityZombie && ((EntityZombie)var1).isVillager();
         if (!var13 && var1.isChild()) {
            float var14 = 2.0F;
            float var15 = 1.4F;
            GlStateManager.scale(var15 / var14, var15 / var14, var15 / var14);
            GlStateManager.translate(0.0F, 16.0F * var8, 0.0F);
         }

         this.A.postRender(0.0625F);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (var11 instanceof ItemBlock) {
            float var18 = 0.625F;
            GlStateManager.translate(0.0F, -0.25F, 0.0F);
            GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
            GlStateManager.scale(var18, -var18, -var18);
            if (var13) {
               GlStateManager.translate(0.0F, 0.1875F, 0.0F);
            }

            var12.getItemRenderer().renderItem(var1, var10, ItemCameraTransforms$TransformType.HEAD);
         } else if (var11 == Items.skull) {
            float var19 = 1.1875F;
            GlStateManager.scale(var19, -var19, -var19);
            if (var13) {
               GlStateManager.translate(0.0F, 0.0625F, 0.0F);
            }

            GameProfile var20 = null;
            if (var10.hasTagCompound()) {
               NBTTagCompound var16 = var10.getTagCompound();
               if (var16.hasKey("SkullOwner", 10)) {
                  var20 = NBTUtil.readGameProfileFromNBT(var16.getCompoundTag("SkullOwner"));
               } else if (var16.hasKey("SkullOwner", 8)) {
                  String var17 = var16.getString("SkullOwner");
                  if (!StringUtils.isNullOrEmpty(var17)) {
                     var20 = TileEntitySkull.updateGameprofile(new GameProfile((UUID)null, var17));
                     var16.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), var20));
                  }
               }
            }

            TileEntitySkullRenderer.instance.renderSkull(-0.5F, 0.0F, -0.5F, EnumFacing.UP, 180.0F, var10.getMetadata(), var20, -1);
         }

         GlStateManager.popMatrix();
      }

   }

   public boolean shouldCombineTextures() {
      return true;
   }
}
