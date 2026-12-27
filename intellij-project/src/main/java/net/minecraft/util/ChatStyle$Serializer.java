package net.minecraft.util;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent$Action;
import net.minecraft.event.HoverEvent;
import net.minecraft.event.HoverEvent$Action;

public class ChatStyle$Serializer implements JsonDeserializer, JsonSerializer {
   public ChatStyle deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      if (var1.isJsonObject()) {
         ChatStyle var4 = new ChatStyle();
         JsonObject var5 = var1.getAsJsonObject();
         if (var5 == null) {
            return null;
         } else {
            if (var5.has("bold")) {
               var4.bold = var5.get("bold").getAsBoolean();
            }

            if (var5.has("italic")) {
               var4.italic = var5.get("italic").getAsBoolean();
            }

            if (var5.has("underlined")) {
               var4.underlined = var5.get("underlined").getAsBoolean();
            }

            if (var5.has("strikethrough")) {
               var4.strikethrough = var5.get("strikethrough").getAsBoolean();
            }

            if (var5.has("obfuscated")) {
               var4.obfuscated = var5.get("obfuscated").getAsBoolean();
            }

            if (var5.has("color")) {
               var4.color = (EnumChatFormatting)var3.deserialize(var5.get("color"), EnumChatFormatting.class);
            }

            if (var5.has("insertion")) {
               var4.insertion = var5.get("insertion").getAsString();
            }

            if (var5.has("clickEvent")) {
               JsonObject var6 = var5.getAsJsonObject("clickEvent");
               if (var6 != null) {
                  JsonPrimitive var7 = var6.getAsJsonPrimitive("action");
                  ClickEvent$Action var8 = var7 == null ? null : ClickEvent$Action.getValueByCanonicalName(var7.getAsString());
                  JsonPrimitive var9 = var6.getAsJsonPrimitive("value");
                  String var10 = var9 == null ? null : var9.getAsString();
                  if (var8 != null && var10 != null && var8.shouldAllowInChat()) {
                     var4.chatClickEvent = new ClickEvent(var8, var10);
                  }
               }
            }

            if (var5.has("hoverEvent")) {
               JsonObject var11 = var5.getAsJsonObject("hoverEvent");
               if (var11 != null) {
                  JsonPrimitive var12 = var11.getAsJsonPrimitive("action");
                  HoverEvent$Action var13 = var12 == null ? null : HoverEvent$Action.getValueByCanonicalName(var12.getAsString());
                  IChatComponent var14 = (IChatComponent)var3.deserialize(var11.get("value"), IChatComponent.class);
                  if (var13 != null && var14 != null && var13.shouldAllowInChat()) {
                     var4.chatHoverEvent = new HoverEvent(var13, var14);
                  }
               }
            }

            return var4;
         }
      } else {
         return null;
      }
   }

   public JsonElement serialize(ChatStyle var1, Type var2, JsonSerializationContext var3) {
      if (var1.isEmpty()) {
         return null;
      } else {
         JsonObject var4 = new JsonObject();
         if (var1.bold != null) {
            var4.addProperty("bold", var1.bold);
         }

         if (var1.italic != null) {
            var4.addProperty("italic", var1.italic);
         }

         if (var1.underlined != null) {
            var4.addProperty("underlined", var1.underlined);
         }

         if (var1.strikethrough != null) {
            var4.addProperty("strikethrough", var1.strikethrough);
         }

         if (var1.obfuscated != null) {
            var4.addProperty("obfuscated", var1.obfuscated);
         }

         if (var1.color != null) {
            var4.add("color", var3.serialize(var1.color));
         }

         if (var1.insertion != null) {
            var4.add("insertion", var3.serialize(var1.insertion));
         }

         if (var1.chatClickEvent != null) {
            JsonObject var5 = new JsonObject();
            var5.addProperty("action", var1.chatClickEvent.getAction().getCanonicalName());
            var5.addProperty("value", var1.chatClickEvent.getValue());
            var4.add("clickEvent", var5);
         }

         if (var1.chatHoverEvent != null) {
            JsonObject var6 = new JsonObject();
            var6.addProperty("action", var1.chatHoverEvent.getAction().getCanonicalName());
            var6.add("value", var3.serialize(var1.chatHoverEvent.getValue()));
            var4.add("hoverEvent", var6);
         }

         return var4;
      }
   }

   public Object deserialize2(JsonElement var1, Type var2, JsonDeserializationContext var3) throws JsonParseException {
      return this.deserialize(var1, var2, var3);
   }

   public JsonElement serialize(Object var1, Type var2, JsonSerializationContext var3) {
      return this.serialize((ChatStyle)var1, var2, var3);
   }
}
