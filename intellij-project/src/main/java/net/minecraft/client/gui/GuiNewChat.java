package net.minecraft.client.gui;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer$EnumChatVisibility;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class GuiNewChat extends Gui {
   public static final Logger logger = LogManager.getLogger();
   public final Minecraft mc;
   public final List sentMessages = Lists.newArrayList();
   public final List chatLines = Lists.newArrayList();
   public final List drawnChatLines = Lists.newArrayList();
   public int scrollPos;
   public boolean isScrolled;
   public static final String a = "[CHAT] ";

   public GuiNewChat(Minecraft var1) {
      this.mc = var1;
   }

   public void drawChat(int var1) {
      if (this.mc.gameSettings.chatVisibility != EntityPlayer$EnumChatVisibility.HIDDEN) {
         int var3 = this.getLineCount();
         boolean var4 = false;
         int var5 = 0;
         int var6 = this.drawnChatLines.size();
         float var7 = this.mc.gameSettings.chatOpacity * 0.9F + 0.1F;
         if (var6 > 0) {
            if (this.getChatOpen()) {
               var4 = true;
            }

            float var8 = this.getChatScale();
            int var9 = MathHelper.ceilFloat((float)this.getChatWidth() / var8);
            GlStateManager.pushMatrix();
            GlStateManager.translate(2.0F, 20.0F, 0.0F);
            GlStateManager.scale(var8, var8, 1.0F);

            for(int var10 = 0; var10 + this.scrollPos < this.drawnChatLines.size() && var10 < var3; ++var10) {
               ChatLine var11 = (ChatLine)this.drawnChatLines.get(var10 + this.scrollPos);
               if (var11 != null) {
                  int var12 = var1 - var11.I();
                  if (var12 < 200 || var4) {
                     double var13 = (double)var12 / (double)200.0F;
                     var13 = (double)1.0F - var13;
                     var13 *= (double)10.0F;
                     var13 = MathHelper.clampDouble(var13, (double)0.0F, (double)1.0F);
                     var13 *= var13;
                     int var15 = (int)((double)255.0F * var13);
                     if (var4) {
                        var15 = 255;
                     }

                     var15 = (int)((float)var15 * var7);
                     ++var5;
                     if (var15 > 3) {
                        byte var16 = 0;
                        int var17 = -var10 * 9;
                        H((float)var16, (float)(var17 - 9), (float)(var16 + var9 + 4), (float)var17, var15 / 2 << 24);
                        String var18 = var11.getChatComponent().getFormattedText();
                        GlStateManager.enableBlend();
                        this.mc.fontRendererObj.drawStringWithShadow(var18, (double)((float)var16), (double)((float)(var17 - 8)), 16777215 + (var15 << 24));
                        GlStateManager.disableAlpha();
                        GlStateManager.disableBlend();
                     }
                  }
               }
            }

            if (var4) {
               int var19 = this.mc.fontRendererObj.FONT_HEIGHT;
               GlStateManager.translate(-3.0F, 0.0F, 0.0F);
               int var20 = var6 * var19 + var6;
               int var21 = var5 * var19 + var5;
               int var26 = this.scrollPos * var21 / var6;
               int var14 = var21 * var21 / var20;
               if (var20 != var21) {
                  int var28 = var26 > 0 ? 170 : 96;
                  int var29 = this.isScrolled ? 13382451 : 3355562;
                  H(0.0F, (float)(-var26), 2.0F, (float)(-var26 - var14), var29 + (var28 << 24));
                  H(2.0F, (float)(-var26), 1.0F, (float)(-var26 - var14), 13421772 + (var28 << 24));
               }
            }

            GlStateManager.popMatrix();
         }
      }

   }

   public void clearChatMessages() {
      this.drawnChatLines.clear();
      this.chatLines.clear();
      this.sentMessages.clear();
   }

   public void printChatMessage(IChatComponent var1) {
      this.printChatMessageWithOptionalDeletion(var1, 0);
   }

   public void printChatMessageWithOptionalDeletion(IChatComponent var1, int var2) {
      this.setChatLine(var1, var2, this.mc.ingameGUI.getUpdateCounter(), false);
      logger.info("[CHAT] " + var1.getUnformattedText());
   }

   public void setChatLine(IChatComponent var1, int var2, int var3, boolean var4) {
      if (var2 != 0) {
         this.deleteChatLine(var2);
      }

      int var6 = MathHelper.floorFloat((float)this.getChatWidth() / this.getChatScale());
      List var7 = GuiUtilRenderComponents.splitText(var1, var6, this.mc.fontRendererObj, false, false);
      boolean var8 = this.getChatOpen();

      for(IChatComponent var10 : client.util.DecompilerRuntime.<IChatComponent>asIterable(var7)) {
         if (var8 && this.scrollPos > 0) {
            this.isScrolled = true;
            this.scroll(1);
         }

         this.drawnChatLines.add(0, new ChatLine(var3, var10, var2));
      }

      while(this.drawnChatLines.size() > 100) {
         this.drawnChatLines.remove(this.drawnChatLines.size() - 1);
      }

      if (!var4) {
         this.chatLines.add(0, new ChatLine(var3, var1, var2));

         while(this.chatLines.size() > 100) {
            this.chatLines.remove(this.chatLines.size() - 1);
         }
      }

   }

   public void refreshChat() {
      this.drawnChatLines.clear();
      this.resetScroll();

      for(int var2 = this.chatLines.size() - 1; var2 >= 0; --var2) {
         ChatLine var3 = (ChatLine)this.chatLines.get(var2);
         this.setChatLine(var3.getChatComponent(), var3.k(), var3.I(), true);
      }

   }

   public List getSentMessages() {
      return this.sentMessages;
   }

   public void addToSentMessages(String var1) {
      if (this.sentMessages.isEmpty() || !((String)this.sentMessages.get(this.sentMessages.size() - 1)).equals(var1)) {
         this.sentMessages.add(var1);
      }

   }

   public void resetScroll() {
      this.scrollPos = 0;
      this.isScrolled = false;
   }

   public void scroll(int var1) {
      this.scrollPos += var1;
      int var2 = this.drawnChatLines.size();
      if (this.scrollPos > var2 - this.getLineCount()) {
         this.scrollPos = var2 - this.getLineCount();
      }

      if (this.scrollPos <= 0) {
         this.scrollPos = 0;
         this.isScrolled = false;
      }

   }

   public IChatComponent getChatComponent(int var1, int var2) {
      if (!this.getChatOpen()) {
         return null;
      } else {
         ScaledResolution var4 = new ScaledResolution(this.mc);
         int var5 = var4.getScaleFactor();
         float var6 = this.getChatScale();
         int var7 = var1 / var5 - 3;
         int var8 = var2 / var5 - 27;
         var7 = MathHelper.floorFloat((float)var7 / var6);
         var8 = MathHelper.floorFloat((float)var8 / var6);
         if (var7 >= 0 && var8 >= 0) {
            int var9 = Math.min(this.getLineCount(), this.drawnChatLines.size());
            if (var7 <= MathHelper.floorFloat((float)this.getChatWidth() / this.getChatScale()) && var8 < this.mc.fontRendererObj.FONT_HEIGHT * var9 + var9) {
               int var10 = var8 / this.mc.fontRendererObj.FONT_HEIGHT + this.scrollPos;
               if (var10 >= 0 && var10 < this.drawnChatLines.size()) {
                  ChatLine var11 = (ChatLine)this.drawnChatLines.get(var10);
                  int var12 = 0;

                  for(IChatComponent var14 : client.util.DecompilerRuntime.<IChatComponent>asIterable(var11.getChatComponent())) {
                     if (var14 instanceof ChatComponentText) {
                        var12 += this.mc.fontRendererObj.getStringWidthCached(GuiUtilRenderComponents.M(((ChatComponentText)var14).e(), false));
                        if (var12 > var7) {
                           return var14;
                        }
                     }
                  }
               }

               return null;
            } else {
               return null;
            }
         } else {
            return null;
         }
      }
   }

   public boolean getChatOpen() {
      return this.mc.currentScreen instanceof GuiChat;
   }

   public void deleteChatLine(int var1) {
      Iterator var3 = this.drawnChatLines.iterator();

      while(var3.hasNext()) {
         ChatLine var4 = (ChatLine)var3.next();
         if (var4.k() == var1) {
            var3.remove();
         }
      }

      var3 = this.chatLines.iterator();

      while(var3.hasNext()) {
         ChatLine var6 = (ChatLine)var3.next();
         if (var6.k() == var1) {
            var3.remove();
            break;
         }
      }

   }

   public int getChatWidth() {
      return calculateChatboxWidth(this.mc.gameSettings.chatWidth);
   }

   public int getChatHeight() {
      return calculateChatboxHeight(this.getChatOpen() ? this.mc.gameSettings.chatHeightFocused : this.mc.gameSettings.chatHeightUnfocused);
   }

   public float getChatScale() {
      return this.mc.gameSettings.chatScale;
   }

   public static int calculateChatboxWidth(float var0) {
      short var1 = 320;
      byte var2 = 40;
      return MathHelper.floorFloat(var0 * (float)(var1 - var2) + (float)var2);
   }

   public static int calculateChatboxHeight(float var0) {
      short var1 = 180;
      byte var2 = 20;
      return MathHelper.floorFloat(var0 * (float)(var1 - var2) + (float)var2);
   }

   public int getLineCount() {
      return this.getChatHeight() / 9;
   }
}
