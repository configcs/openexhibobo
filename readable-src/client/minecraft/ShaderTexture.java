package client.minecraft;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import net.minecraft.client.resources.data.AnimationMetadataSectionSerializer;
import net.minecraft.client.resources.data.FontMetadataSection;
import net.minecraft.client.resources.data.FontMetadataSectionSerializer;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.client.resources.data.LanguageMetadataSectionSerializer;
import net.minecraft.client.resources.data.PackMetadataSection;
import net.minecraft.client.resources.data.PackMetadataSectionSerializer;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.resources.data.TextureMetadataSectionSerializer;
import org.apache.commons.io.IOUtils;

public class ShaderTexture extends AbstractTexture {
   public String texturePath;
   public static final IMetadataSerializer iMetadataSerializer = getIMetadataSerializer();

   public ShaderTexture(String var1) {
      this.texturePath = var1;
   }

   public void loadTexture(IResourceManager var1) throws IOException {
      this.deleteGlTexture();
      InputStream var2 = Shaders.computeInputStream(this.texturePath);
      if (var2 == null) {
         throw new FileNotFoundException("Shader texture not found: " + this.texturePath);
      } else {
         try {
            BufferedImage var3 = net.minecraft.client.renderer.texture.TextureUtil.readBufferedImage(var2);
            TextureMetadataSection var4 = computeTextureMetadataSection(this.texturePath, new TextureMetadataSection(false, false, new ArrayList()));
            net.minecraft.client.renderer.texture.TextureUtil.uploadTextureImageAllocate(this.getGlTextureId(), var3, var4.o(), var4.M());
         } finally {
            IOUtils.closeQuietly(var2);
         }

      }
   }

   public static TextureMetadataSection computeTextureMetadataSection(String var0, TextureMetadataSection var1) {
      String var2 = var0 + ".mcmeta";
      String var3 = "texture";
      InputStream var4 = Shaders.computeInputStream(var2);
      if (var4 != null) {
         IMetadataSerializer var5 = iMetadataSerializer;
         BufferedReader var6 = new BufferedReader(new InputStreamReader(var4));

         TextureMetadataSection var10;
         try {
            JsonObject var8 = (new JsonParser()).parse(var6).getAsJsonObject();
            TextureMetadataSection var16 = (TextureMetadataSection)var5.parseMetadataSection(var3, var8);
            if (var16 != null) {
               TextureMetadataSection var7 = var16;
               return var7;
            }

            var10 = var1;
         } catch (RuntimeException var14) {
            ShadersLogger.warn("Error reading metadata: " + var2);
            String var10000 = var14.getClass().getName();
            ShadersLogger.warn(var10000 + ": " + var14.getMessage());
            TextureMetadataSection var9 = var1;
            return var9;
         } finally {
            IOUtils.closeQuietly(var6);
            IOUtils.closeQuietly(var4);
         }

         return var10;
      } else {
         return var1;
      }
   }

   public static IMetadataSerializer getIMetadataSerializer() {
      IMetadataSerializer var0 = new IMetadataSerializer();
      var0.registerMetadataSectionType(new TextureMetadataSectionSerializer(), TextureMetadataSection.class);
      var0.registerMetadataSectionType(new FontMetadataSectionSerializer(), FontMetadataSection.class);
      var0.registerMetadataSectionType(new AnimationMetadataSectionSerializer(), AnimationMetadataSection.class);
      var0.registerMetadataSectionType(new PackMetadataSectionSerializer(), PackMetadataSection.class);
      var0.registerMetadataSectionType(new LanguageMetadataSectionSerializer(), LanguageMetadataSection.class);
      return var0;
   }
}
