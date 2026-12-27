package net.minecraft.world.gen;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.biome.BiomeGenBase;

public class ChunkProviderSettings$Serializer implements JsonDeserializer, JsonSerializer {
   public ChunkProviderSettings$Factory deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      JsonObject var5 = var1.getAsJsonObject();
      ChunkProviderSettings$Factory var6 = new ChunkProviderSettings$Factory();

      try {
         var6.ty = JsonUtils.getFloat(var5, "coordinateScale", var6.ty);
         var6.r = JsonUtils.getFloat(var5, "heightScale", var6.r);
         var6.l = JsonUtils.getFloat(var5, "lowerLimitScale", var6.l);
         var6.tT = JsonUtils.getFloat(var5, "upperLimitScale", var6.tT);
         var6.W = JsonUtils.getFloat(var5, "depthNoiseScaleX", var6.W);
         var6.tu = JsonUtils.getFloat(var5, "depthNoiseScaleZ", var6.tu);
         var6.tk = JsonUtils.getFloat(var5, "depthNoiseScaleExponent", var6.tk);
         var6.T = JsonUtils.getFloat(var5, "mainNoiseScaleX", var6.T);
         var6.H = JsonUtils.getFloat(var5, "mainNoiseScaleY", var6.H);
         var6.V = JsonUtils.getFloat(var5, "mainNoiseScaleZ", var6.V);
         var6.n = JsonUtils.getFloat(var5, "baseSize", var6.n);
         var6.t0 = JsonUtils.getFloat(var5, "stretchY", var6.t0);
         var6.y = JsonUtils.getFloat(var5, "biomeDepthWeight", var6.y);
         var6.t6 = JsonUtils.getFloat(var5, "biomeDepthOffset", var6.t6);
         var6.F = JsonUtils.getFloat(var5, "biomeScaleWeight", var6.F);
         var6.E = JsonUtils.getFloat(var5, "biomeScaleOffset", var6.E);
         var6.c = JsonUtils.getInt(var5, "seaLevel", var6.c);
         var6.tV = JsonUtils.getBoolean(var5, "useCaves", var6.tV);
         var6.P = JsonUtils.getBoolean(var5, "useDungeons", var6.P);
         var6.G = JsonUtils.getInt(var5, "dungeonChance", var6.G);
         var6.te = JsonUtils.getBoolean(var5, "useStrongholds", var6.te);
         var6.tS = JsonUtils.getBoolean(var5, "useVillages", var6.tS);
         var6.w = JsonUtils.getBoolean(var5, "useMineShafts", var6.w);
         var6.L = JsonUtils.getBoolean(var5, "useTemples", var6.L);
         var6.tl = JsonUtils.getBoolean(var5, "useMonuments", var6.tl);
         var6.tW = JsonUtils.getBoolean(var5, "useRavines", var6.tW);
         var6.tL = JsonUtils.getBoolean(var5, "useWaterLakes", var6.tL);
         var6.t8 = JsonUtils.getInt(var5, "waterLakeChance", var6.t8);
         var6.m = JsonUtils.getBoolean(var5, "useLavaLakes", var6.m);
         var6.U = JsonUtils.getInt(var5, "lavaLakeChance", var6.U);
         var6.q = JsonUtils.getBoolean(var5, "useLavaOceans", var6.q);
         var6.p = JsonUtils.getInt(var5, "fixedBiome", var6.p);
         if (var6.p < 38 && var6.p >= -1) {
            if (var6.p >= BiomeGenBase.hell.biomeID) {
               var6.p += 2;
            }
         } else {
            var6.p = -1;
         }

         var6.Q = JsonUtils.getInt(var5, "biomeSize", var6.Q);
         var6.Y = JsonUtils.getInt(var5, "riverSize", var6.Y);
         var6.k = JsonUtils.getInt(var5, "dirtSize", var6.k);
         var6.O = JsonUtils.getInt(var5, "dirtCount", var6.O);
         var6.Z = JsonUtils.getInt(var5, "dirtMinHeight", var6.Z);
         var6.g = JsonUtils.getInt(var5, "dirtMaxHeight", var6.g);
         var6.A = JsonUtils.getInt(var5, "gravelSize", var6.A);
         var6.d = JsonUtils.getInt(var5, "gravelCount", var6.d);
         var6.tU = JsonUtils.getInt(var5, "gravelMinHeight", var6.tU);
         var6.z = JsonUtils.getInt(var5, "gravelMaxHeight", var6.z);
         var6.X = JsonUtils.getInt(var5, "graniteSize", var6.X);
         var6.tF = JsonUtils.getInt(var5, "graniteCount", var6.tF);
         var6.t2 = JsonUtils.getInt(var5, "graniteMinHeight", var6.t2);
         var6.D = JsonUtils.getInt(var5, "graniteMaxHeight", var6.D);
         var6.S = JsonUtils.getInt(var5, "dioriteSize", var6.S);
         var6.tX = JsonUtils.getInt(var5, "dioriteCount", var6.tX);
         var6.s = JsonUtils.getInt(var5, "dioriteMinHeight", var6.s);
         var6.t1 = JsonUtils.getInt(var5, "dioriteMaxHeight", var6.t1);
         var6.h = JsonUtils.getInt(var5, "andesiteSize", var6.h);
         var6.tR = JsonUtils.getInt(var5, "andesiteCount", var6.tR);
         var6.C = JsonUtils.getInt(var5, "andesiteMinHeight", var6.C);
         var6.R = JsonUtils.getInt(var5, "andesiteMaxHeight", var6.R);
         var6.e = JsonUtils.getInt(var5, "coalSize", var6.e);
         var6.K = JsonUtils.getInt(var5, "coalCount", var6.K);
         var6.th = JsonUtils.getInt(var5, "coalMinHeight", var6.th);
         var6.B = JsonUtils.getInt(var5, "coalMaxHeight", var6.B);
         var6.v = JsonUtils.getInt(var5, "ironSize", var6.v);
         var6.a = JsonUtils.getInt(var5, "ironCount", var6.a);
         var6.o = JsonUtils.getInt(var5, "ironMinHeight", var6.o);
         var6.i = JsonUtils.getInt(var5, "ironMaxHeight", var6.i);
         var6.b = JsonUtils.getInt(var5, "goldSize", var6.b);
         var6.t5 = JsonUtils.getInt(var5, "goldCount", var6.t5);
         var6.tv = JsonUtils.getInt(var5, "goldMinHeight", var6.tv);
         var6.u = JsonUtils.getInt(var5, "goldMaxHeight", var6.u);
         var6.x = JsonUtils.getInt(var5, "redstoneSize", var6.x);
         var6.tQ = JsonUtils.getInt(var5, "redstoneCount", var6.tQ);
         var6.td = JsonUtils.getInt(var5, "redstoneMinHeight", var6.td);
         var6.M = JsonUtils.getInt(var5, "redstoneMaxHeight", var6.M);
         var6.I = JsonUtils.getInt(var5, "diamondSize", var6.I);
         var6.J = JsonUtils.getInt(var5, "diamondCount", var6.J);
         var6.N = JsonUtils.getInt(var5, "diamondMinHeight", var6.N);
         var6.tJ = JsonUtils.getInt(var5, "diamondMaxHeight", var6.tJ);
         var6.t = JsonUtils.getInt(var5, "lapisSize", var6.t);
         var6.j = JsonUtils.getInt(var5, "lapisCount", var6.j);
         var6.tx = JsonUtils.getInt(var5, "lapisCenterHeight", var6.tx);
         var6.f = JsonUtils.getInt(var5, "lapisSpread", var6.f);
      } catch (Exception var8) {
      }

      return var6;
   }

   public JsonElement serialize(ChunkProviderSettings$Factory var1, Type var2, JsonSerializationContext var3) {
      JsonObject var5 = new JsonObject();
      var5.addProperty("coordinateScale", var1.ty);
      var5.addProperty("heightScale", var1.r);
      var5.addProperty("lowerLimitScale", var1.l);
      var5.addProperty("upperLimitScale", var1.tT);
      var5.addProperty("depthNoiseScaleX", var1.W);
      var5.addProperty("depthNoiseScaleZ", var1.tu);
      var5.addProperty("depthNoiseScaleExponent", var1.tk);
      var5.addProperty("mainNoiseScaleX", var1.T);
      var5.addProperty("mainNoiseScaleY", var1.H);
      var5.addProperty("mainNoiseScaleZ", var1.V);
      var5.addProperty("baseSize", var1.n);
      var5.addProperty("stretchY", var1.t0);
      var5.addProperty("biomeDepthWeight", var1.y);
      var5.addProperty("biomeDepthOffset", var1.t6);
      var5.addProperty("biomeScaleWeight", var1.F);
      var5.addProperty("biomeScaleOffset", var1.E);
      var5.addProperty("seaLevel", var1.c);
      var5.addProperty("useCaves", var1.tV);
      var5.addProperty("useDungeons", var1.P);
      var5.addProperty("dungeonChance", var1.G);
      var5.addProperty("useStrongholds", var1.te);
      var5.addProperty("useVillages", var1.tS);
      var5.addProperty("useMineShafts", var1.w);
      var5.addProperty("useTemples", var1.L);
      var5.addProperty("useMonuments", var1.tl);
      var5.addProperty("useRavines", var1.tW);
      var5.addProperty("useWaterLakes", var1.tL);
      var5.addProperty("waterLakeChance", var1.t8);
      var5.addProperty("useLavaLakes", var1.m);
      var5.addProperty("lavaLakeChance", var1.U);
      var5.addProperty("useLavaOceans", var1.q);
      var5.addProperty("fixedBiome", var1.p);
      var5.addProperty("biomeSize", var1.Q);
      var5.addProperty("riverSize", var1.Y);
      var5.addProperty("dirtSize", var1.k);
      var5.addProperty("dirtCount", var1.O);
      var5.addProperty("dirtMinHeight", var1.Z);
      var5.addProperty("dirtMaxHeight", var1.g);
      var5.addProperty("gravelSize", var1.A);
      var5.addProperty("gravelCount", var1.d);
      var5.addProperty("gravelMinHeight", var1.tU);
      var5.addProperty("gravelMaxHeight", var1.z);
      var5.addProperty("graniteSize", var1.X);
      var5.addProperty("graniteCount", var1.tF);
      var5.addProperty("graniteMinHeight", var1.t2);
      var5.addProperty("graniteMaxHeight", var1.D);
      var5.addProperty("dioriteSize", var1.S);
      var5.addProperty("dioriteCount", var1.tX);
      var5.addProperty("dioriteMinHeight", var1.s);
      var5.addProperty("dioriteMaxHeight", var1.t1);
      var5.addProperty("andesiteSize", var1.h);
      var5.addProperty("andesiteCount", var1.tR);
      var5.addProperty("andesiteMinHeight", var1.C);
      var5.addProperty("andesiteMaxHeight", var1.R);
      var5.addProperty("coalSize", var1.e);
      var5.addProperty("coalCount", var1.K);
      var5.addProperty("coalMinHeight", var1.th);
      var5.addProperty("coalMaxHeight", var1.B);
      var5.addProperty("ironSize", var1.v);
      var5.addProperty("ironCount", var1.a);
      var5.addProperty("ironMinHeight", var1.o);
      var5.addProperty("ironMaxHeight", var1.i);
      var5.addProperty("goldSize", var1.b);
      var5.addProperty("goldCount", var1.t5);
      var5.addProperty("goldMinHeight", var1.tv);
      var5.addProperty("goldMaxHeight", var1.u);
      var5.addProperty("redstoneSize", var1.x);
      var5.addProperty("redstoneCount", var1.tQ);
      var5.addProperty("redstoneMinHeight", var1.td);
      var5.addProperty("redstoneMaxHeight", var1.M);
      var5.addProperty("diamondSize", var1.I);
      var5.addProperty("diamondCount", var1.J);
      var5.addProperty("diamondMinHeight", var1.N);
      var5.addProperty("diamondMaxHeight", var1.tJ);
      var5.addProperty("lapisSize", var1.t);
      var5.addProperty("lapisCount", var1.j);
      var5.addProperty("lapisCenterHeight", var1.tx);
      var5.addProperty("lapisSpread", var1.f);
      return var5;
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((ChunkProviderSettings$Factory)var1, var2, var3);
   }
}
