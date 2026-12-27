package net.minecraft.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;

// $FF: synthetic class
public class NetworkPlayerInfo$2 {
   static final int[] o = new int[Type.values().length];

   static {
      try {
         o[Type.SKIN.ordinal()] = 1;
      } catch (NoSuchFieldError var2) {
      }

      try {
         o[Type.CAPE.ordinal()] = 2;
      } catch (NoSuchFieldError var1) {
      }

   }
}
