package net.minecraft.client.resources;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiListExtended$IGuiListEntry;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ResourceLocation;

public abstract class ResourcePackListEntry implements GuiListExtended$IGuiListEntry {
   public static final ResourceLocation RESOURCE_PACKS_TEXTURE = new ResourceLocation("textures/gui/resource_packs.png");
   public static final IChatComponent G = new ChatComponentTranslation("resourcePack.incompatible", new Object[0]);
   public static final IChatComponent R = new ChatComponentTranslation("resourcePack.incompatible.old", new Object[0]);
   public static final IChatComponent L = new ChatComponentTranslation("resourcePack.incompatible.new", new Object[0]);
   public final Minecraft mc;
   public final GuiScreenResourcePacks resourcePacksGUI;

   public ResourcePackListEntry(GuiScreenResourcePacks var1) {
      this.resourcePacksGUI = var1;
      this.mc = Minecraft.getMinecraft();
   }

   public void drawEntry(int var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8) {
      int var10 = this.F();
      if (var10 != 1) {
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         Gui.H((float)(var2 - 1), (float)(var3 - 1), (float)(var2 + var4 - 9), (float)(var3 + var5 + 1), -8978432);
      }

      this.l();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
      String var11 = this.L();
      String var12 = this.G();
      if ((this.mc.gameSettings.touchscreen || var8) && this.L2()) {
         this.mc.getTextureManager().bindTexture(RESOURCE_PACKS_TEXTURE);
         Gui.H((float)var2, (float)var3, (float)(var2 + 32), (float)(var3 + 32), -1601138544);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         int var13 = var6 - var2;
         int var14 = var7 - var3;
         if (var10 < 1) {
            var11 = G.getFormattedText();
            var12 = R.getFormattedText();
         }

         if (var10 > 1) {
            var11 = G.getFormattedText();
            var12 = L.getFormattedText();
         }

         if (this.x()) {
            if (var13 < 32) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            }

            Gui.drawModalRectWithCustomSizedTexture(var2, var3, 0.0F, 0.0F, 32, 32, 256.0F, 256.0F);
         }

         if (this.c()) {
            if (var13 < 16) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 32.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            }

            Gui.drawModalRectWithCustomSizedTexture(var2, var3, 32.0F, 0.0F, 32, 32, 256.0F, 256.0F);
         }

         if (this.s()) {
            if (var13 < 32 && var13 > 16 && var14 < 16) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 96.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            }

            Gui.drawModalRectWithCustomSizedTexture(var2, var3, 96.0F, 0.0F, 32, 32, 256.0F, 256.0F);
         }

         if (this.m()) {
            if (var13 < 32 && var13 > 16 && var14 > 16) {
               Gui.drawModalRectWithCustomSizedTexture(var2, var3, 64.0F, 32.0F, 32, 32, 256.0F, 256.0F);
            }

            Gui.drawModalRectWithCustomSizedTexture(var2, var3, 64.0F, 0.0F, 32, 32, 256.0F, 256.0F);
         }
      }

      int var16 = this.mc.fontRendererObj.getStringWidthCached(var11);
      if (var16 > 157) {
         String var10000 = this.mc.fontRendererObj.trimStringToWidth(var11, 157 - this.mc.fontRendererObj.getStringWidthCached("..."));
         var11 = var10000 + "...";
      }

      this.mc.fontRendererObj.drawStringWithShadow(var11, (double)((float)(var2 + 32 + 2)), (double)((float)(var3 + 1)), 16777215);
      List var17 = this.mc.fontRendererObj.listFormattedStringToWidth(var12, 157);
      int var15 = 0;
      if (var15 < 2 && var15 < var17.size()) {
         this.mc.fontRendererObj.drawStringWithShadow((String)var17.get(var15), (double)((float)(var2 + 32 + 2)), (double)((float)(var3 + 12 + 10 * var15)), 8421504);
         ++var15;
      }

   }

   public abstract int F();

   public abstract String G();

   public abstract String L();

   public abstract void l();

   public boolean L2() {
      return true;
   }

   public boolean x() {
      return !this.resourcePacksGUI.hasResourcePackEntry(this);
   }

   public boolean c() {
      return this.resourcePacksGUI.hasResourcePackEntry(this);
   }

   public boolean s() {
      List var1 = this.resourcePacksGUI.getListContaining(this);
      int var2 = var1.indexOf(this);
      return var2 > 0 && ((ResourcePackListEntry)var1.get(var2 - 1)).L2();
   }

   public boolean m() {
      List var1 = this.resourcePacksGUI.getListContaining(this);
      int var2 = var1.indexOf(this);
      return var2 >= 0 && var2 < var1.size() - 1 && ((ResourcePackListEntry)var1.get(var2 + 1)).L2();
   }

   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (this.L2() && var5 <= 32) {
         if (this.x()) {
            this.resourcePacksGUI.markChanged();
            int var12 = this.F();
            if (var12 != 1) {
               String var14 = I18n.format("resourcePack.incompatible.confirm.title", new Object[0]);
               String var10 = I18n.format("resourcePack.incompatible.confirm." + (var12 > 1 ? "new" : "old"), new Object[0]);
               this.mc.displayGuiScreen(new GuiYesNo(new ResourcePackListEntry$1(this), var14, var10, 0));
            }

            this.resourcePacksGUI.getListContaining(this).remove(this);
            this.resourcePacksGUI.getSelectedResourcePacks().add(0, this);
            return true;
         }

         if (var5 < 16 && this.c()) {
            this.resourcePacksGUI.getListContaining(this).remove(this);
            this.resourcePacksGUI.getAvailableResourcePacks().add(0, this);
            this.resourcePacksGUI.markChanged();
            return true;
         }

         if (var5 > 16 && var6 < 16 && this.s()) {
            List var11 = this.resourcePacksGUI.getListContaining(this);
            int var13 = var11.indexOf(this);
            var11.remove(this);
            var11.add(var13 - 1, this);
            this.resourcePacksGUI.markChanged();
            return true;
         }

         if (var5 > 16 && var6 > 16 && this.m()) {
            List var8 = this.resourcePacksGUI.getListContaining(this);
            int var9 = var8.indexOf(this);
            var8.remove(this);
            var8.add(var9 + 1, this);
            this.resourcePacksGUI.markChanged();
            return true;
         }
      }

      return false;
   }

   public void setSelected(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }
}
