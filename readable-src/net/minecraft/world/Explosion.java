package net.minecraft.world;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class Explosion {
   public final boolean isFlaming;
   public final boolean isSmoking;
   public final Random explosionRNG;
   public final World worldObj;
   public final double I;
   public final double j;
   public final double h;
   public final Entity exploder;
   public final float explosionSize;
   public final List affectedBlockPositions;
   public final Map playerKnockbackMap;
   public static final String a = "random.explode";

   public Explosion(World var1, Entity var2, double var3, double var5, double var7, float var9, List var10) {
      this(var1, var2, var3, var5, var7, var9, false, true, var10);
   }

   public Explosion(World var1, Entity var2, double var3, double var5, double var7, float var9, boolean var10, boolean var11, List var12) {
      this(var1, var2, var3, var5, var7, var9, var10, var11);
      this.affectedBlockPositions.addAll(var12);
   }

   public Explosion(World var1, Entity var2, double var3, double var5, double var7, float var9, boolean var10, boolean var11) {
      this.explosionRNG = new Random();
      this.affectedBlockPositions = Lists.newArrayList();
      this.playerKnockbackMap = Maps.newHashMap();
      this.worldObj = var1;
      this.exploder = var2;
      this.explosionSize = var9;
      this.I = var3;
      this.j = var5;
      this.h = var7;
      this.isFlaming = var10;
      this.isSmoking = var11;
   }

   public void doExplosionA() {
      HashSet var2 = Sets.newHashSet();
      boolean var3 = true;
      int var4 = 0;
      if (var4 < 16) {
         int var5 = 0;
         if (var5 < 16) {
            int var6 = 0;
            if (var6 < 16) {
               if (var4 == 0 || var4 == 15 || var5 == 0 || var5 == 15 || var6 == 0 || var6 == 15) {
                  double var7 = (double)((float)var4 / 15.0F * 2.0F - 1.0F);
                  double var9 = (double)((float)var5 / 15.0F * 2.0F - 1.0F);
                  double var11 = (double)((float)var6 / 15.0F * 2.0F - 1.0F);
                  double var13 = Math.sqrt(var7 * var7 + var9 * var9 + var11 * var11);
                  var7 /= var13;
                  var9 /= var13;
                  var11 /= var13;
                  float var15 = this.explosionSize * (0.7F + this.worldObj.rand.nextFloat() * 0.6F);
                  double var16 = this.I;
                  double var18 = this.j;
                  double var20 = this.h;
                  float var22 = 0.3F;
                  if (var15 > 0.0F) {
                     BlockPos var23 = new BlockPos(var16, var18, var20);
                     IBlockState var24 = this.worldObj.getBlockState(var23);
                     if (var24.getBlock().getMaterial() != Material.air) {
                        float var25 = this.exploder != null ? this.exploder.getExplosionResistance(this, this.worldObj, var23, var24) : var24.getBlock().getExplosionResistance((Entity)null);
                        var15 -= (var25 + 0.3F) * 0.3F;
                     }

                     if (var15 > 0.0F && (this.exploder == null || this.exploder.verifyExplosion(this, this.worldObj, var23, var24, var15))) {
                        var2.add(var23);
                     }

                     double var10000 = var16 + var7 * (double)0.3F;
                     var10000 = var18 + var9 * (double)0.3F;
                     var10000 = var20 + var11 * (double)0.3F;
                     var15 -= 0.22500001F;
                  }
               }

               ++var6;
            }

            ++var5;
         }

         ++var4;
      }

      this.affectedBlockPositions.addAll(var2);
      float var32 = this.explosionSize * 2.0F;
      int var34 = MathHelper.floorDouble(this.I - (double)var32 - (double)1.0F);
      int var36 = MathHelper.floorDouble(this.I + (double)var32 + (double)1.0F);
      int var38 = MathHelper.floorDouble(this.j - (double)var32 - (double)1.0F);
      int var8 = MathHelper.floorDouble(this.j + (double)var32 + (double)1.0F);
      int var40 = MathHelper.floorDouble(this.h - (double)var32 - (double)1.0F);
      int var10 = MathHelper.floorDouble(this.h + (double)var32 + (double)1.0F);
      List var42 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder, new AxisAlignedBB((double)var34, (double)var38, (double)var40, (double)var36, (double)var8, (double)var10));
      Vec3 var12 = new Vec3(this.I, this.j, this.h);
      int var43 = 0;
      if (var43 < var42.size()) {
         Entity var14 = (Entity)var42.get(var43);
         if (!var14.isImmuneToExplosions()) {
            double var46 = var14.getDistance(this.I, this.j, this.h) / (double)var32;
            if (var46 <= (double)1.0F) {
               double var17 = var14.posX - this.I;
               double var19 = var14.posY + (double)var14.getEyeHeight() - this.j;
               double var21 = var14.posZ - this.h;
               double var50 = (double)MathHelper.sqrt_double(var17 * var17 + var19 * var19 + var21 * var21);
               if (var50 != (double)0.0F) {
                  var17 /= var50;
                  var19 /= var50;
                  var21 /= var50;
                  double var51 = (double)this.worldObj.getBlockDensity(var12, var14.getEntityBoundingBox());
                  double var27 = ((double)1.0F - var46) * var51;
                  var14.attackEntityFrom(DamageSource.setExplosionSource(this), (float)((int)((var27 * var27 + var27) / (double)2.0F * (double)8.0F * (double)var32 + (double)1.0F)));
                  double var29 = EnchantmentProtection.z(var14, var27);
                  var14.motionX += var17 * var29;
                  var14.motionY += var19 * var29;
                  var14.motionZ += var21 * var29;
                  if (var14 instanceof EntityPlayer && !((EntityPlayer)var14).capabilities.disableDamage) {
                     this.playerKnockbackMap.put((EntityPlayer)var14, new Vec3(var17 * var27, var19 * var27, var21 * var27));
                  }
               }
            }
         }

         ++var43;
      }

   }

   public void doExplosionB(boolean var1) {
      this.worldObj.playSoundEffect(this.I, this.j, this.h, "random.explode", 4.0F, (1.0F + (this.worldObj.rand.nextFloat() - this.worldObj.rand.nextFloat()) * 0.2F) * 0.7F);
      if (this.explosionSize >= 2.0F && this.isSmoking) {
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.I, this.j, this.h, (double)1.0F, (double)0.0F, (double)0.0F, new int[0]);
      } else {
         this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, this.I, this.j, this.h, (double)1.0F, (double)0.0F, (double)0.0F, new int[0]);
      }

      if (this.isSmoking) {
         for(BlockPos var4 : client.util.DecompilerRuntime.<BlockPos>asIterable(this.affectedBlockPositions)) {
            Block var5 = this.worldObj.getBlockState(var4).getBlock();
            if (var1) {
               double var6 = (double)((float)var4.getX() + this.worldObj.rand.nextFloat());
               double var8 = (double)((float)var4.getY() + this.worldObj.rand.nextFloat());
               double var10 = (double)((float)var4.getZ() + this.worldObj.rand.nextFloat());
               double var12 = var6 - this.I;
               double var14 = var8 - this.j;
               double var16 = var10 - this.h;
               double var18 = (double)MathHelper.sqrt_double(var12 * var12 + var14 * var14 + var16 * var16);
               var12 /= var18;
               var14 /= var18;
               var16 /= var18;
               double var20 = (double)0.5F / (var18 / (double)this.explosionSize + 0.1);
               var20 *= (double)(this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3F);
               var12 *= var20;
               var14 *= var20;
               var16 *= var20;
               this.worldObj.spawnParticle(EnumParticleTypes.EXPLOSION_NORMAL, (var6 + this.I * (double)1.0F) / (double)2.0F, (var8 + this.j * (double)1.0F) / (double)2.0F, (var10 + this.h * (double)1.0F) / (double)2.0F, var12, var14, var16, new int[0]);
               this.worldObj.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, var6, var8, var10, var12, var14, var16, new int[0]);
            }

            if (var5.getMaterial() != Material.air) {
               if (var5.canDropFromExplosion(this)) {
                  var5.dropBlockAsItemWithChance(this.worldObj, var4, this.worldObj.getBlockState(var4), 1.0F / this.explosionSize, 0);
               }

               this.worldObj.setBlockState(var4, Blocks.air.getDefaultState(), 3);
               var5.onBlockDestroyedByExplosion(this.worldObj, var4, this);
            }
         }
      }

      if (this.isFlaming) {
         for(BlockPos var23 : client.util.DecompilerRuntime.<BlockPos>asIterable(this.affectedBlockPositions)) {
            if (this.worldObj.getBlockState(var23).getBlock().getMaterial() == Material.air && this.worldObj.getBlockState(var23.down()).getBlock().a() && this.explosionRNG.nextInt(3) == 0) {
               this.worldObj.setBlockState(var23, Blocks.fire.getDefaultState());
            }
         }
      }

   }

   public Map getPlayerKnockbackMap() {
      return this.playerKnockbackMap;
   }

   public EntityLivingBase getExplosivePlacedBy() {
      return this.exploder == null ? null : (this.exploder instanceof EntityTNTPrimed ? ((EntityTNTPrimed)this.exploder).getTntPlacedBy() : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase)this.exploder : null));
   }

   public void clearAffectedBlockPositions() {
      this.affectedBlockPositions.clear();
   }

   public List getAffectedBlockPositions() {
      return this.affectedBlockPositions;
   }
}
