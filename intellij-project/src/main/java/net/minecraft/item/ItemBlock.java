package net.minecraft.item;

import client.minecraft.ViaLoadingBase;
import client.module.misc.AntiDesync;
import exhibition.Client;
import exhibition.module.impl.render.Freecam;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemBlock extends Item {
   public final Block block;

   public ItemBlock(Block var1) {
      this.block = var1;
   }

   public ItemBlock setUnlocalizedName(String var1) {
      super.setUnlocalizedName(var1);
      return this;
   }

   public boolean onItemUse(ItemStack var1, EntityPlayer var2, World var3, BlockPos var4, EnumFacing var5, float var6, float var7, float var8) {
      IBlockState var10 = var3.getBlockState(var4);
      Block var11 = var10.getBlock();
      if (!var11.isReplaceable(var3, var4)) {
         var4 = var4.offset(var5);
      }

      if (var1.stackSize == 0) {
         return false;
      } else if (!var2.canPlayerEdit(var4, var5, var1)) {
         return false;
      } else if (!var3.canBlockBePlaced(this.block, var4, false, var5, (Entity)null, var1)) {
         return false;
      } else {
         if (!Client.getModuleManager().isClass(AntiDesync.class) && !Client.getModuleManager().isClass(Freecam.class)) {
            int var12 = this.getMetadata(var1.getMetadata());
            IBlockState var13 = this.block.onBlockPlaced(var3, var4, var5, var6, var7, var8, var12, var2);
            if (var3.setBlockState(var4, var13, 3)) {
               var13 = var3.getBlockState(var4);
               if (var13.getBlock() == this.block) {
                  setTileEntityNBT(var3, var2, var4, var1);
                  this.block.onBlockPlacedBy(var3, var4, var13, var2, var1);
               }

               if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() != 47 && !Minecraft.getMinecraft().isSingleplayer()) {
                  Minecraft.getMinecraft().theWorld.playSoundAtPos(var4.add((double)0.5F, (double)0.5F, (double)0.5F), this.block.stepSound.getPlaceSound(), (this.block.stepSound.v() + 1.0F) / 2.0F, this.block.stepSound.M() * 0.8F, false);
               } else {
                  var3.playSoundEffect((double)((float)var4.getX() + 0.5F), (double)((float)var4.getY() + 0.5F), (double)((float)var4.getZ() + 0.5F), this.block.stepSound.getPlaceSound(), (this.block.stepSound.v() + 1.0F) / 2.0F, this.block.stepSound.M() * 0.8F);
               }

               --var1.stackSize;
            }
         }

         return true;
      }
   }

   public static boolean setTileEntityNBT(World var0, EntityPlayer var1, BlockPos var2, ItemStack var3) {
      MinecraftServer var4 = MinecraftServer.getServer();
      if (var4 == null) {
         return false;
      } else {
         if (var3.hasTagCompound() && var3.getTagCompound().hasKey("BlockEntityTag", 10)) {
            TileEntity var5 = var0.getTileEntity(var2);
            if (var5 != null) {
               if (!var0.isRemote && var5.M() && !var4.getConfigurationManager().canSendCommands(var1.getGameProfile())) {
                  return false;
               }

               NBTTagCompound var6 = new NBTTagCompound();
               NBTTagCompound var7 = (NBTTagCompound)var6.copy();
               var5.writeToNBT(var6);
               NBTTagCompound var8 = (NBTTagCompound)var3.getTagCompound().getTag("BlockEntityTag");
               var6.merge(var8);
               var6.setInteger("x", var2.getX());
               var6.setInteger("y", var2.getY());
               var6.setInteger("z", var2.getZ());
               if (!var6.equals(var7)) {
                  var5.readFromNBT(var6);
                  var5.markDirty();
                  return true;
               }
            }
         }

         return false;
      }
   }

   public boolean canPlaceBlockOnSide(World var1, BlockPos var2, EnumFacing var3, EntityPlayer var4, ItemStack var5) {
      Block var7 = var1.getBlockState(var2).getBlock();
      if (var7 == Blocks.snow_layer) {
         var3 = EnumFacing.UP;
      } else if (!var7.isReplaceable(var1, var2)) {
         var2 = var2.offset(var3);
      }

      return var1.canBlockBePlaced(this.block, var2, false, var3, (Entity)null, var5);
   }

   public String getUnlocalizedName(ItemStack var1) {
      return this.block.getUnlocalizedName();
   }

   public String getUnlocalizedName() {
      return this.block.getUnlocalizedName();
   }

   public CreativeTabs getCreativeTab() {
      return this.block.getCreativeTabToDisplayOn();
   }

   public void getSubItems(Item var1, CreativeTabs var2, List var3) {
      this.block.getSubBlocks(var1, var2, var3);
   }

   public Block getBlock() {
      return this.block;
   }

   public Item setUnlocalizedName2(String var1) {
      return this.setUnlocalizedName(var1);
   }
}
