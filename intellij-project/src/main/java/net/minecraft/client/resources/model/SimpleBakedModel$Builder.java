package net.minecraft.client.resources.model;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BreakingFour;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.EnumFacing;

public class SimpleBakedModel$Builder {
   public final List builderGeneralQuads;
   public final List builderFaceQuads;
   public final boolean builderAmbientOcclusion;
   public TextureAtlasSprite builderTexture;
   public boolean builderGui3d;
   public ItemCameraTransforms builderCameraTransforms;
   public static final String b = "Missing particle!";

   public SimpleBakedModel$Builder(ModelBlock var1) {
      this(var1.isAmbientOcclusion(), var1.isGui3d(), var1.getAllTransforms());
   }

   public SimpleBakedModel$Builder(IBakedModel var1, TextureAtlasSprite var2) {
      this(var1.isAmbientOcclusion(), var1.W(), var1.getItemCameraTransforms());
      this.builderTexture = var1.getParticleTexture();

      for(EnumFacing var7 : EnumFacing.values()) {
         this.addFaceBreakingFours(var1, var2, var7);
      }

      this.addGeneralBreakingFours(var1, var2);
   }

   public void addFaceBreakingFours(IBakedModel var1, TextureAtlasSprite var2, EnumFacing var3) {
      for(BakedQuad var6 : client.util.DecompilerRuntime.<BakedQuad>asIterable(var1.getFaceQuads(var3))) {
         this.addFaceQuad(var3, new BreakingFour(var6, var2));
      }

   }

   public void addGeneralBreakingFours(IBakedModel var1, TextureAtlasSprite var2) {
      for(BakedQuad var5 : client.util.DecompilerRuntime.<BakedQuad>asIterable(var1.getGeneralQuads())) {
         this.addGeneralQuad(new BreakingFour(var5, var2));
      }

   }

   public SimpleBakedModel$Builder(boolean var1, boolean var2, ItemCameraTransforms var3) {
      this.builderGeneralQuads = Lists.newArrayList();
      this.builderFaceQuads = Lists.newArrayListWithCapacity(6);

      for(EnumFacing var10000 : EnumFacing.values()) {
         this.builderFaceQuads.add(Lists.newArrayList());
      }

      this.builderAmbientOcclusion = var1;
      this.builderGui3d = var2;
      this.builderCameraTransforms = var3;
   }

   public SimpleBakedModel$Builder addFaceQuad(EnumFacing var1, BakedQuad var2) {
      ((List)this.builderFaceQuads.get(var1.ordinal())).add(var2);
      return this;
   }

   public SimpleBakedModel$Builder addGeneralQuad(BakedQuad var1) {
      this.builderGeneralQuads.add(var1);
      return this;
   }

   public SimpleBakedModel$Builder setTexture(TextureAtlasSprite var1) {
      this.builderTexture = var1;
      return this;
   }

   public IBakedModel makeBakedModel() {
      if (this.builderTexture == null) {
         throw new RuntimeException("Missing particle!");
      } else {
         return new SimpleBakedModel(this.builderGeneralQuads, this.builderFaceQuads, this.builderAmbientOcclusion, this.builderGui3d, this.builderTexture, this.builderCameraTransforms);
      }
   }
}
