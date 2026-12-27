package client.misc;

import client.minecraft.ConnectedParser;
import client.minecraft.EmptyModel;
import client.minecraft.ModelConditionList;
import client.minecraft.ModelExpressionVariable;
import client.minecraft.ModelPart;
import client.minecraft.ModelPartGroup;
import client.minecraft.optifine.ModelJsonParser;
import client.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class CustomEntityModelManager {
   public static final String ENTITY = "entity";
   public static final String TEXTURE = "texture";
   public static final String SHADOWSIZE = "shadowSize";
   public static final String TYPE_KEY = "type";
   public static final String TEXTURESIZE = "textureSize";
   public static final String USEPLAYERTEXTURE = "usePlayerTexture";
   public static final String MODELS = "models";
   public static final String ANIMATIONS = "animations";
   public static final String ID_KEY = "id";
   public static final String BASEID = "baseId";
   public static final String MODEL = "model";
   public static final String MODEL_TYPE_KEY = "type";
   public static final String PART = "part";
   public static final String ATTACH = "attach";
   public static final String INVERTAXIS = "invertAxis";
   public static final String MIRRORTEXTURE = "mirrorTexture";
   public static final String TRANSLATE = "translate";
   public static final String ROTATE = "rotate";
   public static final String SCALE = "scale";
   public static final String BOXES = "boxes";
   public static final String SPRITES = "sprites";
   public static final String SUBMODEL = "submodel";
   public static final String SUBMODELS = "submodels";
   public static final String TEXTUREOFFSET = "textureOffset";
   public static final String COORDINATES = "coordinates";
   public static final String SIZEADD = "sizeAdd";
   public static final String ENTITYMODEL = "EntityModel";
   public static final String ENTITYMODELPART = "EntityModelPart";

   public static ModelPartGroup computeModelPartGroup(JsonObject var0, String var1) {
      ConnectedParser var3 = new ConnectedParser("CustomEntityModels");
      String var4 = var3.getBaseName(var1);
      String var5 = var3.getDirectory(var1);
      String var6 = JsonUtil.getString(var0, "texture");
      int[] var7 = JsonUtil.computeValueArray(var0.get("textureSize"), 2);
      float var8 = JsonUtil.getFloat(var0, "shadowSize", -1.0F);
      JsonArray var9 = (JsonArray)var0.get("models");
      requireNonNull(var9, "Missing models");
      HashMap var10 = new HashMap();
      ArrayList var11 = new ArrayList();
      int var12 = 0;
      if (var12 < var9.size()) {
         JsonObject var13 = (JsonObject)var9.get(var12);
         inheritBaseModel(var13, var10);
         loadExternalModel(var13, var10, var5);
         registerModelById(var13, var10);
         ModelPart var14 = computeModelPart(var13, var7, var5);
         if (var14 != null) {
            var11.add(var14);
         }

         ++var12;
      }

      ModelPart[] var16 = (ModelPart[])var11.toArray(new ModelPart[var11.size()]);
      ResourceLocation var17 = null;
      if (var6 != null) {
         var17 = computeResourceLocation(var5, var6, ".png");
      }

      ModelPartGroup var18 = new ModelPartGroup(var4, var5, var17, var16, var8);
      return var18;
   }

   public static void inheritBaseModel(JsonObject var0, Map var1) {
      String var3 = JsonUtil.getString(var0, "baseId");
      if (var3 != null) {
         JsonObject var4 = (JsonObject)var1.get(var3);
         if (var4 == null) {
            Config.warn("BaseID not found: " + var3);
         }

         copyMissingFields(var4, var0);
      }

   }

   public static void loadExternalModel(JsonObject var0, Map var1, String var2) {
      String var3 = JsonUtil.getString(var0, "model");
      if (var3 != null) {
         ResourceLocation var4 = computeResourceLocation(var2, var3, ".jpm");

         try {
            JsonObject var5 = getJsonObjectForResourceLocation(var4);
            if (var5 == null) {
               Config.warn("Model not found: " + String.valueOf(var4));
               return;
            }

            copyMissingFields(var5, var0);
         } catch (IOException var6) {
            String var9 = var6.getClass().getName();
            Config.error(var9 + ": " + var6.getMessage());
         } catch (JsonParseException var7) {
            String var10000 = var7.getClass().getName();
            Config.error(var10000 + ": " + var7.getMessage());
         } catch (Exception var8) {
            var8.printStackTrace();
         }
      }

   }

   public static void copyMissingFields(JsonObject var0, JsonObject var1) {
      for(Map.Entry var4 : var0.entrySet()) {
         if (!((String)var4.getKey()).equals("id") && !var1.has((String)var4.getKey())) {
            var1.add((String)var4.getKey(), (JsonElement)var4.getValue());
         }
      }

   }

   public static ResourceLocation computeResourceLocation(String var0, String var1, String var2) {
      if (!var1.endsWith(var2)) {
         var1 = var1 + var2;
      }

      if (!var1.contains("/")) {
         var1 = var0 + "/" + var1;
      } else if (var1.startsWith("./")) {
         var1 = var0 + "/" + var1.substring(2);
      } else if (var1.startsWith("~/")) {
         var1 = "optifine/" + var1.substring(2);
      }

      return new ResourceLocation(var1);
   }

   public static void registerModelById(JsonObject var0, Map var1) {
      String var3 = JsonUtil.getString(var0, "id");
      if (var3 != null) {
         if (var3.length() < 1) {
            Config.warn("Empty model ID: " + var3);
         }

         if (var1.containsKey(var3)) {
            Config.warn("Duplicate model ID: " + var3);
         }

         var1.put(var3, var0);
      }

   }

   public static ModelPart computeModelPart(JsonObject var0, int[] var1, String var2) {
      String var4 = JsonUtil.getString(var0, "part");
      requireNonNull(var4, "Model part not specified, missing \"replace\" or \"attachTo\".");
      boolean var5 = JsonUtil.isJsonObject(var0, "attach", false);
      EmptyModel var6 = new EmptyModel();
      if (var1 != null) {
         var6.textureWidth = var1[0];
         var6.textureHeight = var1[1];
      }

      ModelConditionList var7 = null;
      JsonArray var8 = (JsonArray)var0.get("animations");
      if (var8 != null) {
         ArrayList var9 = new ArrayList();
         int var10 = 0;
         if (var10 < var8.size()) {
            JsonObject var11 = (JsonObject)var8.get(var10);
            Iterator var12 = var11.entrySet().iterator();
            if (var12.hasNext()) {
               Map.Entry var13 = (Map.Entry)var12.next();
               String var14 = (String)var13.getKey();
               String var15 = ((JsonElement)var13.getValue()).getAsString();
               ModelExpressionVariable var16 = new ModelExpressionVariable(var14, var15);
               var9.add(var16);
            }

            ++var10;
         }

         if (var9.size() > 0) {
            ModelExpressionVariable[] var19 = (ModelExpressionVariable[])var9.toArray(new ModelExpressionVariable[var9.size()]);
            var7 = new ModelConditionList(var19);
         }
      }

      ModelRenderer var17 = ModelJsonParser.computeModelRenderer(var0, var6, var1, var2);
      ModelPart var20 = new ModelPart(var4, var5, var17, var7);
      return var20;
   }

   public static void requireNonNull(Object var0, String var1) {
      if (var0 == null) {
         throw new JsonParseException(var1);
      }
   }

   public static JsonObject getJsonObjectForResourceLocation(ResourceLocation var0) throws IOException, JsonParseException {
      InputStream var1 = Config.getResourceStream(var0);
      if (var1 == null) {
         return null;
      } else {
         String var2 = Config.readText(var1, "ASCII");
         var1.close();
         JsonParser var3 = new JsonParser();
         JsonObject var4 = (JsonObject)var3.parse(var2);
         return var4;
      }
   }
}
