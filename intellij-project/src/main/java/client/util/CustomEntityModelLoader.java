package client.util;

import client.minecraft.ModelConditionList;
import client.minecraft.ModelPart;
import client.minecraft.ModelPartGroup;
import client.minecraft.ModelTextureBinding;
import client.minecraft.optifine.ModelRegistry;
import client.misc.CustomEntityModel;
import client.misc.CustomEntityModelManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class CustomEntityModelLoader {
   public static boolean hasCustomModels = false;
   public static Map originalEntityRenderers;
   public static Map originalTileEntityRenderers;

   public static void reload() {
      Map var1 = getEntityRenderMap();
      Map var2 = getTileEntityRenderMap();
      if (var1 == null) {
         Config.warn("Entity render map not found, custom entity models are DISABLED.");
      }

      if (var2 == null) {
         Config.warn("Tile entity render map not found, custom entity models are DISABLED.");
      }

      hasCustomModels = false;
      var1.clear();
      var2.clear();
      var1.putAll(originalEntityRenderers);
      var2.putAll(originalTileEntityRenderers);
      if (Config.isCustomEntityModels()) {
         ResourceLocation[] var3 = getResourceArray();
         int var4 = 0;
         if (var4 < var3.length) {
            ResourceLocation var5 = var3[var4];
            Config.info("CustomEntityModel: " + var5.getResourcePath());
            ModelTextureBinding var6 = getModelTextureBindingForResourceLocation(var5);
            if (var6 != null) {
               Class var7 = var6.getEntityClass();
               if (var7 != null) {
                  if (var6 instanceof Render) {
                     var1.put(var7, (Render)var6);
                  }

                  if (var6 instanceof TileEntitySpecialRenderer) {
                     var2.put(var7, (TileEntitySpecialRenderer)var6);
                  }

                  Config.warn("Unknown renderer type: " + var6.getClass().getName());
                  hasCustomModels = true;
               }
            }

            ++var4;
         }
      }

   }

   public static Map getEntityRenderMap() {
      RenderManager var0 = Minecraft.getMinecraft().getRenderManager();
      Map var1 = var0.G();
      if (var1 == null) {
         return null;
      } else {
         if (originalEntityRenderers == null) {
            originalEntityRenderers = new HashMap(var1);
         }

         return var1;
      }
   }

   public static Map getTileEntityRenderMap() {
      Map var0 = TileEntityRendererDispatcher.instance.mapSpecialRenderers;
      if (originalTileEntityRenderers == null) {
         originalTileEntityRenderers = new HashMap(var0);
      }

      return var0;
   }

   public static ResourceLocation[] getResourceArray() {
      String var1 = "optifine/cem/";
      String var2 = ".jem";
      ArrayList var3 = new ArrayList();
      String[] var4 = ModelRegistry.getTextArray();

      for(int var5 = 0; var5 < var4.length; ++var5) {
         String var6 = var4[var5];
         String var7 = var1 + var6 + var2;
         ResourceLocation var8 = new ResourceLocation(var7);
         if (Config.hasResource(var8)) {
            var3.add(var8);
         }
      }

      ResourceLocation[] var9 = (ResourceLocation[])var3.toArray(new ResourceLocation[var3.size()]);
      return var9;
   }

   public static ModelTextureBinding getModelTextureBindingForResourceLocation(ResourceLocation var0) {
      try {
         JsonObject var1 = CustomEntityModelManager.getJsonObjectForResourceLocation(var0);
         ModelTextureBinding var2 = computeModelTextureBinding(var1, var0.getResourcePath());
         return var2;
      } catch (IOException var3) {
         String var6 = var3.getClass().getName();
         Config.error(var6 + ": " + var3.getMessage());
         return null;
      } catch (JsonParseException var4) {
         String var10000 = var4.getClass().getName();
         Config.error(var10000 + ": " + var4.getMessage());
         return null;
      } catch (Exception var5) {
         var5.printStackTrace();
         return null;
      }
   }

   public static ModelTextureBinding computeModelTextureBinding(JsonObject var0, String var1) {
      ModelPartGroup var2 = CustomEntityModelManager.computeModelPartGroup(var0, var1);
      String var3 = var2.getText();
      CustomEntityModel var4 = ModelRegistry.computeCustomEntityModel(var3);
      requireNonNull(var4, "Entity not found: " + var3);
      Class var5 = var4.getClazz();
      requireNonNull(var5, "Entity class not found: " + var3);
      ModelTextureBinding var6 = computeModelTextureBinding(var4, var2);
      if (var6 == null) {
         return null;
      } else {
         var6.setEntityClass(var5);
         return var6;
      }
   }

   public static ModelTextureBinding computeModelTextureBinding(CustomEntityModel var0, ModelPartGroup var1) {
      ResourceLocation var2 = var1.getResource();
      ModelPart[] var3 = var1.getModelPartArray();
      float var4 = var1.getAmount();
      if (var4 < 0.0F) {
         var4 = var0.getAmount();
      }

      ModelBase var5 = var0.getModelBase();
      if (var5 == null) {
         return null;
      } else {
         ModelPartResolver var6 = new ModelPartResolver(var0, var5, var3);
         if (!isCustomEntityModel(var0, var5, var3, var6)) {
            return null;
         } else {
            ModelTextureBinding var7 = var0.computeModelTextureBinding(var5, var4);
            if (var7 == null) {
               throw new JsonParseException("Entity renderer is null, model: " + var0.getText() + ", adapter: " + var0.getClass().getName());
            } else {
               if (var2 != null) {
                  var7.setTextureLocation(var2);
               }

               return var7;
            }
         }
      }
   }

   public static boolean isCustomEntityModel(CustomEntityModel var0, ModelBase var1, ModelPart[] var2, ModelPartResolver var3) {
      int var5 = 0;
      if (var5 < var2.length) {
         ModelPart var6 = var2[var5];
         if (!isCustomEntityModel(var0, var1, var6, var3)) {
            return false;
         }

         ++var5;
      }

      return true;
   }

   public static boolean isCustomEntityModel(CustomEntityModel var0, ModelBase var1, ModelPart var2, ModelPartResolver var3) {
      String var5 = var2.getText();
      ModelRenderer var6 = var0.computeModelRenderer(var1, var5);
      if (var6 == null) {
         Config.warn("Model part not found: " + var5 + ", model: " + String.valueOf(var1));
         return false;
      } else {
         if (!var2.isAttach()) {
            if (var6.cubeList != null) {
               var6.cubeList.clear();
            }

            if (var6.p != null) {
               var6.p.clear();
            }

            if (var6.childModels != null) {
               ModelRenderer[] var7 = var0.getModelRendererArrayForModelBase(var1);
               Set var8 = Collections.newSetFromMap(new IdentityHashMap());
               var8.addAll(Arrays.asList(var7));
               List var9 = var6.childModels;
               Iterator var10 = var9.iterator();
               if (var10.hasNext()) {
                  ModelRenderer var11 = (ModelRenderer)var10.next();
                  if (!var8.contains(var11)) {
                     var10.remove();
                  }
               }
            }
         }

         var6.addChild(var2.getModelRenderer());
         ModelConditionList var12 = var2.getModelConditionList();
         if (var12 != null) {
            var3.setModelRenderer(var2.getModelRenderer());
            var3.setModelRenderer_2(var6);
            if (!var12.isModelFactory(var3)) {
               return false;
            }

            var2.getModelRenderer().Y(var12);
         }

         return true;
      }
   }

   public static void requireNonNull(Object var0, String var1) {
      if (var0 == null) {
         throw new JsonParseException(var1);
      }
   }

   public static boolean isEnabled() {
      return hasCustomModels;
   }
}
