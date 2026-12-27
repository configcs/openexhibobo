package net.minecraft.client.network;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import net.minecraft.client.resources.SkinManager$SkinAvailableCallback;
import net.minecraft.util.ResourceLocation;

public class NetworkPlayerInfo$1 implements SkinManager$SkinAvailableCallback {
   final NetworkPlayerInfo Z;

   NetworkPlayerInfo$1(NetworkPlayerInfo var1) {
      this.Z = var1;
   }

   @Override
   public void skinAvailable(Type var1, ResourceLocation var2, MinecraftProfileTexture var3) {
      switch (NetworkPlayerInfo$2.o[var1.ordinal()]) {
         case 1:
            this.Z.locationSkin = var2;
            this.Z.skinType = var3.getMetadata("model");
            if (this.Z.skinType == null) {
               this.Z.skinType = "default";
            }
            break;
         case 2:
            this.Z.locationCape = var2;
      }
   }
}
