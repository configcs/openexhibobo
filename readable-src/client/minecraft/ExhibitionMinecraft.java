package client.minecraft;

import exhibition.Client;
import exhibition.ProgressScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfiguration;
import net.minecraft.client.renderer.texture.TextureManager;
import org.lwjgl.LWJGLException;

public class ExhibitionMinecraft extends Minecraft {
   public ExhibitionMinecraft(GameConfiguration var1) {
      super(var1);
   }

   public void drawSplashScreen(TextureManager var1) throws LWJGLException {
      try {
         ProgressScreen var2 = new ProgressScreen(var1, this);

         try {
            Client.INSTANCE = new Client(var2);
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      } catch (RuntimeException var5) {
         var5.printStackTrace();
      }

      super.drawSplashScreen(var1);
   }
}
