package client.util;

import client.management.FriendManager;
import client.minecraft.MinecraftHolder;
import client.module.combat.KillAura;
import exhibition.Client;
import exhibition.module.impl.combat.AntiVelocity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAir;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class CombatUtil implements MinecraftHolder {
   public static boolean isUseKeyPressed() {
      return mc.currentScreen == null && matches(mc.gameSettings.keyBindUseItem.getKeyCode());
   }

   public static boolean isSneakKeyPressed() {
      return mc.currentScreen == null && KeyboardUtil.matches(mc.gameSettings.keyBindSneak.getKeyCode());
   }

   public static boolean matches(int var0) {
      return var0 < 0 ? Mouse.isButtonDown(var0 + 100) : Keyboard.isKeyDown(var0);
   }

   public static boolean isBlockPos(BlockPos var0, double var1, double var3, double var5, double var7) {
      return var0.distanceSqToCenter(var1, var3, var5) < Math.pow(var7, (double)2.0F);
   }

   public static boolean isFeetInLiquid() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         for(int var1 = net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.boundingBox.minX); var1 < net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.boundingBox.maxX) + 1; ++var1) {
            for(int var2 = net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.boundingBox.minZ); var2 < net.minecraft.util.MathHelper.floorDouble(mc.thePlayer.boundingBox.maxZ) + 1; ++var2) {
               BlockPos var3 = new BlockPos(var1, (int)mc.thePlayer.boundingBox.minY, var2);
               Block var4 = mc.theWorld.getBlockState(var3).getBlock();
               if (var4 != null && !(var4 instanceof BlockAir)) {
                  return var4 instanceof BlockLiquid;
               }
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean isAttackKeyPressed() {
      return mc.currentScreen == null && KeyboardUtil.matches(mc.gameSettings.keyBindAttack.getKeyCode());
   }

   public static void processEntity(Entity var0) {
      if (var0.canAttackWithItem() && !var0.hitByEntity(mc.thePlayer)) {
         float var2 = (float)mc.thePlayer.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
         float var3 = EnchantmentHelper.getModifierForCreature(mc.thePlayer.getHeldItem(), var0 instanceof EntityLivingBase ? ((EntityLivingBase)var0).getCreatureAttribute() : EnumCreatureAttribute.UNDEFINED);
         int var4 = EnchantmentHelper.K(mc.thePlayer);
         if (mc.thePlayer.isSprinting()) {
            ++var4;
         }

         if (var2 > 0.0F || var3 > 0.0F) {
            boolean var5 = mc.thePlayer.fallDistance > 0.0F && !mc.thePlayer.onGround && !mc.thePlayer.isOnLadder() && !mc.thePlayer.isInWater() && !mc.thePlayer.isPotionActive(Potion.blindness) && mc.thePlayer.ridingEntity == null;
            if (var5 && var2 > 0.0F) {
               var2 *= 1.5F;
            }

            var2 += var3;
            boolean var6 = false;
            int var7 = EnchantmentHelper.h(mc.thePlayer);
            if (var0 instanceof EntityLivingBase && var7 > 0 && !var0.isBurning()) {
               var6 = true;
               var0.setFire(1);
            }

            double var8 = var0.motionX;
            double var10 = var0.motionY;
            double var12 = var0.motionZ;
            if (var0.attackEntityFrom(DamageSource.causePlayerDamage(mc.thePlayer), var2)) {
               if (var4 > 0) {
                  label90: {
                     var0.addVelocity((double)(-net.minecraft.util.MathHelper.sin(mc.thePlayer.rotationYaw * (float)Math.PI / 180.0F) * (float)var4 * 0.5F), 0.1, (double)(net.minecraft.util.MathHelper.cos(mc.thePlayer.rotationYaw * (float)Math.PI / 180.0F) * (float)var4 * 0.5F));
                     KillAura var14 = (KillAura)((KillAura)Client.getModuleManager().getObjectForClass(KillAura.class)).getModule();
                     if (var14.isEnabled() && !KillAura.modeSetting_4.getText_2().equalsIgnoreCase("None")) {
                        if (KillAura.modeSetting_4.getText_2().equalsIgnoreCase("0.6")) {
                           EntityPlayerSP var10000 = mc.thePlayer;
                           var10000.motionX *= 0.6;
                           var10000 = mc.thePlayer;
                           var10000.motionZ *= 0.6;
                        }

                        if (!KillAura.modeSetting_4.getText_2().equalsIgnoreCase("Hypixel")) {
                           break label90;
                        }

                        if (AntiVelocity.ticksSinceKnockback >= AntiVelocity.kbDelayTicks) {
                           EntityPlayerSP var17 = mc.thePlayer;
                           var17.motionX *= 0.6;
                           var17 = mc.thePlayer;
                           var17.motionZ *= 0.6;
                        }

                        EntityPlayerSP var19 = mc.thePlayer;
                        var19.motionX *= 0.6;
                        var19 = mc.thePlayer;
                        var19.motionZ *= 0.6;
                        mc.thePlayer.setSprinting(false);
                     }

                     EntityPlayerSP var21 = mc.thePlayer;
                     var21.motionX *= 0.6;
                     var21 = mc.thePlayer;
                     var21.motionZ *= 0.6;
                     mc.thePlayer.setSprinting(false);
                  }
               }

               if (var0 instanceof EntityPlayerMP && var0.velocityChanged) {
                  ((EntityPlayerMP)var0).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(var0));
                  var0.velocityChanged = false;
                  var0.motionX = var8;
                  var0.motionY = var10;
                  var0.motionZ = var12;
               }

               if (var5) {
                  mc.thePlayer.onCriticalHit(var0);
               }

               if (var3 > 0.0F) {
                  mc.thePlayer.onEnchantmentCritical(var0);
               }

               if (var2 >= 18.0F) {
                  mc.thePlayer.triggerAchievement(AchievementList.overkill);
               }

               mc.thePlayer.setLastAttacker(var0);
               if (var0 instanceof EntityLivingBase) {
                  EnchantmentHelper.applyThornEnchantments((EntityLivingBase)var0, mc.thePlayer);
               }

               EnchantmentHelper.applyArthropodEnchantments(mc.thePlayer, var0);
               if (var0 instanceof EntityLivingBase) {
                  mc.thePlayer.addStat(StatList.damageDealtStat, Math.round(var2 * 10.0F));
                  if (var7 > 0) {
                     var0.setFire(var7 * 4);
                  }
               }

               mc.thePlayer.addExhaustion(0.3F);
            }

            if (var6) {
               var0.extinguish();
            }
         }
      }

   }

   public static boolean hasBlockBelow() {
      AxisAlignedBB var0 = mc.thePlayer.getEntityBoundingBox().offset((double)0.0F, (double)-1.0F, (double)0.0F);
      return !mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var0).isEmpty();
   }

   public static boolean matches(double var0, double var2, double var4) {
      AxisAlignedBB var6 = mc.thePlayer.getEntityBoundingBox().offset(var0, var4, var2);
      return mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var6).isEmpty();
   }

   public static boolean matches(double var0, double var2) {
      return matches(var0, var2, (double)-1.0F);
   }

   public static boolean hasBlockAbove() {
      AxisAlignedBB var0 = mc.thePlayer.getEntityBoundingBox().offset((double)0.0F, (double)1.0F, (double)0.0F);
      return !mc.theWorld.getCollidingBoundingBoxes(mc.thePlayer, var0).isEmpty();
   }

   public static boolean isStandingInLiquid() {
      AxisAlignedBB var1 = mc.thePlayer.getEntityBoundingBox();
      if (var1 == null) {
         return false;
      } else {
         var1 = var1.D(0.01, (double)0.0F, 0.01).offset((double)0.0F, -0.01, (double)0.0F);
         boolean var2 = false;
         int var3 = (int)var1.minY;

         for(int var4 = net.minecraft.util.MathHelper.floorDouble(var1.minX); var4 < net.minecraft.util.MathHelper.floorDouble(var1.maxX + (double)1.0F); ++var4) {
            for(int var5 = net.minecraft.util.MathHelper.floorDouble(var1.minZ); var5 < net.minecraft.util.MathHelper.floorDouble(var1.maxZ + (double)1.0F); ++var5) {
               Block var6 = mc.theWorld.getBlockState(new BlockPos(var4, var3, var5)).getBlock();
               if (var6 != Blocks.air) {
                  if (!(var6 instanceof BlockLiquid)) {
                     return false;
                  }

                  var2 = true;
               }
            }
         }

         return var2;
      }
   }

   public static boolean isMoving() {
      return mc.gameSettings.keyBindForward.L() || mc.gameSettings.keyBindBack.L() || mc.gameSettings.keyBindLeft.L() || mc.gameSettings.keyBindRight.L() || mc.thePlayer.movementInput.moveForward != 0.0F || mc.thePlayer.movementInput.moveStrafe != 0.0F;
   }

   public static boolean isEntityPlayer(EntityPlayer var0) {
      return FriendManager.isEntityPlayer(var0);
   }

   public static boolean isBlockPos(BlockPos var0, double var1) {
      return isBlockPos(var0, mc.thePlayer.posX, mc.thePlayer.posY + (double)mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ, var1);
   }
}
