package client.minecraft.optifine;

import client.minecraft.PlayerItemModel;
import client.minecraft.PlayerModelPart;
import client.misc.CustomEntityModelManager;
import client.util.JsonUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.src.Config;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class ModelJsonParser {
   public static final JsonParser jsonParser = new JsonParser();
   public static final String KEY_TYPE = "type";
   public static final String TEXTURESIZE = "textureSize";
   public static final String USEPLAYERTEXTURE = "usePlayerTexture";
   public static final String MODELS = "models";
   public static final String KEY_ID = "id";
   public static final String BASEID = "baseId";
   public static final String KEY_ENTRY_TYPE = "type";
   public static final String TEXTURE = "texture";
   public static final String TEXTURESIZE_2 = "textureSize";
   public static final String ATTACHTO = "attachTo";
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
   public static final String UVDOWN = "uvDown";
   public static final String UVUP = "uvUp";
   public static final String UVNORTH = "uvNorth";
   public static final String UVSOUTH = "uvSouth";
   public static final String UVWEST = "uvWest";
   public static final String UVEAST = "uvEast";
   public static final String UVFRONT = "uvFront";
   public static final String UVBACK = "uvBack";
   public static final String UVLEFT = "uvLeft";
   public static final String UVRIGHT = "uvRight";
   public static final String PLAYERITEM = "PlayerItem";
   public static final String MODELBOX = "ModelBox";

   public static PlayerItemModel getPlayerItemModelForJsonObject(JsonObject var0) {
      String var2 = JsonUtil.getString(var0, "type");
      if (!Config.equals(var2, "PlayerItem")) {
         throw new JsonParseException("Unknown model type: " + var2);
      } else {
         int[] var3 = JsonUtil.computeValueArray(var0.get("textureSize"), 2);
         validateNotNull(var3, "Missing texture size");
         Dimension var4 = new Dimension(var3[0], var3[1]);
         boolean var5 = JsonUtil.isJsonObject(var0, "usePlayerTexture", false);
         JsonArray var6 = (JsonArray)var0.get("models");
         validateNotNull(var6, "Missing elements");
         HashMap var7 = new HashMap();
         ArrayList var8 = new ArrayList();
         new ArrayList();

         for(int var9 = 0; var9 < var6.size(); ++var9) {
            JsonObject var10 = (JsonObject)var6.get(var9);
            String var11 = JsonUtil.getString(var10, "baseId");
            if (var11 != null) {
               JsonObject var12 = (JsonObject)var7.get(var11);
               if (var12 == null) {
                  Config.warn("BaseID not found: " + var11);
                  continue;
               }

               for(Map.Entry var14 : var12.entrySet()) {
                  if (!var10.has((String)var14.getKey())) {
                     var10.add((String)var14.getKey(), (JsonElement)var14.getValue());
                  }
               }
            }

            String var16 = JsonUtil.getString(var10, "id");
            if (var16 != null) {
               if (!var7.containsKey(var16)) {
                  var7.put(var16, var10);
               } else {
                  Config.warn("Duplicate model ID: " + var16);
               }
            }

            PlayerModelPart var17 = computePlayerModelPart(var10, var4);
            if (var17 != null) {
               var8.add(var17);
            }
         }

         PlayerModelPart[] var15 = (PlayerModelPart[])var8.toArray(new PlayerModelPart[var8.size()]);
         return new PlayerItemModel(var4, var5, var15);
      }
   }

   public static void validateNotNull(Object var0, String var1) {
      if (var0 == null) {
         throw new JsonParseException(var1);
      }
   }

   public static ResourceLocation computeResourceLocation(String var0) {
      int var1 = var0.indexOf(58);
      if (var1 < 0) {
         return new ResourceLocation(var0);
      } else {
         String var2 = var0.substring(0, var1);
         String var3 = var0.substring(var1 + 1);
         return new ResourceLocation(var2, var3);
      }
   }

   public static int getAttachModelIndex(String var0) {
      if (var0 == null) {
         return 0;
      } else if (var0.equals("body")) {
         return 0;
      } else if (var0.equals("head")) {
         return 1;
      } else if (var0.equals("leftArm")) {
         return 2;
      } else if (var0.equals("rightArm")) {
         return 3;
      } else if (var0.equals("leftLeg")) {
         return 4;
      } else if (var0.equals("rightLeg")) {
         return 5;
      } else if (var0.equals("cape")) {
         return 6;
      } else {
         Config.warn("Unknown attachModel: " + var0);
         return 0;
      }
   }

   public static PlayerModelPart computePlayerModelPart(JsonObject var0, Dimension var1) {
      String var2 = JsonUtil.getString(var0, "type");
      if (!Config.equals(var2, "ModelBox")) {
         Config.warn("Unknown model type: " + var2);
         return null;
      } else {
         String var3 = JsonUtil.getString(var0, "attachTo");
         int var4 = getAttachModelIndex(var3);
         CustomModelBase var5 = new CustomModelBase();
         var5.textureWidth = var1.width;
         var5.textureHeight = var1.height;
         ModelRenderer var6 = computeModelRenderer(var0, var5, (int[])null, (String)null);
         PlayerModelPart var7 = new PlayerModelPart(var4, var6);
         return var7;
      }
   }

   public static ModelRenderer computeModelRenderer(JsonObject var0, ModelBase var1, int[] var2, String var3) {
      ModelRenderer var5 = new ModelRenderer(var1);
      String var6 = JsonUtil.getString(var0, "id");
      var5.O(var6);
      float var7 = JsonUtil.getFloat(var0, "scale", 1.0F);
      var5.G = var7;
      var5.z = var7;
      var5.o = var7;
      String var8 = JsonUtil.getString(var0, "texture");
      if (var8 != null) {
         var5.y(CustomEntityModelManager.computeResourceLocation(var3, var8, ".png"));
      }

      int[] var9 = JsonUtil.computeValueArray(var0.get("textureSize"), 2);
      if (var9 == null) {
         var9 = var2;
      }

      if (var9 != null) {
         var5.C(var9[0], var9[1]);
      }

      String var10 = JsonUtil.getString(var0, "invertAxis", "").toLowerCase();
      boolean var11 = var10.contains("x");
      boolean var12 = var10.contains("y");
      boolean var13 = var10.contains("z");
      float[] var14 = JsonUtil.computeAmountArray(var0.get("translate"), 3, new float[3]);
      if (var11) {
         var14[0] = -var14[0];
      }

      if (var12) {
         var14[1] = -var14[1];
      }

      if (var13) {
         var14[2] = -var14[2];
      }

      float[] var15 = JsonUtil.computeAmountArray(var0.get("rotate"), 3, new float[3]);

      for(int var16 = 0; var16 < var15.length; ++var16) {
         var15[var16] = var15[var16] / 180.0F * MathHelper.PI;
      }

      if (var11) {
         var15[0] = -var15[0];
      }

      if (var12) {
         var15[1] = -var15[1];
      }

      if (var13) {
         var15[2] = -var15[2];
      }

      var5.setRotationPoint(var14[0], var14[1], var14[2]);
      var5.rotateAngleX = var15[0];
      var5.rotateAngleY = var15[1];
      var5.rotateAngleZ = var15[2];
      String var27 = JsonUtil.getString(var0, "mirrorTexture", "").toLowerCase();
      boolean var17 = var27.contains("u");
      boolean var18 = var27.contains("v");
      if (var17) {
         var5.mirror = true;
      }

      if (var18) {
         var5.t = true;
      }

      JsonArray var19 = var0.getAsJsonArray("boxes");
      if (var19 != null) {
         for(int var20 = 0; var20 < var19.size(); ++var20) {
            JsonObject var21 = var19.get(var20).getAsJsonObject();
            int[] var22 = JsonUtil.computeValueArray(var21.get("textureOffset"), 2);
            int[][] var23 = getValueMatrixForJsonObject(var21);
            if (var22 == null && var23 == null) {
               throw new JsonParseException("Texture offset not specified");
            }

            float[] var24 = JsonUtil.computeAmountArray(var21.get("coordinates"), 6);
            if (var24 == null) {
               throw new JsonParseException("Coordinates not specified");
            }

            if (var11) {
               var24[0] = -var24[0] - var24[3];
            }

            if (var12) {
               var24[1] = -var24[1] - var24[4];
            }

            if (var13) {
               var24[2] = -var24[2] - var24[5];
            }

            float var25 = JsonUtil.getFloat(var21, "sizeAdd", 0.0F);
            if (var23 != null) {
               var5.i(var23, var24[0], var24[1], var24[2], var24[3], var24[4], var24[5], var25);
            } else {
               var5.setTextureOffset(var22[0], var22[1]);
               var5.addBox(var24[0], var24[1], var24[2], (int)var24[3], (int)var24[4], (int)var24[5], var25);
            }
         }
      }

      JsonArray var28 = var0.getAsJsonArray("sprites");
      if (var28 != null) {
         for(int var29 = 0; var29 < var28.size(); ++var29) {
            JsonObject var31 = var28.get(var29).getAsJsonObject();
            int[] var34 = JsonUtil.computeValueArray(var31.get("textureOffset"), 2);
            if (var34 == null) {
               throw new JsonParseException("Texture offset not specified");
            }

            float[] var36 = JsonUtil.computeAmountArray(var31.get("coordinates"), 6);
            if (var36 == null) {
               throw new JsonParseException("Coordinates not specified");
            }

            if (var11) {
               var36[0] = -var36[0] - var36[3];
            }

            if (var12) {
               var36[1] = -var36[1] - var36[4];
            }

            if (var13) {
               var36[2] = -var36[2] - var36[5];
            }

            float var38 = JsonUtil.getFloat(var31, "sizeAdd", 0.0F);
            var5.setTextureOffset(var34[0], var34[1]);
            var5.G(var36[0], var36[1], var36[2], (int)var36[3], (int)var36[4], (int)var36[5], var38);
         }
      }

      JsonObject var30 = (JsonObject)var0.get("submodel");
      if (var30 != null) {
         ModelRenderer var32 = computeModelRenderer(var30, var1, var9, var3);
         var5.addChild(var32);
      }

      JsonArray var33 = (JsonArray)var0.get("submodels");
      if (var33 != null) {
         for(int var35 = 0; var35 < var33.size(); ++var35) {
            JsonObject var37 = (JsonObject)var33.get(var35);
            ModelRenderer var39 = computeModelRenderer(var37, var1, var9, var3);
            if (var39.C2() != null) {
               ModelRenderer var26 = var5.a(var39.C2());
               if (var26 != null) {
                  Config.warn("Duplicate model ID: " + var39.C2());
               }
            }

            var5.addChild(var39);
         }
      }

      return var5;
   }

   public static int[][] getValueMatrixForJsonObject(JsonObject var0) {
      int[][] var2 = new int[][]{JsonUtil.computeValueArray(var0.get("uvDown"), 4), JsonUtil.computeValueArray(var0.get("uvUp"), 4), JsonUtil.computeValueArray(var0.get("uvNorth"), 4), JsonUtil.computeValueArray(var0.get("uvSouth"), 4), JsonUtil.computeValueArray(var0.get("uvWest"), 4), JsonUtil.computeValueArray(var0.get("uvEast"), 4)};
      if (var2[2] == null) {
         var2[2] = JsonUtil.computeValueArray(var0.get("uvFront"), 4);
      }

      if (var2[3] == null) {
         var2[3] = JsonUtil.computeValueArray(var0.get("uvBack"), 4);
      }

      if (var2[4] == null) {
         var2[4] = JsonUtil.computeValueArray(var0.get("uvLeft"), 4);
      }

      if (var2[5] == null) {
         var2[5] = JsonUtil.computeValueArray(var0.get("uvRight"), 4);
      }

      boolean var3 = false;

      for(int var4 = 0; var4 < var2.length; ++var4) {
         if (var2[var4] != null) {
            var3 = true;
            break;
         }
      }

      return !var3 ? null : var2;
   }
}
