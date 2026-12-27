package net.minecraft.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Map;

public class IChatComponent$Serializer implements JsonDeserializer, JsonSerializer {
   public static final Gson GSON;

   public IChatComponent deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      if (var1.isJsonPrimitive()) {
         return new ChatComponentText(var1.getAsString());
      } else if (!var1.isJsonObject()) {
         if (var1.isJsonArray()) {
            JsonArray var12 = var1.getAsJsonArray();
            IChatComponent var13 = null;

            for(JsonElement var18 : var12) {
               IChatComponent var19 = this.deserialize(var18, var18.getClass(), var3);
               if (var13 == null) {
                  var13 = var19;
               } else {
                  var13.appendSibling(var19);
               }
            }

            return var13;
         } else {
            throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
         }
      } else {
         JsonObject var5 = var1.getAsJsonObject();
         Object var6;
         if (var5.has("text")) {
            var6 = new ChatComponentText(var5.get("text").getAsString());
         } else if (var5.has("translate")) {
            String var7 = var5.get("translate").getAsString();
            if (var5.has("with")) {
               JsonArray var8 = var5.getAsJsonArray("with");
               Object[] var9 = new Object[var8.size()];

               for(int var10 = 0; var10 < var9.length; ++var10) {
                  var9[var10] = this.deserialize(var8.get(var10), var2, var3);
                  if (var9[var10] instanceof ChatComponentText) {
                     ChatComponentText var11 = (ChatComponentText)var9[var10];
                     if (var11.getChatStyle().isEmpty() && var11.getSiblings().isEmpty()) {
                        var9[var10] = var11.e();
                     }
                  }
               }

               var6 = new ChatComponentTranslation(var7, var9);
            } else {
               var6 = new ChatComponentTranslation(var7, new Object[0]);
            }
         } else if (var5.has("score")) {
            JsonObject var14 = var5.getAsJsonObject("score");
            if (!var14.has("name") || !var14.has("objective")) {
               throw new JsonParseException("A score component needs a least a name and an objective");
            }

            var6 = new ChatComponentScore(JsonUtils.getString(var14, "name"), JsonUtils.getString(var14, "objective"));
            if (var14.has("value")) {
               ((ChatComponentScore)var6).setValue(JsonUtils.getString(var14, "value"));
            }
         } else {
            if (!var5.has("selector")) {
               throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
            }

            var6 = new ChatComponentSelector(JsonUtils.getString(var5, "selector"));
         }

         if (var5.has("extra")) {
            JsonArray var15 = var5.getAsJsonArray("extra");
            if (var15.size() <= 0) {
               throw new JsonParseException("Unexpected empty array of components");
            }

            for(int var17 = 0; var17 < var15.size(); ++var17) {
               ((IChatComponent)var6).appendSibling(this.deserialize(var15.get(var17), var2, var3));
            }
         }

         ((IChatComponent)var6).setChatStyle((ChatStyle)var3.deserialize(var1, ChatStyle.class));
         return (IChatComponent)var6;
      }
   }

   public void serializeChatStyle(ChatStyle var1, JsonObject var2, JsonSerializationContext var3) {
      JsonElement var5 = var3.serialize(var1);
      if (var5.isJsonObject()) {
         JsonObject var6 = (JsonObject)var5;

         for(Map.Entry var8 : var6.entrySet()) {
            var2.add((String)var8.getKey(), (JsonElement)var8.getValue());
         }
      }

   }

   public JsonElement serialize(IChatComponent var1, Type var2, JsonSerializationContext var3) {
      if (var1 instanceof ChatComponentText && var1.getChatStyle().isEmpty() && var1.getSiblings().isEmpty()) {
         return new JsonPrimitive(((ChatComponentText)var1).e());
      } else {
         JsonObject var5 = new JsonObject();
         if (!var1.getChatStyle().isEmpty()) {
            this.serializeChatStyle(var1.getChatStyle(), var5, var3);
         }

         if (!var1.getSiblings().isEmpty()) {
            JsonArray var6 = new JsonArray();

            for(IChatComponent var8 : client.util.DecompilerRuntime.<IChatComponent>asIterable(var1.getSiblings())) {
               var6.add(this.serialize((IChatComponent)var8, var8.getClass(), var3));
            }

            var5.add("extra", var6);
         }

         if (var1 instanceof ChatComponentText) {
            var5.addProperty("text", ((ChatComponentText)var1).e());
         } else if (var1 instanceof ChatComponentTranslation) {
            ChatComponentTranslation var12 = (ChatComponentTranslation)var1;
            var5.addProperty("translate", var12.getKey());
            if (var12.getFormatArgs() != null && var12.getFormatArgs().length > 0) {
               JsonArray var15 = new JsonArray();

               for(Object var11 : var12.getFormatArgs()) {
                  if (var11 instanceof IChatComponent) {
                     var15.add(this.serialize((IChatComponent)((IChatComponent)var11), var11.getClass(), var3));
                  } else {
                     var15.add(new JsonPrimitive(String.valueOf(var11)));
                  }
               }

               var5.add("with", var15);
            }
         } else if (var1 instanceof ChatComponentScore) {
            ChatComponentScore var13 = (ChatComponentScore)var1;
            JsonObject var16 = new JsonObject();
            var16.addProperty("name", var13.getName());
            var16.addProperty("objective", var13.getObjective());
            var16.addProperty("value", var13.getUnformattedTextForChat());
            var5.add("score", var16);
         } else {
            if (!(var1 instanceof ChatComponentSelector)) {
               throw new IllegalArgumentException("Don't know how to serialize " + String.valueOf(var1) + " as a Component");
            }

            ChatComponentSelector var14 = (ChatComponentSelector)var1;
            var5.addProperty("selector", var14.S());
         }

         return var5;
      }
   }

   public static String componentToJson(IChatComponent var0) {
      return GSON.toJson(var0);
   }

   public static IChatComponent jsonToComponent(String var0) {
      return (IChatComponent)GSON.fromJson(var0, IChatComponent.class);
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((IChatComponent)var1, var2, var3);
   }

   static {
      GsonBuilder var6 = new GsonBuilder();
      var6.registerTypeHierarchyAdapter(IChatComponent.class, new IChatComponent$Serializer());
      var6.registerTypeHierarchyAdapter(ChatStyle.class, new ChatStyle$Serializer());
      var6.registerTypeAdapterFactory(new EnumTypeAdapterFactory());
      GSON = var6.create();
   }
}
