package net.minecraft.client.resources;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.InsecureTextureException;
import java.util.HashMap;
import net.minecraft.client.Minecraft;

public class SkinManager$3 implements Runnable {
   final GameProfile J;
   final boolean M;
   final SkinManager$SkinAvailableCallback h;
   final SkinManager d;

   SkinManager$3(SkinManager var1, GameProfile var2, boolean var3, SkinManager$SkinAvailableCallback var4) {
      this.d = var1;
      this.J = var2;
      this.M = var3;
      this.h = var4;
   }

   public void run() {
      HashMap var1 = Maps.newHashMap();

      try {
         var1.putAll(this.d.sessionService.getTextures(this.J, this.M));
      } catch (InsecureTextureException var3) {
      }

      if (var1.isEmpty() && this.J.getId().equals(Minecraft.getMinecraft().getSession().getProfile().getId())) {
         this.J.getProperties().clear();
         this.J.getProperties().putAll(Minecraft.getMinecraft().getProfileProperties());
         var1.putAll(this.d.sessionService.getTextures(this.J, false));
      }

      Minecraft.getMinecraft().addScheduledTask((Runnable)(new SkinManager$3$1(this, var1)));
   }
}
