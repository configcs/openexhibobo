package net.minecraft.client.renderer.block.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModelBlock {
   public static final Logger LOGGER = LogManager.getLogger();
   static final Gson SERIALIZER = (new GsonBuilder()).registerTypeAdapter(ModelBlock.class, new ModelBlock$Deserializer()).registerTypeAdapter(BlockPart.class, new BlockPart$Deserializer()).registerTypeAdapter(BlockPartFace.class, new BlockPartFace$Deserializer()).registerTypeAdapter(BlockFaceUV.class, new BlockFaceUV$Deserializer()).registerTypeAdapter(ItemTransformVec3f.class, new ItemTransformVec3f$Deserializer()).registerTypeAdapter(ItemCameraTransforms.class, new ItemCameraTransforms$Deserializer()).create();
   public final List elements;
   public final boolean gui3d;
   public final boolean L;
   public ItemCameraTransforms cameraTransforms;
   public String name;
   public final Map textures;
   public ModelBlock parent;
   public ResourceLocation parentLocation;

   public static ModelBlock deserialize(Reader var0) {
      return (ModelBlock)SERIALIZER.fromJson(var0, ModelBlock.class);
   }

   public static ModelBlock deserialize(String var0) {
      return deserialize((Reader)(new StringReader(var0)));
   }

   public ModelBlock(List var1, Map var2, boolean var3, boolean var4, ItemCameraTransforms var5) {
      this((ResourceLocation)null, var1, var2, var3, var4, var5);
   }

   public ModelBlock(ResourceLocation var1, Map var2, boolean var3, boolean var4, ItemCameraTransforms var5) {
      this(var1, Collections.emptyList(), var2, var3, var4, var5);
   }

   public ModelBlock(ResourceLocation var1, List var2, Map var3, boolean var4, boolean var5, ItemCameraTransforms var6) {
      this.name = "";
      this.elements = var2;
      this.L = var4;
      this.gui3d = var5;
      this.textures = var3;
      this.parentLocation = var1;
      this.cameraTransforms = var6;
   }

   public List getElements() {
      return this.hasParent() ? this.parent.getElements() : this.elements;
   }

   public boolean hasParent() {
      return this.parent != null;
   }

   public boolean isAmbientOcclusion() {
      return this.hasParent() ? this.parent.isAmbientOcclusion() : this.L;
   }

   public boolean isGui3d() {
      return this.gui3d;
   }

   public boolean isResolved() {
      return this.parentLocation == null || this.parent != null && this.parent.isResolved();
   }

   public void getParentFromMap(Map var1) {
      if (this.parentLocation != null) {
         this.parent = (ModelBlock)var1.get(this.parentLocation);
      }

   }

   public boolean isTexturePresent(String var1) {
      return !"missingno".equals(this.resolveTextureName(var1));
   }

   public String resolveTextureName(String var1) {
      if (!this.startsWithHash(var1)) {
         var1 = "#" + var1;
      }

      return this.resolveTextureName(var1, new ModelBlock$Bookkeep(this));
   }

   public String resolveTextureName(String var1, ModelBlock$Bookkeep var2) {
      if (this.startsWithHash(var1)) {
         if (this == var2.modelExt) {
            LOGGER.warn("Unable to resolve texture due to upward reference: " + var1 + " in " + this.name);
            return "missingno";
         } else {
            String var3 = (String)this.textures.get(var1.substring(1));
            if (var3 == null && this.hasParent()) {
               var3 = this.parent.resolveTextureName(var1, var2);
            }

            var2.modelExt = this;
            if (var3 != null && this.startsWithHash(var3)) {
               var3 = var2.model.resolveTextureName(var3, var2);
            }

            return var3 != null && !this.startsWithHash(var3) ? var3 : "missingno";
         }
      } else {
         return var1;
      }
   }

   public boolean startsWithHash(String var1) {
      return var1.charAt(0) == '#';
   }

   public ResourceLocation getParentLocation() {
      return this.parentLocation;
   }

   public ModelBlock getRootModel() {
      return this.hasParent() ? this.parent.getRootModel() : this;
   }

   public ItemCameraTransforms getAllTransforms() {
      ItemTransformVec3f var1 = this.getTransform(ItemCameraTransforms$TransformType.THIRD_PERSON);
      ItemTransformVec3f var2 = this.getTransform(ItemCameraTransforms$TransformType.FIRST_PERSON);
      ItemTransformVec3f var3 = this.getTransform(ItemCameraTransforms$TransformType.HEAD);
      ItemTransformVec3f var4 = this.getTransform(ItemCameraTransforms$TransformType.GUI);
      ItemTransformVec3f var5 = this.getTransform(ItemCameraTransforms$TransformType.GROUND);
      ItemTransformVec3f var6 = this.getTransform(ItemCameraTransforms$TransformType.FIXED);
      return new ItemCameraTransforms(var1, var2, var3, var4, var5, var6);
   }

   public ItemTransformVec3f getTransform(ItemCameraTransforms$TransformType var1) {
      return this.parent != null && !this.cameraTransforms.l(var1) ? this.parent.getTransform(var1) : this.cameraTransforms.getTransform(var1);
   }

   public static void checkModelHierarchy(Map var0) {
      for(ModelBlock var3 : client.util.DecompilerRuntime.<ModelBlock>asIterable(var0.values())) {
         try {
            ModelBlock var4 = var3.parent;

            for(ModelBlock var5 = var4.parent; var4 != var5; var5 = var5.parent.parent) {
               var4 = var4.parent;
            }

            throw new ModelBlock$LoopException();
         } catch (NullPointerException var6) {
         }
      }

   }
}
