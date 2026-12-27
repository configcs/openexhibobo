package net.minecraft.entity.item;

import com.google.common.collect.Maps;
import java.util.Map;

public enum EntityMinecart$EnumMinecartType {
   RIDEABLE(0, "MinecartRideable"),
   CHEST(1, "MinecartChest"),
   FURNACE(2, "MinecartFurnace"),
   TNT(3, "MinecartTNT"),
   SPAWNER(4, "MinecartSpawner"),
   HOPPER(5, "MinecartHopper"),
   COMMAND_BLOCK(6, "MinecartCommandBlock");

   public static final Map ID_LOOKUP = Maps.newHashMap();
   public final int networkID;
   public final String name;
   public static final EntityMinecart$EnumMinecartType[] $VALUES = H();

   EntityMinecart$EnumMinecartType(int arg2, String arg3) {
      this.networkID = arg2;
      this.name = arg3;
   }

   public int getNetworkID() {
      return this.networkID;
   }

   public String getName() {
      return this.name;
   }

   public static EntityMinecart$EnumMinecartType byNetworkID(int var0) {
      EntityMinecart$EnumMinecartType var1 = (EntityMinecart$EnumMinecartType)ID_LOOKUP.get(var0);
      return var1 == null ? RIDEABLE : var1;
   }

   public static EntityMinecart$EnumMinecartType[] H() {
      return new EntityMinecart$EnumMinecartType[]{RIDEABLE, CHEST, FURNACE, TNT, SPAWNER, HOPPER, COMMAND_BLOCK};
   }

   static {
      for (EntityMinecart$EnumMinecartType var9 : values()) {
         ID_LOOKUP.put(var9.getNetworkID(), var9);
      }
   }
}
