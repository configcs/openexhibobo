package client.util;

import java.util.Arrays;
import java.util.List;

public class WeaponProfile {
   public final int fireDelayTicks;
   public final int recoilResetTicks;
   public final int magazineSize;
   public final float recoilPerTick;
   public final float maxRecoil;
   public final List itemIds;

   public WeaponProfile(int var1, int var2, int var3, float var4, float var5, Integer[] var6) {
      this.fireDelayTicks = var1;
      this.recoilResetTicks = var2;
      this.magazineSize = var3;
      this.recoilPerTick = var4;
      this.maxRecoil = var5;
      this.itemIds = Arrays.asList(var6);
   }

   public int getFireDelay() {
      return this.fireDelayTicks;
   }

   public int getRecoilResetTicks() {
      return this.recoilResetTicks;
   }

   public int getMagazineSize() {
      return this.magazineSize;
   }

   public float getAmount() {
      return this.recoilPerTick;
   }

   public float getAmount_2() {
      return this.maxRecoil;
   }

   public boolean matches(int var1) {
      return this.itemIds.contains(var1);
   }
}
