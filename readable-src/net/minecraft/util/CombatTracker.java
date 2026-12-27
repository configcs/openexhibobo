package net.minecraft.util;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;

public class CombatTracker {
   public final List combatEntries = Lists.newArrayList();
   public final EntityLivingBase fighter;
   public int L;
   public int k;
   public int Y;
   public boolean q;
   public boolean v;
   public String A;

   public CombatTracker(EntityLivingBase var1) {
      this.fighter = var1;
   }

   public void J() {
      this.B();
      if (this.fighter.isOnLadder()) {
         Block var2 = this.fighter.worldObj.getBlockState(new BlockPos(this.fighter.posX, this.fighter.getEntityBoundingBox().minY, this.fighter.posZ)).getBlock();
         if (var2 == Blocks.ladder) {
            this.A = "ladder";
         } else if (var2 == Blocks.vine) {
            this.A = "vines";
         }
      } else if (this.fighter.isInWater()) {
         this.A = "water";
      }

   }

   public void trackDamage(DamageSource var1, float var2, float var3) {
      this.reset();
      this.J();
      CombatEntry var4 = new CombatEntry(var1, this.fighter.ticksExisted, var2, var3, this.A, this.fighter.fallDistance);
      this.combatEntries.add(var4);
      this.L = this.fighter.ticksExisted;
      this.v = true;
      if (var4.isLivingDamageSrc() && !this.q && this.fighter.isEntityAlive()) {
         this.q = true;
         this.k = this.fighter.ticksExisted;
         this.Y = this.k;
         this.fighter.X();
      }

   }

   public IChatComponent getDeathMessage() {
      if (this.combatEntries.size() == 0) {
         return new ChatComponentTranslation("death.attack.generic", new Object[]{this.fighter.getDisplayName()});
      } else {
         CombatEntry var2 = this.g();
         CombatEntry var3 = (CombatEntry)this.combatEntries.get(this.combatEntries.size() - 1);
         IChatComponent var4 = var3.getDamageSrcDisplayName();
         Entity var5 = var3.getDamageSrc().getEntity();
         Object var6;
         if (var2 != null && var3.getDamageSrc() == DamageSource.fall) {
            IChatComponent var7 = var2.getDamageSrcDisplayName();
            if (var2.getDamageSrc() != DamageSource.fall && var2.getDamageSrc() != DamageSource.outOfWorld) {
               if (var7 != null && (var4 == null || !var7.equals(var4))) {
                  Entity var10 = var2.getDamageSrc().getEntity();
                  ItemStack var9 = var10 instanceof EntityLivingBase ? ((EntityLivingBase)var10).getHeldItem() : null;
                  if (var9 != null && var9.hasDisplayName()) {
                     var6 = new ChatComponentTranslation("death.fell.assist.item", new Object[]{this.fighter.getDisplayName(), var7, var9.getChatComponent()});
                  } else {
                     var6 = new ChatComponentTranslation("death.fell.assist", new Object[]{this.fighter.getDisplayName(), var7});
                  }
               } else if (var4 != null) {
                  ItemStack var8 = var5 instanceof EntityLivingBase ? ((EntityLivingBase)var5).getHeldItem() : null;
                  if (var8 != null && var8.hasDisplayName()) {
                     var6 = new ChatComponentTranslation("death.fell.finish.item", new Object[]{this.fighter.getDisplayName(), var4, var8.getChatComponent()});
                  } else {
                     var6 = new ChatComponentTranslation("death.fell.finish", new Object[]{this.fighter.getDisplayName(), var4});
                  }
               } else {
                  var6 = new ChatComponentTranslation("death.fell.killer", new Object[]{this.fighter.getDisplayName()});
               }
            } else {
               var6 = new ChatComponentTranslation("death.fell.accident." + this.X(var2), new Object[]{this.fighter.getDisplayName()});
            }
         } else {
            var6 = var3.getDamageSrc().getDeathMessage(this.fighter);
         }

         return (IChatComponent)var6;
      }
   }

   public EntityLivingBase k() {
      EntityLivingBase var2 = null;
      EntityPlayer var3 = null;
      float var4 = 0.0F;
      float var5 = 0.0F;

      for(CombatEntry var7 : client.util.DecompilerRuntime.<CombatEntry>asIterable(this.combatEntries)) {
         if (var7.getDamageSrc().getEntity() instanceof EntityPlayer && (var3 == null || var7.N() > var5)) {
            var5 = var7.N();
            var3 = (EntityPlayer)var7.getDamageSrc().getEntity();
         }

         if (var7.getDamageSrc().getEntity() instanceof EntityLivingBase && (var2 == null || var7.N() > var4)) {
            var4 = var7.N();
            var2 = (EntityLivingBase)var7.getDamageSrc().getEntity();
         }
      }

      if (var3 != null && var5 >= var4 / 3.0F) {
         return var3;
      } else {
         return var2;
      }
   }

   public CombatEntry g() {
      CombatEntry var2 = null;
      CombatEntry var3 = null;
      byte var4 = 0;
      float var5 = 0.0F;

      for(int var6 = 0; var6 < this.combatEntries.size(); ++var6) {
         CombatEntry var7 = (CombatEntry)this.combatEntries.get(var6);
         CombatEntry var8 = var6 > 0 ? (CombatEntry)this.combatEntries.get(var6 - 1) : null;
         if ((var7.getDamageSrc() == DamageSource.fall || var7.getDamageSrc() == DamageSource.outOfWorld) && var7.getDamageAmount() > 0.0F && (var2 == null || var7.getDamageAmount() > var5)) {
            if (var6 > 0) {
               var2 = var8;
            } else {
               var2 = var7;
            }

            var5 = var7.getDamageAmount();
         }

         if (var7.G() != null && (var3 == null || var7.N() > (float)var4)) {
            var3 = var7;
         }
      }

      if (var5 > 5.0F && var2 != null) {
         return var2;
      } else if (var4 > 5 && var3 != null) {
         return var3;
      } else {
         return null;
      }
   }

   public String X(CombatEntry var1) {
      return var1.G() == null ? "generic" : var1.G();
   }

   public int f() {
      return this.q ? this.fighter.ticksExisted - this.k : this.Y - this.k;
   }

   public void B() {
      this.A = null;
   }

   public void reset() {
      int var1 = this.q ? 300 : 100;
      if (this.v && (!this.fighter.isEntityAlive() || this.fighter.ticksExisted - this.L > var1)) {
         boolean var2 = this.q;
         this.v = false;
         this.q = false;
         this.Y = this.fighter.ticksExisted;
         if (var2) {
            this.fighter.x();
         }

         this.combatEntries.clear();
      }

   }

   public EntityLivingBase getFighter() {
      return this.fighter;
   }
}
