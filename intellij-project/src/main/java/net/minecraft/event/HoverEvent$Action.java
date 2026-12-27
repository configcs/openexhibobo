package net.minecraft.event;

import com.google.common.collect.Maps;
import java.util.Map;

public enum HoverEvent$Action {
   SHOW_TEXT("show_text", true),
   SHOW_ACHIEVEMENT("show_achievement", true),
   SHOW_ITEM("show_item", true),
   SHOW_ENTITY("show_entity", true);

   public static final Map nameMapping = Maps.newHashMap();
   public final boolean allowedInChat;
   public final String canonicalName;
   public static final HoverEvent$Action[] $VALUES = e();

   HoverEvent$Action(String arg2, boolean arg3) {
      this.canonicalName = arg2;
      this.allowedInChat = arg3;
   }

   public boolean shouldAllowInChat() {
      return this.allowedInChat;
   }

   public String getCanonicalName() {
      return this.canonicalName;
   }

   public static HoverEvent$Action getValueByCanonicalName(String var0) {
      return (HoverEvent$Action)nameMapping.get(var0);
   }

   public static HoverEvent$Action[] e() {
      return new HoverEvent$Action[]{SHOW_TEXT, SHOW_ACHIEVEMENT, SHOW_ITEM, SHOW_ENTITY};
   }

   static {
      for (HoverEvent$Action var9 : values()) {
         nameMapping.put(var9.getCanonicalName(), var9);
      }
   }
}
