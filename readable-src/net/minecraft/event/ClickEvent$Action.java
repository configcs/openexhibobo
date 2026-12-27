package net.minecraft.event;

import com.google.common.collect.Maps;
import java.util.Map;

public enum ClickEvent$Action {
   OPEN_URL("open_url", true),
   OPEN_FILE("open_file", false),
   RUN_COMMAND("run_command", true),
   TWITCH_USER_INFO("twitch_user_info", false),
   SUGGEST_COMMAND("suggest_command", true),
   CHANGE_PAGE("change_page", true);

   public static final Map nameMapping = Maps.newHashMap();
   public final boolean allowedInChat;
   public final String canonicalName;
   public static final ClickEvent$Action[] $VALUES = a();

   ClickEvent$Action(String arg2, boolean arg3) {
      this.canonicalName = arg2;
      this.allowedInChat = arg3;
   }

   public boolean shouldAllowInChat() {
      return this.allowedInChat;
   }

   public String getCanonicalName() {
      return this.canonicalName;
   }

   public static ClickEvent$Action getValueByCanonicalName(String var0) {
      return (ClickEvent$Action)nameMapping.get(var0);
   }

   public static ClickEvent$Action[] a() {
      return new ClickEvent$Action[]{OPEN_URL, OPEN_FILE, RUN_COMMAND, TWITCH_USER_INFO, SUGGEST_COMMAND, CHANGE_PAGE};
   }

   static {
      for (ClickEvent$Action var9 : values()) {
         nameMapping.put(var9.getCanonicalName(), var9);
      }
   }
}
