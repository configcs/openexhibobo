package net.minecraft.client.resources;

import com.google.common.cache.CacheLoader;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import net.minecraft.client.Minecraft;

public class SkinManager$1 extends CacheLoader {
   SkinManager$1(SkinManager var1) {
   }

   public Map load(GameProfile var1) throws Exception {
      return Minecraft.getMinecraft().getSessionService().getTextures(var1, false);
   }

   public Object load(Object var1) throws Exception {
      return this.load((GameProfile)var1);
   }
}
