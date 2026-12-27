package net.minecraft.client.resources;

import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

public class ResourcePackRepository$Entry {
   public final File resourcePackFile;
   public IResourcePack reResourcePack;
   public PackMetadataSection rePackMetadataSection;
   public BufferedImage texturePackIcon;
   public ResourceLocation locationTexturePackIcon;
   final ResourcePackRepository Z;

   public ResourcePackRepository$Entry(ResourcePackRepository var1, File var2) {
      this.Z = var1;
      this.resourcePackFile = var2;
   }

   public void updateResourcePack() throws IOException {
      this.reResourcePack = (IResourcePack)(this.resourcePackFile.isDirectory() ? new FolderResourcePack(this.resourcePackFile) : new FileResourcePack(this.resourcePackFile));
      this.rePackMetadataSection = (PackMetadataSection)this.reResourcePack.getPackMetadata(this.Z.rprMetadataSerializer, "pack");

      try {
         this.texturePackIcon = this.reResourcePack.getPackImage();
      } catch (IOException var2) {
      }

      if (this.texturePackIcon == null) {
         this.texturePackIcon = this.Z.rprDefaultResourcePack.getPackImage();
      }

      this.closeResourcePack();
   }

   public void bindTexturePackIcon(TextureManager var1) {
      if (this.locationTexturePackIcon == null) {
         this.locationTexturePackIcon = var1.getDynamicTextureLocation("texturepackicon", new DynamicTexture(this.texturePackIcon));
      }

      var1.bindTexture(this.locationTexturePackIcon);
   }

   public void closeResourcePack() {
      if (this.reResourcePack instanceof Closeable) {
         IOUtils.closeQuietly((Closeable)this.reResourcePack);
      }

   }

   public IResourcePack getResourcePack() {
      return this.reResourcePack;
   }

   public String getResourcePackName() {
      return this.reResourcePack.getPackName();
   }

   public String getTexturePackDescription() {
      return this.rePackMetadataSection == null ? String.valueOf(EnumChatFormatting.RED) + "Invalid pack.mcmeta (or missing 'pack' section)" : this.rePackMetadataSection.getPackDescription().getFormattedText();
   }

   public int w() {
      return this.rePackMetadataSection.getPackFormat();
   }

   public boolean equals(Object var1) {
      return this == var1 ? true : (var1 instanceof ResourcePackRepository$Entry ? this.toString().equals(var1.toString()) : false);
   }

   public int hashCode() {
      return this.toString().hashCode();
   }

   public String toString() {
      return String.format("%s:%s:%d", this.resourcePackFile.getName(), this.resourcePackFile.isDirectory() ? "folder" : "zip", this.resourcePackFile.lastModified());
   }
}
