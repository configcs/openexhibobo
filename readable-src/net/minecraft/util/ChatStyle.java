package net.minecraft.util;

import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;

public class ChatStyle {
   public ChatStyle parentStyle;
   public EnumChatFormatting color;
   public Boolean bold;
   public Boolean italic;
   public Boolean underlined;
   public Boolean strikethrough;
   public Boolean obfuscated;
   public ClickEvent chatClickEvent;
   public HoverEvent chatHoverEvent;
   public String insertion;
   public static final ChatStyle rootStyle = new ChatStyle$1();

   public EnumChatFormatting getColor() {
      return this.color == null ? this.getParent().getColor() : this.color;
   }

   public boolean getBold() {
      return this.bold == null ? this.getParent().getBold() : this.bold;
   }

   public boolean getItalic() {
      return this.italic == null ? this.getParent().getItalic() : this.italic;
   }

   public boolean getStrikethrough() {
      return this.strikethrough == null ? this.getParent().getStrikethrough() : this.strikethrough;
   }

   public boolean getUnderlined() {
      return this.underlined == null ? this.getParent().getUnderlined() : this.underlined;
   }

   public boolean getObfuscated() {
      return this.obfuscated == null ? this.getParent().getObfuscated() : this.obfuscated;
   }

   public boolean isEmpty() {
      return this.bold == null && this.italic == null && this.strikethrough == null && this.underlined == null && this.obfuscated == null && this.color == null && this.chatClickEvent == null && this.chatHoverEvent == null;
   }

   public ClickEvent getChatClickEvent() {
      return this.chatClickEvent == null ? this.getParent().getChatClickEvent() : this.chatClickEvent;
   }

   public HoverEvent getChatHoverEvent() {
      return this.chatHoverEvent == null ? this.getParent().getChatHoverEvent() : this.chatHoverEvent;
   }

   public String getInsertion() {
      return this.insertion == null ? this.getParent().getInsertion() : this.insertion;
   }

   public ChatStyle setColor(EnumChatFormatting var1) {
      this.color = var1;
      return this;
   }

   public ChatStyle setBold(Boolean var1) {
      this.bold = var1;
      return this;
   }

   public ChatStyle setItalic(Boolean var1) {
      this.italic = var1;
      return this;
   }

   public ChatStyle setStrikethrough(Boolean var1) {
      this.strikethrough = var1;
      return this;
   }

   public ChatStyle setUnderlined(Boolean var1) {
      this.underlined = var1;
      return this;
   }

   public ChatStyle setObfuscated(Boolean var1) {
      this.obfuscated = var1;
      return this;
   }

   public ChatStyle setChatClickEvent(ClickEvent var1) {
      this.chatClickEvent = var1;
      return this;
   }

   public ChatStyle setChatHoverEvent(HoverEvent var1) {
      this.chatHoverEvent = var1;
      return this;
   }

   public ChatStyle setInsertion(String var1) {
      this.insertion = var1;
      return this;
   }

   public ChatStyle setParentStyle(ChatStyle var1) {
      this.parentStyle = var1;
      return this;
   }

   public String getFormattingCode() {
      if (this.isEmpty()) {
         return this.parentStyle != null ? this.parentStyle.getFormattingCode() : "";
      } else {
         StringBuilder var1 = new StringBuilder();
         if (this.getColor() != null) {
            var1.append(this.getColor());
         }

         if (this.getBold()) {
            var1.append(EnumChatFormatting.BOLD);
         }

         if (this.getItalic()) {
            var1.append(EnumChatFormatting.ITALIC);
         }

         if (this.getUnderlined()) {
            var1.append(EnumChatFormatting.UNDERLINE);
         }

         if (this.getObfuscated()) {
            var1.append(EnumChatFormatting.OBFUSCATED);
         }

         if (this.getStrikethrough()) {
            var1.append(EnumChatFormatting.STRIKETHROUGH);
         }

         return var1.toString();
      }
   }

   public ChatStyle getParent() {
      return this.parentStyle == null ? rootStyle : this.parentStyle;
   }

   public String toString() {
      boolean var10000 = this.parentStyle != null;
      String var10001 = String.valueOf(this.color);
      Boolean var10002 = this.bold;
      Boolean var10003 = this.italic;
      Boolean var10004 = this.underlined;
      Boolean var10005 = this.obfuscated;
      String var10006 = String.valueOf(this.getChatClickEvent());
      String var10007 = String.valueOf(this.getChatHoverEvent());
      String var1 = this.getInsertion();
      String var2 = var10007;
      String var3 = var10006;
      Boolean var4 = var10005;
      Boolean var5 = var10004;
      Boolean var6 = var10003;
      Boolean var7 = var10002;
      String var8 = var10001;
      boolean var9 = var10000;
      return "Style{hasParent=" + var9 + ", color=" + var8 + ", bold=" + var7 + ", italic=" + var6 + ", underlined=" + var5 + ", obfuscated=" + var4 + ", clickEvent=" + var3 + ", hoverEvent=" + var2 + ", insertion=" + var1 + "}";
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ChatStyle)) {
         return false;
      } else {
         ChatStyle var4 = (ChatStyle)var1;
         if (this.getBold() == var4.getBold() && this.getColor() == var4.getColor() && this.getItalic() == var4.getItalic() && this.getObfuscated() == var4.getObfuscated() && this.getStrikethrough() == var4.getStrikethrough() && this.getUnderlined() == var4.getUnderlined()) {
            label71: {
               if (this.getChatClickEvent() != null) {
                  if (!this.getChatClickEvent().equals(var4.getChatClickEvent())) {
                     break label71;
                  }
               } else if (var4.getChatClickEvent() != null) {
                  break label71;
               }

               if (this.getChatHoverEvent() != null) {
                  if (!this.getChatHoverEvent().equals(var4.getChatHoverEvent())) {
                     break label71;
                  }
               } else if (var4.getChatHoverEvent() != null) {
                  break label71;
               }

               if (this.getInsertion() != null) {
                  if (!this.getInsertion().equals(var4.getInsertion())) {
                     break label71;
                  }
               } else if (var4.getInsertion() != null) {
                  break label71;
               }

               boolean var3 = true;
               return var3;
            }
         }

         boolean var5 = false;
         return var5;
      }
   }

   public int hashCode() {
      int var1 = this.color.hashCode();
      var1 = 31 * var1 + this.bold.hashCode();
      var1 = 31 * var1 + this.italic.hashCode();
      var1 = 31 * var1 + this.underlined.hashCode();
      var1 = 31 * var1 + this.strikethrough.hashCode();
      var1 = 31 * var1 + this.obfuscated.hashCode();
      var1 = 31 * var1 + this.chatClickEvent.hashCode();
      var1 = 31 * var1 + this.chatHoverEvent.hashCode();
      var1 = 31 * var1 + this.insertion.hashCode();
      return var1;
   }

   public ChatStyle createShallowCopy() {
      ChatStyle var1 = new ChatStyle();
      var1.bold = this.bold;
      var1.italic = this.italic;
      var1.strikethrough = this.strikethrough;
      var1.underlined = this.underlined;
      var1.obfuscated = this.obfuscated;
      var1.color = this.color;
      var1.chatClickEvent = this.chatClickEvent;
      var1.chatHoverEvent = this.chatHoverEvent;
      var1.parentStyle = this.parentStyle;
      var1.insertion = this.insertion;
      return var1;
   }

   public ChatStyle createDeepCopy() {
      ChatStyle var1 = new ChatStyle();
      var1.setBold(this.getBold());
      var1.setItalic(this.getItalic());
      var1.setStrikethrough(this.getStrikethrough());
      var1.setUnderlined(this.getUnderlined());
      var1.setObfuscated(this.getObfuscated());
      var1.setColor(this.getColor());
      var1.setChatClickEvent(this.getChatClickEvent());
      var1.setChatHoverEvent(this.getChatHoverEvent());
      var1.setInsertion(this.getInsertion());
      return var1;
   }
}
