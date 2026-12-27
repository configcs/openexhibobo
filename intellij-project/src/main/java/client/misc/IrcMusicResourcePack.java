package client.misc;

import com.google.common.collect.Sets;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

public class IrcMusicResourcePack implements IResourcePack {
   public final File file;
   public final String musicName;

   public IrcMusicResourcePack(File var1, String var2) {
      this.file = var1;
      this.musicName = var2;
   }

   public InputStream getInputStream(ResourceLocation var1) throws IOException {
      return new FileInputStream(this.file);
   }

   public boolean resourceExists(ResourceLocation var1) {
      return this.file.exists();
   }

   public Set getResourceDomains() {
      return Sets.newHashSet(new String[]{"ircmusic"});
   }

   public IMetadataSection getPackMetadata(IMetadataSerializer var1, String var2) throws IOException {
      return null;
   }

   public BufferedImage getPackImage() throws IOException {
      return null;
   }

   public String getPackName() {
      return "IRC Music: " + this.musicName;
   }
}
