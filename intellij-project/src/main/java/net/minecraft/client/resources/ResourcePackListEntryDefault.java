package net.minecraft.client.resources;

import com.google.gson.JsonParseException;
import java.io.IOException;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourcePackListEntryDefault extends ResourcePackListEntry {
   public static final Logger logger = LogManager.getLogger();
   public final IResourcePack z;
   public final ResourceLocation resourcePackIcon;

   public ResourcePackListEntryDefault(GuiScreenResourcePacks var1) {
      super(var1);
      this.z = this.mc.getResourcePackRepository().rprDefaultResourcePack;

      DynamicTexture var2;
      try {
         var2 = new DynamicTexture(this.z.getPackImage());
      } catch (IOException var4) {
         var2 = TextureUtil.missingTexture;
      }

      this.resourcePackIcon = this.mc.getTextureManager().getDynamicTextureLocation("texturepackicon", var2);
   }

   public int F() {
      return 1;
   }

   public String G() {
      try {
         PackMetadataSection var1 = (PackMetadataSection)this.z.getPackMetadata(this.mc.getResourcePackRepository().rprMetadataSerializer, "pack");
         if (var1 != null) {
            return var1.getPackDescription().getFormattedText();
         }
      } catch (JsonParseException var2) {
         logger.error("Couldn't load metadata info", var2);
      } catch (IOException var3) {
         logger.error("Couldn't load metadata info", var3);
      }

      String var10000 = String.valueOf(EnumChatFormatting.RED);
      return var10000 + "Missing pack.mcmeta :(";
   }

   public boolean x() {
      return false;
   }

   public boolean c() {
      return false;
   }

   public boolean s() {
      return false;
   }

   public boolean m() {
      return false;
   }

   public String L() {
      return "Default";
   }

   public void l() {
      this.mc.getTextureManager().bindTexture(this.resourcePackIcon);
   }

   public boolean L2() {
      return false;
   }
}
