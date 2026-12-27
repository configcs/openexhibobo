package net.minecraft.tileentity;

import net.minecraft.entity.item.EntityMinecart$EnumMinecartType;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.WeightedRandom$Item;

public class MobSpawnerBaseLogic$WeightedRandomMinecart extends WeightedRandom$Item {
   public final NBTTagCompound nbtData;
   public final String entityType;

   public MobSpawnerBaseLogic$WeightedRandomMinecart(final MobSpawnerBaseLogic var1, NBTTagCompound var2) {
      this(var1, var2.getCompoundTag("Properties"), var2.getString("Type"), var2.getInteger("Weight"));
   }

   public MobSpawnerBaseLogic$WeightedRandomMinecart(final MobSpawnerBaseLogic var1, NBTTagCompound var2, String var3) {
      this(var1, var2, var3, 1);
   }

   public MobSpawnerBaseLogic$WeightedRandomMinecart(MobSpawnerBaseLogic var1, NBTTagCompound var2, String var3, int var4) {
      super(var4);
      if (var3.equals("Minecart")) {
         if (var2 != null) {
            var3 = EntityMinecart$EnumMinecartType.byNetworkID(var2.getInteger("Type")).getName();
         } else {
            var3 = "MinecartRideable";
         }
      }

      this.nbtData = var2;
      this.entityType = var3;
   }

   public NBTTagCompound toNBT() {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setTag("Properties", this.nbtData);
      var1.setString("Type", this.entityType);
      var1.setInteger("Weight", this.itemWeight);
      return var1;
   }
}
