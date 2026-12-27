package net.minecraft.init;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockSkull;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;

public class Bootstrap$15 extends BehaviorDefaultDispenseItem {
   public boolean D = true;

   public ItemStack dispenseStack(IBlockSource var1, ItemStack var2) {
      World var4 = var1.getWorld();
      EnumFacing var5 = BlockDispenser.getFacing(var1.getBlockMetadata());
      BlockPos var6 = var1.getBlockPos().offset(var5);
      BlockSkull var7 = Blocks.skull;
      if (var4.isAirBlock(var6) && var7.canDispenserPlace(var4, var6, var2)) {
         if (!var4.isRemote) {
            var4.setBlockState(var6, var7.getDefaultState().withProperty(BlockSkull.FACING, EnumFacing.UP), 3);
            TileEntity var8 = var4.getTileEntity(var6);
            if (var8 instanceof TileEntitySkull) {
               if (var2.getMetadata() == 3) {
                  GameProfile var9 = null;
                  if (var2.hasTagCompound()) {
                     NBTTagCompound var10 = var2.getTagCompound();
                     if (var10.hasKey("SkullOwner", 10)) {
                        var9 = NBTUtil.readGameProfileFromNBT(var10.getCompoundTag("SkullOwner"));
                     } else if (var10.hasKey("SkullOwner", 8)) {
                        String var11 = var10.getString("SkullOwner");
                        if (!StringUtils.isNullOrEmpty(var11)) {
                           var9 = new GameProfile((UUID)null, var11);
                        }
                     }
                  }

                  ((TileEntitySkull)var8).setPlayerProfile(var9);
               } else {
                  ((TileEntitySkull)var8).setType(var2.getMetadata());
               }

               ((TileEntitySkull)var8).setSkullRotation(var5.getOpposite().getHorizontalIndex() * 4);
               Blocks.skull.checkWitherSpawn(var4, var6, (TileEntitySkull)var8);
            }

            --var2.stackSize;
         }
      } else {
         this.D = false;
      }

      return var2;
   }

   public void playDispenseSound(IBlockSource var1) {
      if (this.D) {
         var1.getWorld().playAuxSFX(1000, var1.getBlockPos(), 0);
      } else {
         var1.getWorld().playAuxSFX(1001, var1.getBlockPos(), 0);
      }

   }
}
