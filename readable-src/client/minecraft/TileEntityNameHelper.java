package client.minecraft;

import client.util.WorldUtil;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.IWorldNameable;

public class TileEntityNameHelper {
   public static String getTileEntityName(IBlockAccess var0, BlockPos var1) {
      TileEntity var2 = var0.getTileEntity(var1);
      return getStringForTileEntity(var2);
   }

   public static String getStringForTileEntity(TileEntity var0) {
      if (!(var0 instanceof IWorldNameable var1)) {
         return null;
      } else {
         processTileEntity(var0);
         return !var1.hasCustomName() ? null : var1.getName();
      }
   }

   public static void processTileEntity(TileEntity var0) {
      BlockPos var1 = var0.getPos();
      String var2 = getStringForTileEntity_2(var0);
      if (var2 == null) {
         String var3 = getStringForBlockPos(var1);
         var3 = Config.nullToEmpty(var3);
         isTileEntity(var0, var3);
      }

   }

   public static String getStringForBlockPos(BlockPos var0) {
      TileEntity var1 = WorldUtil.getTileEntityForBlockPos(var0);
      return var1 == null ? null : getStringForTileEntity_2(var1);
   }

   public static String getStringForTileEntity_2(TileEntity var0) {
      if (var0 instanceof TileEntityBeacon) {
         return (String)Reflector.getFieldValue(var0, Reflector.reflectorField_64);
      } else if (var0 instanceof TileEntityBrewingStand) {
         return (String)Reflector.getFieldValue(var0, Reflector.reflectorField_65);
      } else if (var0 instanceof TileEntityEnchantmentTable) {
         return (String)Reflector.getFieldValue(var0, Reflector.reflectorField_68);
      } else if (var0 instanceof TileEntityFurnace) {
         return (String)Reflector.getFieldValue(var0, Reflector.reflectorField_71);
      } else {
         if (var0 instanceof IWorldNameable) {
            IWorldNameable var1 = (IWorldNameable)var0;
            if (var1.hasCustomName()) {
               return var1.getName();
            }
         }

         return null;
      }
   }

   public static boolean isTileEntity(TileEntity var0, String var1) {
      if (var0 instanceof TileEntityBeacon) {
         return Reflector.setFieldValue(var0, Reflector.reflectorField_64, var1);
      } else if (var0 instanceof TileEntityBrewingStand) {
         return Reflector.setFieldValue(var0, Reflector.reflectorField_65, var1);
      } else if (var0 instanceof TileEntityEnchantmentTable) {
         return Reflector.setFieldValue(var0, Reflector.reflectorField_68, var1);
      } else if (var0 instanceof TileEntityFurnace) {
         return Reflector.setFieldValue(var0, Reflector.reflectorField_71, var1);
      } else if (var0 instanceof TileEntityChest) {
         ((TileEntityChest)var0).setCustomName(var1);
         return true;
      } else if (var0 instanceof TileEntityDispenser) {
         ((TileEntityDispenser)var0).setCustomName(var1);
         return true;
      } else if (var0 instanceof TileEntityHopper) {
         ((TileEntityHopper)var0).setCustomName(var1);
         return true;
      } else {
         return false;
      }
   }
}
