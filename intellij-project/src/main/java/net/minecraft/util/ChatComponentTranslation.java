package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatComponentTranslation extends ChatComponentStyle {
   public final String key;
   public final Object[] formatArgs;
   public final Object syncLock = new Object();
   public long lastTranslationUpdateTimeInMilliseconds = -1L;
   List children = Lists.newArrayList();
   public static final Pattern stringVariablePattern = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

   public ChatComponentTranslation(String var1, Object[] var2) {
      this.key = var1;
      this.formatArgs = var2;

      for(Object var6 : var2) {
         if (var6 instanceof IChatComponent) {
            ((IChatComponent)var6).getChatStyle().setParentStyle(this.getChatStyle());
         }
      }

   }

   synchronized void ensureInitialized() {
      synchronized(this.syncLock) {
         long var2 = StatCollector.getLastTranslationUpdateTimeInMilliseconds();
         if (var2 == this.lastTranslationUpdateTimeInMilliseconds) {
            return;
         }

         this.lastTranslationUpdateTimeInMilliseconds = var2;
         this.children.clear();
      }

      try {
         this.initializeFromFormat(StatCollector.translateToLocal(this.key));
      } catch (ChatComponentTranslationFormatException var6) {
         this.children.clear();

         try {
            this.initializeFromFormat(StatCollector.J(this.key));
         } catch (ChatComponentTranslationFormatException var5) {
            throw var6;
         }
      }

   }

   public void initializeFromFormat(String var1) {
      boolean var3 = false;
      Matcher var4 = stringVariablePattern.matcher(var1);
      int var5 = 0;
      int var6 = 0;

      try {
         int var7;
         for(; var4.find(var6); var6 = var7) {
            int var8 = var4.start();
            var7 = var4.end();
            if (var8 > var6) {
               ChatComponentText var9 = new ChatComponentText(String.format(var1.substring(var6, var8)));
               var9.getChatStyle().setParentStyle(this.getChatStyle());
               this.children.add(var9);
            }

            String var15 = var4.group(2);
            String var10 = var1.substring(var8, var7);
            if ("%".equals(var15) && "%%".equals(var10)) {
               ChatComponentText var16 = new ChatComponentText("%");
               var16.getChatStyle().setParentStyle(this.getChatStyle());
               this.children.add(var16);
            } else {
               if (!"s".equals(var15)) {
                  throw new ChatComponentTranslationFormatException(this, "Unsupported format: '" + var10 + "'");
               }

               String var11 = var4.group(1);
               int var12 = var11 != null ? Integer.parseInt(var11) - 1 : var5++;
               if (var12 < this.formatArgs.length) {
                  this.children.add(this.getFormatArgumentAsComponent(var12));
               }
            }
         }

         if (var6 < var1.length()) {
            ChatComponentText var14 = new ChatComponentText(String.format(var1.substring(var6)));
            var14.getChatStyle().setParentStyle(this.getChatStyle());
            this.children.add(var14);
         }

      } catch (IllegalFormatException var13) {
         throw new ChatComponentTranslationFormatException(this, var13);
      }
   }

   public IChatComponent getFormatArgumentAsComponent(int var1) {
      if (var1 >= this.formatArgs.length) {
         throw new ChatComponentTranslationFormatException(this, var1);
      } else {
         Object var3 = this.formatArgs[var1];
         Object var4;
         if (var3 instanceof IChatComponent) {
            var4 = (IChatComponent)var3;
         } else {
            var4 = new ChatComponentText(var3 == null ? "null" : var3.toString());
            ((IChatComponent)var4).getChatStyle().setParentStyle(this.getChatStyle());
         }

         return (IChatComponent)var4;
      }
   }

   public IChatComponent setChatStyle(ChatStyle var1) {
      super.setChatStyle(var1);

      for(Object var6 : this.formatArgs) {
         if (var6 instanceof IChatComponent) {
            ((IChatComponent)var6).getChatStyle().setParentStyle(this.getChatStyle());
         }
      }

      if (this.lastTranslationUpdateTimeInMilliseconds > -1L) {
         for(IChatComponent var8 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.children)) {
            var8.getChatStyle().setParentStyle(var1);
         }
      }

      return this;
   }

   public Iterator iterator() {
      this.ensureInitialized();
      return Iterators.concat(createDeepCopyIterator(this.children), createDeepCopyIterator(this.siblings));
   }

   public String getUnformattedTextForChat() {
      this.ensureInitialized();
      StringBuilder var2 = new StringBuilder();

      for(IChatComponent var4 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.children)) {
         var2.append(var4.getUnformattedTextForChat());
      }

      return var2.toString();
   }

   public ChatComponentTranslation createCopy() {
      Object[] var2 = new Object[this.formatArgs.length];

      for(int var3 = 0; var3 < this.formatArgs.length; ++var3) {
         if (this.formatArgs[var3] instanceof IChatComponent) {
            var2[var3] = ((IChatComponent)this.formatArgs[var3]).createCopy();
         } else {
            var2[var3] = this.formatArgs[var3];
         }
      }

      ChatComponentTranslation var6 = new ChatComponentTranslation(this.key, var2);
      var6.setChatStyle(this.getChatStyle().createShallowCopy());

      for(IChatComponent var5 : client.util.DecompilerRuntime.<IChatComponent>asIterable(this.getSiblings())) {
         var6.appendSibling(var5.createCopy());
      }

      return var6;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (!(var1 instanceof ChatComponentTranslation)) {
         return false;
      } else {
         ChatComponentTranslation var2 = (ChatComponentTranslation)var1;
         return Arrays.equals(this.formatArgs, var2.formatArgs) && this.key.equals(var2.key) && super.equals(var1);
      }
   }

   public int hashCode() {
      int var1 = super.hashCode();
      var1 = 31 * var1 + this.key.hashCode();
      var1 = 31 * var1 + Arrays.hashCode(this.formatArgs);
      return var1;
   }

   public String toString() {
      String var10000 = this.key;
      String var10001 = Arrays.toString(this.formatArgs);
      String var10002 = String.valueOf(this.siblings);
      String var1 = String.valueOf(this.getChatStyle());
      String var2 = var10002;
      String var3 = var10001;
      String var4 = var10000;
      return "TranslatableComponent{key='" + var4 + "', args=" + var3 + ", siblings=" + var2 + ", style=" + var1 + "}";
   }

   public String getKey() {
      return this.key;
   }

   public Object[] getFormatArgs() {
      return this.formatArgs;
   }

   public IChatComponent createCopy2() {
      return this.createCopy();
   }
}
