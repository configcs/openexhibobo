package net.minecraft.item;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSkull;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemSkull extends Item {
   public static final String[] skullTypes = new String[]{"skeleton", "wither", "zombie", "char", "creeper"};

   public ItemSkull() {
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setMaxDamage(0);
      this.setHasSubtypes(true);
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      if (var5 == EnumFacing.DOWN) {
         return false;
      } else {
         IBlockState var10 = var3.getBlockState(var4);
         Block var11 = var10.getBlock();
         boolean var12 = var11.isReplaceable(var3, var4);
         if (!var12) {
            if (!var3.getBlockState(var4).getBlock().getMaterial().isSolid()) {
               return false;
            }

            var4 = var4.offset(var5);
         }

         if (!var2.canPlayerEdit(var4, var5, var1)) {
            return false;
         } else if (!Blocks.skull.canPlaceBlockAt(var3, var4)) {
            return false;
         } else {
            if (!var3.isRemote) {
               var3.setBlockState(var4, Blocks.skull.getDefaultState().withProperty(BlockSkull.FACING, var5), 3);
               int var13 = 0;
               if (var5 == EnumFacing.UP) {
                  var13 = MathHelper.floorDouble((double)(var2.rotationYaw * 16.0F / 360.0F) + (double)0.5F) & 15;
               }

               TileEntity var14 = var3.getTileEntity(var4);
               if (var14 instanceof TileEntitySkull) {
                  TileEntitySkull var15 = (TileEntitySkull)var14;
                  if (var1.getMetadata() == 3) {
                     GameProfile var16 = null;
                     if (var1.hasTagCompound()) {
                        NBTTagCompound var17 = var1.getTagCompound();
                        if (var17.hasKey("SkullOwner", 10)) {
                           var16 = NBTUtil.readGameProfileFromNBT(var17.getCompoundTag("SkullOwner"));
                        } else if (var17.hasKey("SkullOwner", 8) && var17.getString("SkullOwner").length() > 0) {
                           var16 = new GameProfile((UUID)null, var17.getString("SkullOwner"));
                        }
                     }

                     var15.setPlayerProfile(var16);
                  } else {
                     var15.setType(var1.getMetadata());
                  }

                  var15.setSkullRotation(var13);
                  Blocks.skull.checkWitherSpawn(var3, var4, var15);
               }

               --var1.stackSize;
            }

            return true;
         }
      }
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      for(int var5 = 0; var5 < skullTypes.length; ++var5) {
         var3.add(new ItemStack(var1, 1, var5));
      }

   }

   public int getMetadata(int var1) {
      return var1;
   }

   public String getUnlocalizedName(ItemStack var1) {
      int var2 = var1.getMetadata();
      if (var2 < 0 || var2 >= skullTypes.length) {
         var2 = 0;
      }

      String var10000 = super.getUnlocalizedName();
      return var10000 + "." + skullTypes[var2];
   }

   public String getItemStackDisplayName(ItemStack var1) {
      if (var1.getMetadata() == 3 && var1.hasTagCompound()) {
         if (var1.getTagCompound().hasKey("SkullOwner", 8)) {
            return StatCollector.translateToLocalFormatted("item.skull.player.name", new Object[]{var1.getTagCompound().getString("SkullOwner")});
         }

         if (var1.getTagCompound().hasKey("SkullOwner", 10)) {
            NBTTagCompound var2 = var1.getTagCompound().getCompoundTag("SkullOwner");
            if (var2.hasKey("Name", 8)) {
               return StatCollector.translateToLocalFormatted("item.skull.player.name", new Object[]{var2.getString("Name")});
            }
         }
      }

      return super.getItemStackDisplayName(var1);
   }

   public boolean updateItemStackNBT(NBTTagCompound var1) {
      super.updateItemStackNBT(var1);
      if (var1.hasKey("SkullOwner", 8) && var1.getString("SkullOwner").length() > 0) {
         GameProfile var2 = new GameProfile((UUID)null, var1.getString("SkullOwner"));
         var2 = TileEntitySkull.updateGameprofile(var2);
         var1.setTag("SkullOwner", NBTUtil.writeGameProfile(new NBTTagCompound(), var2));
         return true;
      } else {
         return false;
      }
   }
}
