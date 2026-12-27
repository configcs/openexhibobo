package net.minecraft.client.resources;

import com.google.common.base.Charsets;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ResourceIndex {
   public static final Logger logger = LogManager.getLogger();
   public final Map resourceMap = Maps.newHashMap();

   public ResourceIndex(File var1, String var2) {
      if (var2 != null) {
         File var4 = new File(var1, "objects");
         File var5 = new File(var1, "indexes/" + var2 + ".json");
         BufferedReader var6 = null;

         try {
            var6 = Files.newReader(var5, Charsets.UTF_8);
            JsonObject var7 = (new JsonParser()).parse(var6).getAsJsonObject();
            JsonObject var8 = JsonUtils.getJsonObject(var7, "objects", (JsonObject)null);
            if (var8 != null) {
               Iterator var9 = var8.entrySet().iterator();
               if (var9.hasNext()) {
                  Map.Entry var10 = (Map.Entry)var9.next();
                  JsonObject var11 = (JsonObject)var10.getValue();
                  String var12 = (String)var10.getKey();
                  String[] var13 = var12.split("/", 2);
                  String var14 = var13.length == 1 ? var13[0] : var13[0] + ":" + var13[1];
                  String var15 = JsonUtils.getString(var11, "hash");
                  String var10003 = var15.substring(0, 2);
                  File var16 = new File(var4, var10003 + "/" + var15);
                  this.resourceMap.put(var14, var16);
               }
            }
         } catch (JsonParseException var21) {
            logger.error("Unable to parse resource index file: " + String.valueOf(var5));
         } catch (FileNotFoundException var22) {
            logger.error("Can't find the resource index file: " + String.valueOf(var5));
         } finally {
            IOUtils.closeQuietly(var6);
         }
      }

   }

   public Map getResourceMap() {
      return this.resourceMap;
   }
}
