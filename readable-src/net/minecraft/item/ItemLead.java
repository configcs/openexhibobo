package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFence;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemLead extends Item {
   public ItemLead() {
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      Block var9 = var3.getBlockState(var4).getBlock();
      if (var9 instanceof BlockFence) {
         if (var3.isRemote) {
            return true;
         } else {
            attachToFence(var2, var3, var4);
            return true;
         }
      } else {
         return false;
      }
   }

   public static boolean attachToFence(EntityPlayer var0, World var1, BlockPos var2) {
      EntityLeashKnot var4 = EntityLeashKnot.getKnotForPosition(var1, var2);
      boolean var5 = false;
      double var6 = (double)7.0F;
      int var8 = var2.getX();
      int var9 = var2.getY();
      int var10 = var2.getZ();

      for(EntityLiving var12 : client.util.DecompilerRuntime.<EntityLiving>asIterable(var1.getEntitiesWithinAABB(EntityLiving.class, new AxisAlignedBB((double)var8 - var6, (double)var9 - var6, (double)var10 - var6, (double)var8 + var6, (double)var9 + var6, (double)var10 + var6)))) {
         if (var12.getLeashed() && var12.getLeashedToEntity() == var0) {
            if (var4 == null) {
               var4 = EntityLeashKnot.createKnot(var1, var2);
            }

            var12.setLeashedToEntity(var4, true);
            var5 = true;
         }
      }

      return var5;
   }
}
