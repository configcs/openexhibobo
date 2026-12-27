package net.minecraft.item;

import java.util.List;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBanner$EnumBannerPattern;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemBanner extends ItemBlock {
   public ItemBanner() {
      super(Blocks.standing_banner);
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setHasSubtypes(true);
      this.setMaxDamage(0);
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var5 == EnumFacing.DOWN) {
         return false;
      } else if (!var3.getBlockState(var4).getBlock().getMaterial().isSolid()) {
         return false;
      } else {
         var4 = var4.offset(var5);
         if (!var2.canPlayerEdit(var4, var5, var1)) {
            return false;
         } else if (!Blocks.standing_banner.canPlaceBlockAt(var3, var4)) {
            return false;
         } else if (var3.isRemote) {
            return true;
         } else {
            if (var5 == EnumFacing.UP) {
               int var10 = MathHelper.floorDouble((double)((var2.rotationYaw + 180.0F) * 16.0F / 360.0F) + (double)0.5F) & 15;
               var3.setBlockState(var4, Blocks.standing_banner.getDefaultState().withProperty(BlockStandingSign.ROTATION, var10), 3);
            } else {
               var3.setBlockState(var4, Blocks.wall_banner.getDefaultState().withProperty(BlockWallSign.FACING, var5), 3);
            }

            --var1.stackSize;
            TileEntity var12 = var3.getTileEntity(var4);
            if (var12 instanceof TileEntityBanner) {
               ((TileEntityBanner)var12).setItemValues(var1);
            }

            return true;
         }
      }
   }

   public String getItemStackDisplayName(ItemStack var1) {
      String var2 = "item.banner.";
      EnumDyeColor var3 = this.getBaseColor(var1);
      var2 = var2 + var3.I() + ".name";
      return StatCollector.translateToLocal(var2);
   }

   public void addInformation(ItemStack var1, EntityPlayer var2, List var3, boolean var4) {
      NBTTagCompound var6 = var1.getSubCompound("BlockEntityTag", false);
      if (var6 != null && var6.hasKey("Patterns")) {
         NBTTagList var7 = var6.getTagList("Patterns", 10);

         for(int var8 = 0; var8 < var7.tagCount() && var8 < 6; ++var8) {
            NBTTagCompound var9 = var7.getCompoundTagAt(var8);
            EnumDyeColor var10 = EnumDyeColor.byDyeDamage(var9.getInteger("Color"));
            TileEntityBanner$EnumBannerPattern var11 = TileEntityBanner$EnumBannerPattern.getPatternByID(var9.getString("Pattern"));
            if (var11 != null) {
               var3.add(StatCollector.translateToLocal("item.banner." + var11.w() + "." + var10.I()));
            }
         }
      }

   }

   public int getColorFromItemStack(ItemStack var1, int var2) {
      if (var2 == 0) {
         return 16777215;
      } else {
         EnumDyeColor var3 = this.getBaseColor(var1);
         return var3.getMapColor().colorValue;
      }
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      for(EnumDyeColor var8 : EnumDyeColor.values()) {
         NBTTagCompound var9 = new NBTTagCompound();
         TileEntityBanner.setBaseColorAndPatterns(var9, var8.k(), (NBTTagList)null);
         NBTTagCompound var10 = new NBTTagCompound();
         var10.setTag("BlockEntityTag", var9);
         ItemStack var11 = new ItemStack(var1, 1, var8.k());
         var11.setTagCompound(var10);
         var3.add(var11);
      }

   }

   public CreativeTabs getCreativeTab() {
      return CreativeTabs.tabDecorations;
   }

   public EnumDyeColor getBaseColor(ItemStack var1) {
      NBTTagCompound var2 = var1.getSubCompound("BlockEntityTag", false);
      EnumDyeColor var3 = null;
      if (var2 != null && var2.hasKey("Base")) {
         var3 = EnumDyeColor.byDyeDamage(var2.getInteger("Base"));
      } else {
         var3 = EnumDyeColor.byDyeDamage(var1.getMetadata());
      }

      return var3;
   }
}
