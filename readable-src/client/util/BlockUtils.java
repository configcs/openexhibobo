package client.util;

import client.minecraft.EnumFacingSwitches;
import client.minecraft.MinecraftHolder;
import client.network.PacketUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBasePressurePlate;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockCarpet;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockEndPortal;
import net.minecraft.block.BlockEndPortalFrame;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockJukebox;
import net.minecraft.block.BlockLadder;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockRedstoneWire;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSlime;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.BlockTNT;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockTripWire;
import net.minecraft.block.BlockTripWireHook;
import net.minecraft.block.BlockVine;
import net.minecraft.block.BlockWall;
import net.minecraft.block.BlockWeb;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer$C05PacketPlayerLook;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;

public class BlockUtils implements MinecraftHolder {
   public static float[] getAmountArrayForBlockPos(BlockPos var0) {
      double var2 = var0.getX() + 0.5 - mc.thePlayer.posX;
      double var4 = var0.getY() + 0.5 - (mc.thePlayer.posY + mc.thePlayer.height);
      double var6 = var0.getZ() + 0.5 - mc.thePlayer.posZ;
      double var8 = net.minecraft.util.MathHelper.sqrt_double(var2 * var2 + var6 * var6);
      float var10 = (float)(Math.atan2(var6, var2) * 180.0 / Math.PI) - 90.0F;
      float var11 = (float)(-(Math.atan2(var4, var8) * 180.0 / Math.PI));
      return new float[]{
         mc.thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - mc.thePlayer.rotationYaw),
         mc.thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var11 - mc.thePlayer.rotationPitch)
      };
   }

   public static boolean isItemStack(ItemStack var0) {
      if (var0 != null && var0.stackSize >= 1) {
         Item var1 = var0.getItem();
         return var1 instanceof ItemBlock ? isItemBlock((ItemBlock)var1) : false;
      } else {
         return false;
      }
   }

   public static boolean isItemBlock(ItemBlock var0) {
      Block var1 = var0.getBlock();
      return isBlock_2(var1) ? false : isBlock_3(var1);
   }

   public static Vec3 computeVec3(BlockPos var0, EnumFacing var1, float var2, float var3) {
      MovingObjectPosition var4 = RotationUtil.computeMovingObjectPosition(var2, var3, mc.playerController.getBlockReachDistance(), 1.0F);
      return var4 != null && var4.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK && var4.getBlockPos().equals(var0) && var4.sideHit == var1
         ? var4.hitVec
         : computeVec3(var0, var1);
   }

   public static Vec3 computeVec3(BlockPos var0, EnumFacing var1) {
      Block var3 = mc.theWorld.getBlockState(var0).getBlock();
      Vec3 var4 = new Vec3(
         var0.getX() + Math.min(Math.max(RandomUtil.randomDouble(0.0, 1.0), var3.getBlockBoundsMinX()), var3.getBlockBoundsMaxX()),
         var0.getY() + Math.min(Math.max(RandomUtil.randomDouble(0.0, 1.0), var3.getBlockBoundsMinY()), var3.getBlockBoundsMaxY()),
         var0.getZ() + Math.min(Math.max(RandomUtil.randomDouble(0.0, 1.0), var3.getBlockBoundsMinZ()), var3.getBlockBoundsMaxZ())
      );
      switch (EnumFacingSwitches.valueArray[var1.ordinal()]) {
         case 1:
            return new Vec3(var4.xCoord, var0.getY() + var3.getBlockBoundsMaxY(), var4.zCoord);
         case 2:
            return new Vec3(var4.xCoord, var4.yCoord, var0.getZ() + var3.getBlockBoundsMinZ());
         case 3:
            return new Vec3(var0.getX() + var3.getBlockBoundsMaxX(), var4.yCoord, var4.zCoord);
         case 4:
            return new Vec3(var4.xCoord, var4.yCoord, var0.getZ() + var3.getBlockBoundsMaxZ());
         case 5:
            return new Vec3(var0.getX() + var3.getBlockBoundsMinX(), var4.yCoord, var4.zCoord);
         default:
            return new Vec3(var4.xCoord, var0.getY() + var3.getBlockBoundsMinY(), var4.zCoord);
      }
   }

   public static boolean isBlockPos(BlockPos var0) {
      return isBlock(mc.theWorld.getBlockState(var0).getBlock());
   }

   public static boolean isBlock(Block var0) {
      if (!var0.getMaterial().L()) {
         return false;
      } else {
         return !(var0 instanceof BlockSnow) ? true : !(var0.getBlockBoundsMaxY() > 0.125);
      }
   }

   public static float[] getAmountArrayForBlockPos_2(BlockPos var0) {
      float[] var1 = getAmountArrayForBlockPos(var0);
      if (mc.thePlayer.isCollidedVertically) {
         PacketUtil.processPacket(new C03PacketPlayer$C05PacketPlayerLook(var1[0], var1[1], mc.thePlayer.onGround));
      }

      return var1;
   }

   public static void processBlockPos(BlockPos var0) {
      Block var2 = mc.theWorld.getBlockState(var0).getBlock();
      float var3 = 1.0F;
      int var4 = -1;

      for (int var5 = 0; var5 < 9; var5++) {
         ItemStack var6 = mc.thePlayer.inventory.mainInventory[var5];
         if (var6 != null && var6.getStrVsBlock(var2) > var3) {
            var3 = var6.getStrVsBlock(var2);
            var4 = var5;
         }
      }

      if (var4 != -1) {
         mc.thePlayer.inventory.currentItem = var4;
      }
   }

   public static boolean isInLiquid() {
      if (mc.thePlayer.isInWater()) {
         return true;
      }

      boolean var1 = false;
      int var2 = (int)mc.thePlayer.getEntityBoundingBox().minY;

      for (int var3 = net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().minX);
         var3 < net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().maxX) + 1;
         var3++
      ) {
         for (int var4 = net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().minZ);
            var4 < net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().maxZ) + 1;
            var4++
         ) {
            Block var5 = mc.theWorld.getBlockState(new BlockPos(var3, var2, var4)).getBlock();
            if (var5 != null && var5.getMaterial() != Material.air) {
               if (!(var5 instanceof BlockLiquid)) {
                  return false;
               }

               var1 = true;
            }
         }
      }

      return var1;
   }

   public static boolean isOnLiquid() {
      if (mc.thePlayer == null) {
         return false;
      }

      boolean var1 = false;
      int var2 = (int)mc.thePlayer.getEntityBoundingBox().offset(0.0, -0.01, 0.0).minY;

      for (int var3 = net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().minX);
         var3 < net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().maxX) + 1;
         var3++
      ) {
         for (int var4 = net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().minZ);
            var4 < net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.getEntityBoundingBox().maxZ) + 1;
            var4++
         ) {
            Block var5 = mc.theWorld.getBlockState(new BlockPos(var3, var2, var4)).getBlock();
            if (var5 != null && var5.getMaterial() != Material.air) {
               if (!(var5 instanceof BlockLiquid)) {
                  return false;
               }

               var1 = true;
            }
         }
      }

      return var1;
   }

   public static boolean isBlockPos_2(BlockPos var0) {
      return isBlock_2(mc.theWorld.getBlockState(var0).getBlock());
   }

   public static boolean isBlock_2(Block var0) {
      if (var0 instanceof BlockContainer) {
         return true;
      } else if (var0 instanceof BlockWorkbench) {
         return true;
      } else if (var0 instanceof BlockAnvil) {
         return true;
      } else if (var0 instanceof BlockBed) {
         return true;
      } else if (var0 instanceof BlockDoor && var0.getMaterial() != Material.iron) {
         return true;
      } else if (var0 instanceof BlockTrapDoor) {
         return true;
      } else if (var0 instanceof BlockFenceGate) {
         return true;
      } else if (var0 instanceof BlockFence) {
         return true;
      } else if (var0 instanceof BlockButton) {
         return true;
      } else {
         return var0 instanceof BlockLever ? true : var0 instanceof BlockJukebox;
      }
   }

   public static boolean isBlock_3(Block var0) {
      if (var0 instanceof BlockStairs) {
         return false;
      } else if (var0 instanceof BlockSlab) {
         return false;
      } else if (var0 instanceof BlockEndPortalFrame) {
         return false;
      } else if (var0 instanceof BlockEndPortal) {
         return false;
      } else if (var0 instanceof BlockVine) {
         return false;
      } else if (var0 instanceof BlockPumpkin) {
         return false;
      } else if (var0 instanceof BlockCactus) {
         return false;
      } else if (var0 instanceof BlockBush) {
         return false;
      } else if (var0 instanceof BlockFalling) {
         return false;
      } else if (var0 instanceof BlockWeb) {
         return false;
      } else if (var0 instanceof BlockPane) {
         return false;
      } else if (var0 instanceof BlockCarpet) {
         return false;
      } else if (var0 instanceof BlockSnow) {
         return false;
      } else if (var0 instanceof BlockFence) {
         return false;
      } else if (var0 instanceof BlockFenceGate) {
         return false;
      } else if (var0 instanceof BlockWall) {
         return false;
      } else if (var0 instanceof BlockLadder) {
         return false;
      } else if (var0 instanceof BlockTorch) {
         return false;
      } else if (var0 instanceof BlockRedstoneWire) {
         return false;
      } else if (var0 instanceof BlockRedstoneDiode) {
         return false;
      } else if (var0 instanceof BlockBasePressurePlate) {
         return false;
      } else if (var0 instanceof BlockTripWire) {
         return false;
      } else if (var0 instanceof BlockTripWireHook) {
         return false;
      } else if (var0 instanceof BlockRailBase) {
         return false;
      } else {
         return var0 instanceof BlockSlime ? false : !(var0 instanceof BlockTNT);
      }
   }
}
