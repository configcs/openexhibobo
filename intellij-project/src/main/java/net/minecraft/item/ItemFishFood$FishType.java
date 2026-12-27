package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.Map;

public enum ItemFishFood$FishType {
   COD(0, "cod", 2, 0.1F, 5, 0.6F),
   SALMON(1, "salmon", 2, 0.1F, 6, 0.8F),
   CLOWNFISH(2, "clownfish", 1, 0.1F),
   PUFFERFISH(3, "pufferfish", 1, 0.1F);

   public static final Map META_LOOKUP = Maps.newHashMap();
   public final int meta;
   public final String unlocalizedName;
   public final int uncookedHealAmount;
   public final float uncookedSaturationModifier;
   public final int cookedHealAmount;
   public final float cookedSaturationModifier;
   public boolean cookable = false;
   public static final ItemFishFood$FishType[] $VALUES = U();

   ItemFishFood$FishType(int arg2, String arg3, int arg4, float arg5, int arg6, float arg7) {
      this.meta = arg2;
      this.unlocalizedName = arg3;
      this.uncookedHealAmount = arg4;
      this.uncookedSaturationModifier = arg5;
      this.cookedHealAmount = arg6;
      this.cookedSaturationModifier = arg7;
      this.cookable = true;
   }

   ItemFishFood$FishType(int arg2, String arg3, int arg4, float arg5) {
      this.meta = arg2;
      this.unlocalizedName = arg3;
      this.uncookedHealAmount = arg4;
      this.uncookedSaturationModifier = arg5;
      this.cookedHealAmount = 0;
      this.cookedSaturationModifier = 0.0F;
      this.cookable = false;
   }

   public int getMetadata() {
      return this.meta;
   }

   public String getUnlocalizedName() {
      return this.unlocalizedName;
   }

   public int getUncookedHealAmount() {
      return this.uncookedHealAmount;
   }

   public float getUncookedSaturationModifier() {
      return this.uncookedSaturationModifier;
   }

   public int getCookedHealAmount() {
      return this.cookedHealAmount;
   }

   public float getCookedSaturationModifier() {
      return this.cookedSaturationModifier;
   }

   public boolean canCook() {
      return this.cookable;
   }

   public static ItemFishFood$FishType byMetadata(int var0) {
      ItemFishFood$FishType var1 = (ItemFishFood$FishType)META_LOOKUP.get(var0);
      return var1 == null ? COD : var1;
   }

   public static ItemFishFood$FishType byItemStack(ItemStack var0) {
      return var0.getItem() instanceof ItemFishFood ? byMetadata(var0.getMetadata()) : COD;
   }

   public static ItemFishFood$FishType[] U() {
      return new ItemFishFood$FishType[]{COD, SALMON, CLOWNFISH, PUFFERFISH};
   }

   static {
      for (ItemFishFood$FishType var9 : values()) {
         META_LOOKUP.put(var9.getMetadata(), var9);
      }
   }
}
