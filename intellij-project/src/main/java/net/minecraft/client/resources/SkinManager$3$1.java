package net.minecraft.client.resources;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;

public class SkinManager$3$1 implements Runnable {
   final Map m;
   final SkinManager$3 a;

   SkinManager$3$1(SkinManager$3 var1, Map var2) {
      this.a = var1;
      this.m = var2;
   }

   public void run() {
      if (this.m.containsKey(Type.SKIN)) {
         this.a.d.loadSkin((MinecraftProfileTexture)this.m.get(Type.SKIN), Type.SKIN, this.a.h);
      }

      if (this.m.containsKey(Type.CAPE)) {
         this.a.d.loadSkin((MinecraftProfileTexture)this.m.get(Type.CAPE), Type.CAPE, this.a.h);
      }

   }
}
