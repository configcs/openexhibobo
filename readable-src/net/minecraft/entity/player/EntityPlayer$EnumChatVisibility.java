package net.minecraft.entity.player;

public enum EntityPlayer$EnumChatVisibility {
   FULL(0, "options.chat.visibility.full"),
   SYSTEM(1, "options.chat.visibility.system"),
   HIDDEN(2, "options.chat.visibility.hidden");

   public static final EntityPlayer$EnumChatVisibility[] ID_LOOKUP = new EntityPlayer$EnumChatVisibility[values().length];
   public final int chatVisibility;
   public final String resourceKey;
   public static final EntityPlayer$EnumChatVisibility[] w = u();

   EntityPlayer$EnumChatVisibility(int arg2, String arg3) {
      this.chatVisibility = arg2;
      this.resourceKey = arg3;
   }

   public int getChatVisibility() {
      return this.chatVisibility;
   }

   public static EntityPlayer$EnumChatVisibility getEnumChatVisibility(int var0) {
      return ID_LOOKUP[var0 % ID_LOOKUP.length];
   }

   public String getResourceKey() {
      return this.resourceKey;
   }

   public static EntityPlayer$EnumChatVisibility[] u() {
      return new EntityPlayer$EnumChatVisibility[]{FULL, SYSTEM, HIDDEN};
   }

   static {
      for (EntityPlayer$EnumChatVisibility var9 : values()) {
         ID_LOOKUP[var9.chatVisibility] = var9;
      }
   }
}
