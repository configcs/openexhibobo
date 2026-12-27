package client.minecraft;

import client.gui.GuiShaders;
import client.util.LanguageFileLoader;
import client.util.ResourcePackUtil;
import client.util.ShaderPackSource;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.resources.I18n;
import net.minecraft.src.Config;

public class ShaderPackList extends GuiSlot {
   public ArrayList arrayList;
   public int selectedIndex;
   public long lastClickTime = 0L;
   final GuiShaders guiShaders;
   public static final long TEXT_COLOR = 8324628745539346656L;

   public ShaderPackList(GuiShaders var1, int var2, int var3, int var4, int var5, int var6) {
      super(var1.getMinecraft(), var2, var3, var4, var5, var6);
      this.guiShaders = var1;
      this.refresh();
      this.amountScrolled = 0.0F;
      int var7 = this.selectedIndex * var6;
      int var8 = (var5 - var4) / 2;
      if (var7 > var8) {
         this.scrollBy(var7 - var8);
      }

   }

   public int getListWidth() {
      return this.width - 20;
   }

   public void refresh() {
      this.arrayList = Shaders.getArrayList();
      this.selectedIndex = 0;
      int var2 = 0;

      for(int var3 = this.arrayList.size(); var2 < var3; ++var2) {
         if (((String)this.arrayList.get(var2)).equals(Shaders.currentShaderName)) {
            this.selectedIndex = var2;
            break;
         }
      }

   }

   public int getSize() {
      return this.arrayList.size();
   }

   public void elementClicked(int var1, boolean var2, int var3, int var4) {
      if (var1 != this.selectedIndex || this.lastClicked != this.lastClickTime) {
         String var5 = (String)this.arrayList.get(var1);
         ShaderPackSource var6 = Shaders.computeShaderPackSource(var5);
         if (this.isShaderPackSource(var6, var1)) {
            this.selectShaderPack(var1);
         }
      }

   }

   public void selectShaderPack(int var1) {
      this.selectedIndex = var1;
      this.lastClickTime = this.lastClicked;
      Shaders.setShaderPack((String)this.arrayList.get(var1));
      Shaders.uninit();
      this.guiShaders.updateButtonStates();
   }

   public boolean isShaderPackSource(ShaderPackSource var1, int var2) {
      if (var1 == null) {
         return true;
      } else {
         InputStream var3 = var1.computeInputStream("/shaders/shaders.properties");
         Properties var4 = ResourcePackUtil.computeProperties(var3, "Shaders");
         if (var4 == null) {
            return true;
         } else {
            String var5 = "version.1.8.9";
            String var6 = var4.getProperty(var5);
            if (var6 == null) {
               return true;
            } else {
               var6 = var6.trim();
               String var7 = "M6_pre2";
               int var8 = Config.compareVersions(var7, var6);
               if (var8 >= 0) {
                  return true;
               } else {
                  String var9 = ("HD_U_" + var6).replace('_', ' ');
                  String var10 = I18n.format("of.message.shaders.nv1", new Object[]{var9});
                  String var11 = I18n.format("of.message.shaders.nv2", new Object[0]);
                  ShaderPackSelectCallback var12 = new ShaderPackSelectCallback(this, var2);
                  GuiYesNo var13 = new GuiYesNo(var12, var10, var11, 0);
                  this.mc.displayGuiScreen(var13);
                  return false;
               }
            }
         }
      }
   }

   public boolean isSelected(int var1) {
      return var1 == this.selectedIndex;
   }

   public int getScrollBarX() {
      return this.width - 6;
   }

   public int getContentHeight() {
      return this.getSize() * 18;
   }

   public void drawBackground() {
   }

   public void drawSlot(int var1, int var2, int var3, int var4, int var5, int var6) {
      String var8 = (String)this.arrayList.get(var1);
      if (var8.equals("OFF")) {
         var8 = LanguageFileLoader.translate("of.options.shaders.packNone");
      } else if (var8.equals("(internal)")) {
         var8 = LanguageFileLoader.translate("of.options.shaders.packDefault");
      }

      this.guiShaders.drawCenteredText(var8, this.width / 2, var3 + 1, (int)TEXT_COLOR);
   }

   public int getSelectedIndex() {
      return this.selectedIndex;
   }

   static Minecraft getMinecraftForShaderPackList(ShaderPackList var0) {
      return var0.mc;
   }
}
