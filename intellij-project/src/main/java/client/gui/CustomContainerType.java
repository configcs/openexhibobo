package client.gui;

public enum CustomContainerType {
   ANVIL,
   BEACON,
   BREWING_STAND,
   CHEST,
   CRAFTING,
   DISPENSER,
   ENCHANTMENT,
   FURNACE,
   HOPPER,
   HORSE,
   VILLAGER,
   SHULKER_BOX,
   CREATIVE,
   INVENTORY;

   public static final CustomContainerType[] VALUES = values();
   public static final CustomContainerType[] customContainerTypeArray = getCustomContainerTypeArray();

   public static CustomContainerType[] getCustomContainerTypeArray() {
      return new CustomContainerType[]{
         ANVIL, BEACON, BREWING_STAND, CHEST, CRAFTING, DISPENSER, ENCHANTMENT, FURNACE, HOPPER, HORSE, VILLAGER, SHULKER_BOX, CREATIVE, INVENTORY
      };
   }
}
