package net.minecraft.client.renderer.tileentity;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.EnumFacing;

public class TileEntityItemStackRenderer {
   public static TileEntityItemStackRenderer instance = new TileEntityItemStackRenderer();
   public TileEntityChest f = new TileEntityChest(0);
   public TileEntityChest U = new TileEntityChest(1);
   public TileEntityEnderChest enderChest = new TileEntityEnderChest();
   public TileEntityBanner banner = new TileEntityBanner();
   public TileEntitySkull skull = new TileEntitySkull();

   public void renderByItem(ItemStack var1) {
      if (var1.getItem() == Items.banner) {
         this.banner.setItemValues(var1);
         TileEntityRendererDispatcher.instance.renderTileEntityAt(this.banner, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F);
      } else if (var1.getItem() == Items.skull) {
         GameProfile var3 = null;
         if (var1.hasTagCompound()) {
            NBTTagCompound var4 = var1.getTagCompound();
            if (var4.hasKey("SkullOwner", 10)) {
               var3 = NBTUtil.readGameProfileFromNBT(var4.getCompoundTag("SkullOwner"));
            } else if (var4.hasKey("SkullOwner", 8) && var4.getString("SkullOwner").length() > 0) {
               GameProfile var5 = new GameProfile((UUID)null, var4.getString("SkullOwner"));
               var3 = TileEntitySkull.updateGameprofile(var5);
               var4.removeTag("SkullOwner");
               var4.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), var3));
            }
         }

         if (TileEntitySkullRenderer.instance != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(-0.5F, 0.0F, -0.5F);
            GlStateManager.scale(2.0F, 2.0F, 2.0F);
            GlStateManager.disableCull();
            TileEntitySkullRenderer.instance.renderSkull(0.0F, 0.0F, 0.0F, EnumFacing.UP, 0.0F, var1.getMetadata(), var3, -1);
            GlStateManager.enableCull();
            GlStateManager.popMatrix();
         }
      } else {
         Block var6 = Block.getBlockFromItem(var1.getItem());
         if (var6 == Blocks.ender_chest) {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(this.enderChest, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F);
         } else if (var6 == Blocks.trapped_chest) {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(this.U, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F);
         } else {
            TileEntityRendererDispatcher.instance.renderTileEntityAt(this.f, (double)0.0F, (double)0.0F, (double)0.0F, 0.0F);
         }
      }

   }
}
