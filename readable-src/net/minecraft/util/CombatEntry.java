package net.minecraft.util;

import net.minecraft.entity.EntityLivingBase;

public class CombatEntry {
   public final DamageSource damageSrc;
   public final int D;
   public final float q;
   public final float x;
   public final String W;
   public final float fallDistance;

   public CombatEntry(DamageSource var1, int var2, float var3, float var4, String var5, float var6) {
      this.damageSrc = var1;
      this.D = var2;
      this.q = var4;
      this.x = var3;
      this.W = var5;
      this.fallDistance = var6;
   }

   public DamageSource getDamageSrc() {
      return this.damageSrc;
   }

   public float N() {
      return this.q;
   }

   public boolean isLivingDamageSrc() {
      return this.damageSrc.getEntity() instanceof EntityLivingBase;
   }

   public String G() {
      return this.W;
   }

   public IChatComponent getDamageSrcDisplayName() {
      return this.getDamageSrc().getEntity() == null ? null : this.getDamageSrc().getEntity().getDisplayName();
   }

   public float getDamageAmount() {
      return this.damageSrc == DamageSource.outOfWorld ? Float.MAX_VALUE : this.fallDistance;
   }
}
