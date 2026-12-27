package net.minecraft.client.resources.model;

import java.util.List;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public class SimpleBakedModel implements IBakedModel {
   public final List generalQuads;
   public final List faceQuads;
   public final boolean ambientOcclusion;
   public final boolean C;
   public final TextureAtlasSprite texture;
   public final ItemCameraTransforms cameraTransforms;

   public SimpleBakedModel(List var1, List var2, boolean var3, boolean var4, TextureAtlasSprite var5, ItemCameraTransforms var6) {
      this.generalQuads = var1;
      this.faceQuads = var2;
      this.ambientOcclusion = var3;
      this.C = var4;
      this.texture = var5;
      this.cameraTransforms = var6;
   }

   public List getFaceQuads(EnumFacing var1) {
      return (List)this.faceQuads.get(var1.ordinal());
   }

   public List getGeneralQuads() {
      return this.generalQuads;
   }

   public boolean isAmbientOcclusion() {
      return this.ambientOcclusion;
   }

   public boolean W() {
      return this.C;
   }

   public boolean isBuiltInRenderer() {
      return false;
   }

   public TextureAtlasSprite getParticleTexture() {
      return this.texture;
   }

   public ItemCameraTransforms getItemCameraTransforms() {
      return this.cameraTransforms;
   }
}
