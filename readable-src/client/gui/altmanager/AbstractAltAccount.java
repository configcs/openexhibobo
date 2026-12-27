package client.gui.altmanager;

import client.security.AuthenticationException;
import client.util.SessionData;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import javax.imageio.ImageIO;
import net.minecraft.util.ResourceLocation;

public abstract class AbstractAltAccount {
   public final String accountTypeName;
   public ResourceLocation resource;
   public BufferedImage bufferedImage;
   public static final ThreadPoolExecutor executor = (ThreadPoolExecutor)Executors.newFixedThreadPool(10);
   public static final String AVATAR_URL = "https://minotar.net/avatar/%s";

   public AbstractAltAccount(String var1) {
      this.accountTypeName = var1;
   }

   public ResourceLocation getResource() {
      return this.resource;
   }

   public BufferedImage getBufferedImage() {
      return this.bufferedImage;
   }

   public void setResource(ResourceLocation var1) {
      this.resource = var1;
   }

   public void loadHeadResource(String var1) {
      if (this.getResource() == null) {
         executor.execute(() -> this.lambda$loadHeadResource$0((java.lang.String)null));
      }

   }

   public final String getText_2() {
      return this.accountTypeName;
   }

   public abstract String getText();

   public abstract void setUsername(String var1);

   public abstract SessionData getSessionData();

   public abstract void refreshSession() throws AuthenticationException, IOException;

   public abstract void serialize(Map var1);

   public abstract void deserialize(Map var1);

   public void lambda$loadHeadResource$0(String var1) {
      try {
         this.bufferedImage = ImageIO.read(new URL(String.format("https://minotar.net/avatar/%s", var1)));
      } catch (IOException var3) {
         var3.printStackTrace();
      }

   }
}
