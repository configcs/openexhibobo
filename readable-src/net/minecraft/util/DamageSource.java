package net.minecraft.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.world.Explosion;

public class DamageSource {
   public static DamageSource inFire = (new DamageSource("inFire")).K();
   public static DamageSource lightningBolt = new DamageSource("lightningBolt");
   public static DamageSource onFire = (new DamageSource("onFire")).V().K();
   public static DamageSource lava = (new DamageSource("lava")).K();
   public static DamageSource inWall = (new DamageSource("inWall")).V();
   public static DamageSource drown = (new DamageSource("drown")).V();
   public static DamageSource starve = (new DamageSource("starve")).V().u();
   public static DamageSource cactus = new DamageSource("cactus");
   public static DamageSource fall = (new DamageSource("fall")).V();
   public static DamageSource outOfWorld = (new DamageSource("outOfWorld")).V().q();
   public static DamageSource generic = (new DamageSource("generic")).V();
   public static DamageSource magic = (new DamageSource("magic")).V().H();
   public static DamageSource Q = (new DamageSource("wither")).V();
   public static DamageSource anvil = new DamageSource("anvil");
   public static DamageSource fallingBlock = new DamageSource("fallingBlock");
   public boolean H;
   public boolean z;
   public boolean S;
   public float hungerDamage = 0.3F;
   public boolean C;
   public boolean K;
   public boolean difficultyScaled;
   public boolean L;
   public boolean n;
   public String damageType;

   public static DamageSource causeMobDamage(EntityLivingBase var0) {
      return new EntityDamageSource("mob", var0);
   }

   public static DamageSource causePlayerDamage(EntityPlayer var0) {
      return new EntityDamageSource("player", var0);
   }

   public static DamageSource causeArrowDamage(EntityArrow var0, Entity var1) {
      return (new EntityDamageSourceIndirect("arrow", var0, var1)).U();
   }

   public static DamageSource causeFireballDamage(EntityFireball var0, Entity var1) {
      return var1 == null ? (new EntityDamageSourceIndirect("onFire", var0, var0)).K().U() : (new EntityDamageSourceIndirect("fireball", var0, var1)).K().U();
   }

   public static DamageSource causeThrownDamage(Entity var0, Entity var1) {
      return (new EntityDamageSourceIndirect("thrown", var0, var1)).U();
   }

   public static DamageSource causeIndirectMagicDamage(Entity var0, Entity var1) {
      return (new EntityDamageSourceIndirect("indirectMagic", var0, var1)).V().H();
   }

   public static DamageSource causeThornsDamage(Entity var0) {
      return (new EntityDamageSource("thorns", var0)).setIsThornsDamage().H();
   }

   public static DamageSource setExplosionSource(Explosion var0) {
      return var0 != null && var0.getExplosivePlacedBy() != null ? (new EntityDamageSource("explosion.player", var0.getExplosivePlacedBy())).setDifficultyScaled().o() : (new DamageSource("explosion")).setDifficultyScaled().o();
   }

   public boolean i() {
      return this.K;
   }

   public DamageSource U() {
      this.K = true;
      return this;
   }

   public boolean G() {
      return this.n;
   }

   public DamageSource o() {
      this.n = true;
      return this;
   }

   public boolean T() {
      return this.H;
   }

   public float getHungerDamage() {
      return this.hungerDamage;
   }

   public boolean R() {
      return this.z;
   }

   public boolean t() {
      return this.S;
   }

   public DamageSource(String var1) {
      this.damageType = var1;
   }

   public Entity getSourceOfDamage() {
      return this.getEntity();
   }

   public Entity getEntity() {
      return null;
   }

   public DamageSource V() {
      this.H = true;
      this.hungerDamage = 0.0F;
      return this;
   }

   public DamageSource q() {
      this.z = true;
      return this;
   }

   public DamageSource u() {
      this.S = true;
      this.hungerDamage = 0.0F;
      return this;
   }

   public DamageSource K() {
      this.C = true;
      return this;
   }

   public IChatComponent getDeathMessage(EntityLivingBase var1) {
      EntityLivingBase var2 = var1.getAttackingEntity();
      String var3 = "death.attack." + this.damageType;
      String var4 = var3 + ".player";
      return var2 != null && StatCollector.canTranslate(var4) ? new ChatComponentTranslation(var4, new Object[]{var1.getDisplayName(), var2.getDisplayName()}) : new ChatComponentTranslation(var3, new Object[]{var1.getDisplayName()});
   }

   public boolean b() {
      return this.C;
   }

   public String getDamageType() {
      return this.damageType;
   }

   public DamageSource setDifficultyScaled() {
      this.difficultyScaled = true;
      return this;
   }

   public boolean isDifficultyScaled() {
      return this.difficultyScaled;
   }

   public boolean O() {
      return this.L;
   }

   public DamageSource H() {
      this.L = true;
      return this;
   }

   public boolean isCreativePlayer() {
      Entity var1 = this.getEntity();
      return var1 instanceof EntityPlayer && ((EntityPlayer)var1).capabilities.isCreativeMode;
   }
}
