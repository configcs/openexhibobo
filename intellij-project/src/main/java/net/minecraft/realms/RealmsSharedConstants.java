package net.minecraft.realms;

import net.minecraft.util.ChatAllowedCharacters;

public class RealmsSharedConstants {
   public static int NETWORK_PROTOCOL_VERSION;
   public static int b;
   public static String VERSION_STRING;
   public static char[] ILLEGAL_FILE_CHARACTERS;

   static {
      String var8 = "1.8.9";
      NETWORK_PROTOCOL_VERSION = (int)-830448483780526033L;
      b = (int)-7438282477862387692L;
      VERSION_STRING = var8;
      ILLEGAL_FILE_CHARACTERS = ChatAllowedCharacters.allowedCharactersArray;
   }
}
