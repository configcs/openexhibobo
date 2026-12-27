package client.util;

import exhibition.Client;
import exhibition.module.impl.combat.AntiBot;
import exhibition.module.impl.movement.Blink;
import exhibition.module.impl.render.Freecam;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialTransparent;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C03PacketPlayer$C04PacketPlayerPosition;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public class Pathfinder {
   public static Minecraft mc = Minecraft.getMinecraft();
   public static Random random = new Random();
   public static boolean unusedFlag;
   public static ArrayList arrayList = new ArrayList();
   static double unusedDouble1;
   static double unusedDouble2;
   static double unusedDouble3;
   static double unusedDouble4;
   static double unusedDouble5;
   static double unusedDouble6;
   static double unusedDouble7;
   static double unusedDouble8;
   static double unusedDouble9;
   public static Vec3 vec3 = null;

   public static PathResult computePathResult(Vec3 var0, Vec3 var1) {
      boolean var3 = mc.thePlayer.isSneaking();
      ArrayList var4 = new ArrayList();
      new ArrayList();
      BlockPos var6 = new BlockPos(getBlockPosForVec3(var1));
      BlockPos var7 = getBlockPosForVec3(var0);
      if (!AStarPathFinder.isBlock(getBlockForBlockPos(var7))) {
         float var8 = (float)Math.toDegrees(Math.atan2(var1.zCoord - var0.j(), var1.xCoord - var0.k()));
         var8 += 180.0F;
         if (var8 < 0.0F) {
            var8 += 360.0F;
         }

         var0 = getVec3ForBlockPos(var7.offset(EnumFacing.fromAngle((double)normalizeAngle(var8))).add((double)0.5F, (double)0.0F, (double)0.5F));
      }

      BlockPos var30 = var6;
      boolean var9 = true;
      if (!AStarPathFinder.isBlock(getBlockForBlockPos(var6))) {
         var30 = var6.up();
         boolean var10;
         if (!(var10 = AStarPathFinder.isBlock(getBlockForBlockPos(var6.up())))) {
            var30 = var6.up(2);
            if (!var10) {
               var9 = false;
            }
         }
      }

      if (!var9) {
         float var31 = (float)Math.toDegrees(Math.atan2(var1.zCoord - (double)var30.getZ(), var1.xCoord - (double)var30.getX()));
         var31 += 180.0F;
         if (var31 < 0.0F) {
            var31 += 360.0F;
         }

         var30 = var6.offset(EnumFacing.fromAngle((double)normalizeAngle(var31)));
      }

      AStarPathFinder var33 = new AStarPathFinder();
      var33.findPath(new BlockPos(var0.xCoord, var0.yCoord + (double)1.5F, var0.zCoord), var30);
      ArrayList var5 = var33.arrayList_2;
      if (var33.arrayList == null) {
         return new PathResult(var4, (ArrayList)null, var5, (ArrayList)null, (Vec3)null, false);
      } else {
         Object var11 = null;
         double var12 = var0.xCoord;
         double var14 = var0.yCoord;
         double var16 = var0.zCoord;
         double var18 = (double)0.0F;
         double var20 = Double.NaN;
         EntityOtherPlayerMP var22 = new EntityOtherPlayerMP(mc.theWorld, mc.thePlayer.getGameProfile());
         var22.noClip = false;
         ((EntityPlayer)var22).setPositionAndUpdate(var12, var14, var16);
         int var23 = 0;
         int var24 = var33.arrayList.size();
         Iterator var25 = var33.arrayList.iterator();
         if (var25.hasNext()) {
            PathNode var26 = (PathNode)var25.next();
            ++var23;
            BlockPos var27 = var26.getBlockPos();
            Vec3 var28 = new Vec3((double)var27.getX() + (double)0.5F, (double)var27.getY(), (double)var27.getZ() + (double)0.5F);
            var4.add(var28);
         }

         return new PathResult(var4, (ArrayList)null, var5, var33.arrayList, (Vec3)var11, true);
      }
   }

   public static PathResult getPathResultForArrayList(ArrayList var0) {
      boolean var2 = mc.thePlayer.isSneaking();
      ArrayList var3 = new ArrayList();

      for(int var4 = var0.size() - 1; var4 > -1; --var4) {
         var3.add((Vec3)var0.get(var4));
      }

      return new PathResult(var0, var3, (ArrayList)null, (ArrayList)null, (Vec3)null, false);
   }

   public static MovingObjectPosition computeMovingObjectPosition(Vec3 var0, Vec3 var1, boolean var2, boolean var3, boolean var4) {
      float[] var6 = computeAmountArray(var1, var0);
      float var7 = var6[0];
      double var8 = Math.toRadians((double)normalizeAngle(var7));
      double var10 = Math.toRadians((double)(normalizeAngle(var7) + 180.0F));
      double var12 = 2.1;
      double var14 = 2.1;
      Vec3 var16 = new Vec3(var0.xCoord + Math.cos(var8) * var12, var0.yCoord, var0.zCoord + Math.sin(var8) * var12);
      Vec3 var17 = new Vec3(var0.xCoord + Math.cos(var10) * var12, var0.yCoord, var0.zCoord + Math.sin(var10) * var12);
      Vec3 var18 = new Vec3(var1.xCoord + Math.cos(var8) * var12, var1.yCoord, var1.zCoord + Math.sin(var8) * var12);
      Vec3 var19 = new Vec3(var1.xCoord + Math.cos(var10) * var12, var1.yCoord, var1.zCoord + Math.sin(var10) * var12);
      new Vec3(var0.xCoord + Math.cos(var8) * var14, var0.yCoord, var0.zCoord + Math.sin(var8) * var14);
      new Vec3(var0.xCoord + Math.cos(var10) * var14, var0.yCoord, var0.zCoord + Math.sin(var10) * var14);
      new Vec3(var1.xCoord + Math.cos(var8) * var14, var1.yCoord, var1.zCoord + Math.sin(var8) * var14);
      new Vec3(var1.xCoord + Math.cos(var10) * var14, var1.yCoord, var1.zCoord + Math.sin(var10) * var14);
      MovingObjectPosition var24 = mc.theWorld.rayTraceBlocks(var16, var18, var2, var3, var4);
      MovingObjectPosition var25 = mc.theWorld.rayTraceBlocks(var0, var1, var2, var3, var4);
      MovingObjectPosition var26 = mc.theWorld.rayTraceBlocks(var17, var19, var2, var3, var4);
      Object var27 = null;
      Object var28 = null;
      if (var25 != null || var24 != null || var26 != null || var27 != null || var28 != null) {
         if (var4) {
            if (var28 != null && (getBlockForBlockPos(((MovingObjectPosition)var28).getBlockPos()).getMaterial() != Material.air || ((MovingObjectPosition)var28).entityHit != null)) {
               return (MovingObjectPosition)var28;
            }

            if (var27 != null && (getBlockForBlockPos(((MovingObjectPosition)var27).getBlockPos()).getMaterial() != Material.air || ((MovingObjectPosition)var27).entityHit != null)) {
               return (MovingObjectPosition)var27;
            }

            if (var26 != null && (getBlockForBlockPos(var26.getBlockPos()).getMaterial() != Material.air || var26.entityHit != null)) {
               return var26;
            }

            if (var24 != null && (getBlockForBlockPos(var24.getBlockPos()).getMaterial() != Material.air || var24.entityHit != null)) {
               return var24;
            }

            if (var25 != null && (getBlockForBlockPos(var25.getBlockPos()).getMaterial() != Material.air || var25.entityHit != null)) {
               return var25;
            }
         } else {
            if (var28 != null) {
               return (MovingObjectPosition)var28;
            }

            if (var27 != null) {
               return (MovingObjectPosition)var27;
            }

            if (var26 != null) {
               return var26;
            }

            if (var24 != null) {
               return var24;
            }

            if (var25 != null) {
               return var25;
            }
         }
      }

      if (var25 == null) {
         if (var26 == null) {
            if (var24 == null) {
               if (var28 == null) {
                  if (var27 == null) {
                     return null;
                  } else {
                     return (MovingObjectPosition)var27;
                  }
               } else {
                  return (MovingObjectPosition)var28;
               }
            } else {
               return var24;
            }
         } else {
            return var26;
         }
      } else {
         return var25;
      }
   }

   public static boolean isVec3(Vec3 var0, Vec3 var1, boolean var2, boolean var3, boolean var4) {
      float var6 = computeAmountArray(var1, var0)[0];
      var6 = normalizeAngle(var6);
      var6 += 180.0F;
      var6 = net.minecraft.util.MathHelper.wrapAngleTo180_float(var6);
      double var7 = Math.toRadians((double)var6);
      double var9 = Math.toRadians((double)(var6 + 180.0F));
      double var11 = 2.1;
      double var13 = 2.1;
      Vec3 var15 = new Vec3(var0.xCoord + Math.cos(var7) * var11, var0.yCoord, var0.zCoord + Math.sin(var7) * var11);
      Vec3 var16 = new Vec3(var0.xCoord + Math.cos(var9) * var11, var0.yCoord, var0.zCoord + Math.sin(var9) * var11);
      Vec3 var17 = new Vec3(var1.xCoord + Math.cos(var7) * var11, var1.yCoord, var1.zCoord + Math.sin(var7) * var11);
      Vec3 var18 = new Vec3(var1.xCoord + Math.cos(var9) * var11, var1.yCoord, var1.zCoord + Math.sin(var9) * var11);
      new Vec3(var0.xCoord + Math.cos(var7) * var13, var0.yCoord, var0.zCoord + Math.sin(var7) * var13);
      new Vec3(var0.xCoord + Math.cos(var9) * var13, var0.yCoord, var0.zCoord + Math.sin(var9) * var13);
      new Vec3(var1.xCoord + Math.cos(var7) * var13, var1.yCoord, var1.zCoord + Math.sin(var7) * var13);
      new Vec3(var1.xCoord + Math.cos(var9) * var13, var1.yCoord, var1.zCoord + Math.sin(var9) * var13);
      MovingObjectPosition var23 = mc.theWorld.rayTraceBlocks(var15, var17, var2, var3, var4);
      MovingObjectPosition var24 = mc.theWorld.rayTraceBlocks(var0, var1, var2, var3, var4);
      MovingObjectPosition var25 = mc.theWorld.rayTraceBlocks(var16, var18, var2, var3, var4);
      Object var26 = null;
      Object var27 = null;
      if (var4) {
         return var23 != null && getBlockForBlockPos(var23.getBlockPos()).getMaterial() != Material.air || var24 != null && getBlockForBlockPos(var24.getBlockPos()).getMaterial() != Material.air || var25 != null && getBlockForBlockPos(var25.getBlockPos()).getMaterial() != Material.air || var26 != null && getBlockForBlockPos(((MovingObjectPosition)var26).getBlockPos()).getMaterial() != Material.air || var27 != null && getBlockForBlockPos(((MovingObjectPosition)var27).getBlockPos()).getMaterial() != Material.air;
      } else {
         return var23 != null || var24 != null || var25 != null || var27 != null || var26 != null;
      }
   }

   public static void sendTeleportPackets(Vec3 var0, Vec3 var1, double var2) {
      double var5 = (double)0.0F;
      double var7 = var0.xCoord - var1.xCoord;
      double var9 = var0.yCoord - var1.yCoord;
      double var11 = var0.zCoord - var1.zCoord;
      double var13 = var0.xCoord;
      double var15 = var0.yCoord;
      double var17 = var0.zCoord;
      double var19 = var1.xCoord;
      double var21 = var1.yCoord;
      double var23 = var1.zCoord;
      var5 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
      double var25 = var2 / var5;
      int var27 = 0;

      for(int var28 = 0; (double)var28 < var5; ++var28) {
         ++var27;
         if (var2 * (double)var27 > var5) {
            break;
         }
      }

      for(int var44 = 0; var44 < var27; ++var44) {
         double var29 = var13 - var19;
         double var31 = var15 - var21;
         double var33 = var17 - var23;
         double var35 = var25 * (double)var44;
         double var37 = var13 - var29 * var35;
         double var39 = var15 - var31 * var35;
         double var41 = var17 - var33 * var35;
         mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(var37, var39, var41, true));
      }

      mc.thePlayer.sendQueue.addToSendQueue(new C03PacketPlayer$C04PacketPlayerPosition(var19, var21, var23, true));
   }

   public static boolean isEntity(Entity var0) {
      for(Entity var3 : client.util.DecompilerRuntime.<Entity>asIterable(arrayList)) {
         if (var3.isEntityEqual(var0)) {
            return true;
         }
      }

      return false;
   }

   public static ArrayList computeArrayList(float var0, Entity var1) {
      ArrayList var3 = new ArrayList();
      Iterator var4 = Minecraft.getMinecraft().theWorld.loadedEntityList.iterator();
      if (var4.hasNext()) {
         Object var5 = var4.next();
         if (isLivingEntity(var5) && !var1.isEntityEqual((EntityLivingBase)var5)) {
            EntityLivingBase var6 = (EntityLivingBase)var5;
            if (var1.getDistanceToEntity(var6) < var0) {
               var3.add(var6);
            }
         }
      }

      return var3;
   }

   public float distanceBetweenEntities(Entity var1, Entity var2) {
      float var3 = (float)(var1.posX - var2.posX);
      float var4 = (float)(var1.posY - var2.posY);
      float var5 = (float)(var1.posZ - var2.posZ);
      return net.minecraft.util.MathHelper.sqrt_float(var3 * var3 + var4 * var4 + var5 * var5);
   }

   public static ArrayList computeArrayList(float var0) {
      ArrayList var2 = new ArrayList();
      Iterator var3 = Minecraft.getMinecraft().theWorld.loadedEntityList.iterator();
      if (var3.hasNext()) {
         Object var4 = var3.next();
         if (isLivingEntity(var4) && !(var4 instanceof EntityPlayerSP)) {
            EntityLivingBase var5 = (EntityLivingBase)var4;
            if (!isEntityLivingBase(var5)) {
            }

            if (Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var5) < var0) {
               var2.add(var5);
            }
         }
      }

      return var2;
   }

   public static boolean isEntityLivingBase(EntityLivingBase var0) {
      if (var0.isEntityEqual(Minecraft.getMinecraft().thePlayer)) {
         return false;
      } else if (var0 instanceof EntityPlayer && Client.getModuleManager().isClass(Freecam.class) && var0.getName().equals(Minecraft.getMinecraft().thePlayer.getName())) {
         return false;
      } else if (var0 instanceof EntityPlayer && Client.getModuleManager().isClass(Blink.class) && var0.getName().equals(Minecraft.getMinecraft().thePlayer.getName())) {
         return false;
      } else if (var0.isDead) {
         return false;
      } else if (var0.getHealth() <= 0.0F) {
         return false;
      } else if (!(var0 instanceof EntityLivingBase)) {
         return false;
      } else {
         if (!(var0 instanceof EntityPlayer) && var0 instanceof EntityLiving) {
            EntityLiving var1 = (EntityLiving)var0;
            boolean var2 = false;
            if (!var2 && var1.getCurrentArmor(0) != null && var1.getCurrentArmor(0).getItem() != null) {
               var2 = true;
            }

            if (!var2 && var1.getCurrentArmor(1) != null && var1.getCurrentArmor(1).getItem() != null) {
               var2 = true;
            }

            if (!var2 && var1.getCurrentArmor(2) != null && var1.getCurrentArmor(2).getItem() != null) {
               var2 = true;
            }

            if (!var2 && var1.getCurrentArmor(3) != null && var1.getCurrentArmor(3).getItem() != null) {
               var2 = true;
            }

            if (!var2) {
               return false;
            }
         }

         if (var0 instanceof EntityPlayer) {
            EntityPlayer var3 = (EntityPlayer)var0;
            boolean var4 = false;
            if (!var4 && var3.inventory.armorInventory[0] != null && var3.inventory.armorInventory[0].getItem() != null) {
               var4 = true;
            }

            if (!var4 && var3.inventory.armorInventory[1] != null && var3.inventory.armorInventory[1].getItem() != null) {
               var4 = true;
            }

            if (!var4 && var3.inventory.armorInventory[2] != null && var3.inventory.armorInventory[2].getItem() != null) {
               var4 = true;
            }

            if (!var4 && var3.inventory.armorInventory[3] != null && var3.inventory.armorInventory[3].getItem() != null) {
               var4 = true;
            }

            if (!var4) {
               return false;
            }
         }

         if (isEntity(var0)) {
            return false;
         } else {
            if (var0 instanceof EntityPlayer) {
            }

            return !AntiBot.isEntity(var0);
         }
      }
   }

   public static EntityLivingBase computeEntityLivingBase(float var0) {
      EntityLivingBase var2 = null;
      Iterator var4 = Minecraft.getMinecraft().theWorld.loadedEntityList.iterator();
      if (var4.hasNext()) {
         Object var5 = var4.next();
         if (isLivingEntity(var5) && !(var5 instanceof EntityPlayerSP)) {
            EntityLivingBase var6 = (EntityLivingBase)var5;
            if (!isEntityLivingBase(var6)) {
            }

            if (Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var6) < var0) {
               float var3 = Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var6);
               var2 = var6;
            }
         }
      }

      return var2;
   }

   public static EntityLivingBase computeEntityLivingBase_2(float var0) {
      EntityLivingBase var2 = null;
      float var3 = var0;

      for(Object var5 : Minecraft.getMinecraft().theWorld.loadedEntityList) {
         if (isLivingEntity(var5) && !(var5 instanceof EntityPlayerSP)) {
            EntityLivingBase var6 = (EntityLivingBase)var5;
            if (Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var6) < var3) {
               var3 = Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var6);
               var2 = var6;
            }
         }
      }

      return var2;
   }

   public static EntityLivingBase computeEntityLivingBase(float var0, Entity var1) {
      EntityLivingBase var3 = null;
      float var4 = var0;

      for(Object var6 : Minecraft.getMinecraft().theWorld.loadedEntityList) {
         if (isLivingEntity(var6) && !var1.isEntityEqual((EntityLivingBase)var6)) {
            EntityLivingBase var7 = (EntityLivingBase)var6;
            if (var1.getDistanceToEntity(var7) < var4) {
               var4 = var1.getDistanceToEntity(var7);
               var3 = var7;
            }
         }
      }

      return var3;
   }

   public static boolean isLivingEntity(Object var0) {
      return var0 instanceof EntityLivingBase;
   }

   public static void processEntity(Entity var0) {
      processVec3(new Vec3(var0.posX - (double)0.5F, var0.posY + ((double)var0.getEyeHeight() - (double)var0.height / (double)1.5F), var0.posZ - (double)0.5F));
   }

   public static void processBlockPos(BlockPos var0) {
      processVec3(getVec3ForBlockPos(var0));
   }

   public static Vec3 getVec3ForBlockPos(BlockPos var0) {
      return new Vec3((double)var0.getX(), (double)var0.getY(), (double)var0.getZ());
   }

   public static BlockPos getBlockPosForVec3(Vec3 var0) {
      return new BlockPos(var0.xCoord, var0.yCoord, var0.zCoord);
   }

   public static void processVec3(Vec3 var0) {
      double var1 = var0.xCoord + (double)0.5F - Minecraft.getMinecraft().thePlayer.posX;
      double var3 = var0.yCoord + (double)0.5F - (Minecraft.getMinecraft().thePlayer.posY + (double)Minecraft.getMinecraft().thePlayer.getEyeHeight());
      double var5 = var0.zCoord + (double)0.5F - Minecraft.getMinecraft().thePlayer.posZ;
      double var7 = (double)net.minecraft.util.MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      float var9 = (float)(Math.atan2(var5, var1) * (double)180.0F / Math.PI) - 90.0F;
      float var10 = (float)(-(Math.atan2(var3, var7) * (double)180.0F / Math.PI));
      Minecraft.getMinecraft().thePlayer.rotationYaw += net.minecraft.util.MathHelper.wrapAngleTo180_float(var9 - Minecraft.getMinecraft().thePlayer.rotationYaw);
      Minecraft.getMinecraft().thePlayer.rotationPitch += net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - Minecraft.getMinecraft().thePlayer.rotationPitch);
   }

   public static float[] getAmountArrayForVec3(Vec3 var0) {
      double var1 = var0.xCoord + (double)0.5F - Minecraft.getMinecraft().thePlayer.posX;
      double var3 = var0.yCoord + (double)0.5F - (Minecraft.getMinecraft().thePlayer.posY + (double)Minecraft.getMinecraft().thePlayer.getEyeHeight());
      double var5 = var0.zCoord + (double)0.5F - Minecraft.getMinecraft().thePlayer.posZ;
      double var7 = (double)net.minecraft.util.MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      float var9 = (float)(Math.atan2(var5, var1) * (double)180.0F / Math.PI) - 90.0F;
      float var10 = (float)(-(Math.atan2(var3, var7) * (double)180.0F / Math.PI));
      return new float[]{Minecraft.getMinecraft().thePlayer.rotationYaw + net.minecraft.util.MathHelper.wrapAngleTo180_float(var9 - Minecraft.getMinecraft().thePlayer.rotationYaw), Minecraft.getMinecraft().thePlayer.rotationPitch + net.minecraft.util.MathHelper.wrapAngleTo180_float(var10 - Minecraft.getMinecraft().thePlayer.rotationPitch)};
   }

   public static float[] computeAmountArray(Vec3 var0, Vec3 var1) {
      double var2 = var1.xCoord - var0.xCoord;
      double var4 = var1.yCoord - var0.yCoord;
      double var6 = var1.zCoord - var0.zCoord;
      double var8 = (double)net.minecraft.util.MathHelper.sqrt_double(var2 * var2 + var6 * var6);
      float var10 = (float)(Math.atan2(var6, var2) * (double)180.0F / Math.PI) - 90.0F;
      float var11 = (float)(-(Math.atan2(var4, var8) * (double)180.0F / Math.PI));
      return new float[]{net.minecraft.util.MathHelper.wrapAngleTo180_float(var10), net.minecraft.util.MathHelper.wrapAngleTo180_float(var11)};
   }

   public static float[] getAmountArrayForEntity(Entity var0) {
      return var0 == null ? new float[]{Minecraft.getMinecraft().thePlayer.rotationYawHead, Minecraft.getMinecraft().thePlayer.rotationPitch} : getAmountArrayForVec3(new Vec3(var0.posX - (double)0.5F, var0.posY + ((double)var0.getEyeHeight() - (double)var0.height / (double)1.5F), var0.posZ - (double)0.5F));
   }

   public static float[] computeAmountArray(EntityLivingBase var0, Entity var1) {
      return var1 == null ? new float[]{var0.rotationYawHead, var0.rotationPitch} : computeAmountArray(new Vec3(var0.posX, var0.posY + (double)var1.getEyeHeight(), var0.posZ), new Vec3(var1.posX, var1.posY + (double)var1.getEyeHeight(), var1.posZ));
   }

   public static float getFloatForBlockPos(BlockPos var0) {
      return distanceToCoords((double)var0.getX(), (double)var0.getY(), (double)var0.getZ());
   }

   public static float distanceToCoords(double var0, double var2, double var4) {
      float var6 = (float)(Minecraft.getMinecraft().thePlayer.posX - var0);
      float var7 = (float)(Minecraft.getMinecraft().thePlayer.posY - var2);
      float var8 = (float)(Minecraft.getMinecraft().thePlayer.posZ - var4);
      return distanceToBlockCenter(var6, var7, var8);
   }

   public static float distanceToBlockCenter(float var0, float var1, float var2) {
      return net.minecraft.util.MathHelper.sqrt_float((var0 - 0.5F) * (var0 - 0.5F) + (var1 - 0.5F) * (var1 - 0.5F) + (var2 - 0.5F) * (var2 - 0.5F));
   }

   public static ArrayList computeArrayList(int var0) {
      ArrayList var2 = new ArrayList();

      for(Object var4 : Minecraft.getMinecraft().theWorld.getLoadedEntityList()) {
         if (var4 instanceof EntityItem var5) {
            if (!(Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var5) >= (float)var0)) {
               var2.add(var5);
            }
         }
      }

      return var2;
   }

   public static EntityItem computeEntityItem(float var0) {
      EntityItem var3 = null;
      Iterator var4 = Minecraft.getMinecraft().theWorld.getLoadedEntityList().iterator();
      if (var4.hasNext()) {
         Object var5 = var4.next();
         if (!(var5 instanceof EntityItem)) {
         }

         EntityItem var6 = (EntityItem)var5;
         if (Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var6) >= var0) {
         }

         var3 = var6;
      }

      return var3;
   }

   public static Entity computeEntity(float var0) {
      Entity var3 = null;
      Iterator var4 = Minecraft.getMinecraft().theWorld.getLoadedEntityList().iterator();
      if (var4.hasNext()) {
         Object var5 = var4.next();
         if (!(var5 instanceof EntityItem) && !(var5 instanceof EntityXPOrb)) {
         }

         Entity var6 = (Entity)var5;
         if (Minecraft.getMinecraft().thePlayer.getDistanceToEntity(var6) >= var0) {
         }

         var3 = var6;
      }

      return var3;
   }

   public static final float clampDelta(float var0, float var1, float var2) {
      float var4 = var1 - var0;
      if (var4 > var2) {
         var4 = var2;
      } else if (var4 < -var2) {
         var4 = -var2;
      }

      return var0 + var4;
   }

   public static double normalizeYaw(double var0) {
      return (var0 + (double)360.0F) % (double)360.0F;
   }

   public static float normalizeAngle(float var0) {
      return (var0 + 360.0F) % 360.0F;
   }

   public static int findHotbarSlot(int var0) {
      for(int var2 = 0; var2 < 9; ++var2) {
         ItemStack var3 = mc.thePlayer.inventory.getStackInSlot(var2);
         if (var3 != null && var0 == Item.getIdFromItem(var3.getItem())) {
            return var2;
         }
      }

      return -1;
   }

   public static boolean isBlockPos(BlockPos var0) {
      return mc.theWorld.getBlockState(var0).getBlock().getMaterial() == Material.air;
   }

   public static Block computeBlock(Entity var0, double var1) {
      return getBlockForBlockPos(new BlockPos(var0.posX, var0.posY + var1, var0.posZ));
   }

   public static BlockPos computeBlockPos(Entity var0, double var1) {
      return new BlockPos(var0.posX, var0.posY + var1, var0.posZ);
   }

   public static Block getBlockForBlockPos(BlockPos var0) {
      return mc.theWorld.getBlockState(var0).getBlock();
   }

   public static Vec3 getVec3() {
      return vec3;
   }

   public static void updateGroundPosition() {
      if (mc.thePlayer.onGround) {
         vec3 = new Vec3(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ);
      }

   }

   public static double horizontalDistance(Vec3 var0, Vec3 var1) {
      double var2 = var0.k() - var1.k();
      double var4 = var0.j() - var1.j();
      return Math.abs(Math.sqrt(var2 * var2 + var4 * var4));
   }

   public static IBlockState getIBlockStateForBlockPos(BlockPos var0) {
      return mc.theWorld.getBlockState(var0);
   }

   public static ArrayList getArrayList() {
      BlockPos var1 = new BlockPos(mc.thePlayer.boundingBox.minX, mc.thePlayer.boundingBox.minY - 0.01, mc.thePlayer.boundingBox.minZ);
      BlockPos var2 = new BlockPos(mc.thePlayer.boundingBox.maxX, mc.thePlayer.boundingBox.minY - 0.01, mc.thePlayer.boundingBox.maxZ);
      Iterable var3 = BlockPos.getAllInBox(var1, var2);
      ArrayList var4 = new ArrayList();

      for(BlockPos var6 : client.util.DecompilerRuntime.<BlockPos>asIterable(var3)) {
         var4.add(var6);
      }

      return var4;
   }

   public static ArrayList getArrayListForEntity(Entity var0) {
      BlockPos var2 = new BlockPos(var0.boundingBox.minX, var0.boundingBox.minY - 0.01, var0.boundingBox.minZ);
      BlockPos var3 = new BlockPos(var0.boundingBox.maxX, var0.boundingBox.minY - 0.01, var0.boundingBox.maxZ);
      Iterable var4 = BlockPos.getAllInBox(var2, var3);
      ArrayList var5 = new ArrayList();

      for(BlockPos var7 : client.util.DecompilerRuntime.<BlockPos>asIterable(var4)) {
         var5.add(var7);
      }

      return var5;
   }

   public static boolean isEntity_2(Entity var0) {
      ArrayList var2 = getArrayListForEntity(var0);
      Iterator var3 = var2.iterator();
      if (var3.hasNext()) {
         BlockPos var4 = (BlockPos)var3.next();
         Block var5 = getBlockForBlockPos(var4);
         if (!(var5.getMaterial() instanceof MaterialTransparent) && var5.getMaterial() != Material.air && !(var5 instanceof BlockLiquid)) {
            return true;
         }
      }

      return false;
   }

   public static boolean isInLiquid() {
      ArrayList var1 = getArrayList();
      boolean var2 = false;

      for(BlockPos var4 : client.util.DecompilerRuntime.<BlockPos>asIterable(var1)) {
         Block var5 = getBlockForBlockPos(var4);
         if (var5 instanceof BlockLiquid) {
            var2 = true;
         }

         if (!(var5 instanceof BlockLiquid) && !AStarPathFinder.isBlock(var5)) {
            return false;
         }
      }

      return var2;
   }
}
