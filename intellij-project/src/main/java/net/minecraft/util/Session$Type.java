package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Map;

public enum Session$Type {
   LEGACY("legacy"),
   MOJANG("mojang");

   public static final Map SESSION_TYPES = Maps.newHashMap();
   public final String sessionType;
   public static final Session$Type[] $VALUES = K();

   Session$Type(String arg2) {
      this.sessionType = arg2;
   }

   public static Session$Type setSessionType(String var0) {
      return (Session$Type)SESSION_TYPES.get(var0.toLowerCase());
   }

   public static Session$Type[] K() {
      return new Session$Type[]{LEGACY, MOJANG};
   }

   static {
      for (Session$Type var9 : values()) {
         SESSION_TYPES.put(var9.sessionType, var9);
      }
   }
}
