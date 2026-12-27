package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.ResourcePackListEntry;
import net.minecraft.util.EnumChatFormatting;

public abstract class GuiResourcePackList extends GuiListExtended {
   public final Minecraft mc;
   public final List Z;
   public static final long c = -7729237276307226625L;

   public GuiResourcePackList(Minecraft var1, int var2, int var3, List var4) {
      super(var1, var2, var3, 32, var3 - 55 + 4, 36);
      this.mc = var1;
      this.Z = var4;
      this.f = false;
      this.setHasListHeader(true, (int)((float)var1.fontRendererObj.FONT_HEIGHT * 1.5F));
   }

   public void drawListHeader(int var1, int var2, Tessellator var3) {
      String var10000 = String.valueOf(EnumChatFormatting.UNDERLINE);
      String var4 = var10000 + String.valueOf(EnumChatFormatting.BOLD) + this.getListHeader();
      this.mc.fontRendererObj.drawStringWithShadow(var4, (float)(var1 + this.width / 2 - this.mc.fontRendererObj.getStringWidthCached(var4) / 2), (float)Math.min(this.top + 3, var2), (int)c);
   }

   public abstract String getListHeader();

   public List getList() {
      return this.Z;
   }

   public int getSize() {
      return this.getList().size();
   }

   public ResourcePackListEntry getListEntry(int var1) {
      return (ResourcePackListEntry)this.getList().get(var1);
   }

   public int getListWidth() {
      return this.width;
   }

   public int getScrollBarX() {
      return this.right - 6;
   }

   public GuiListExtended$IGuiListEntry getListEntry2(int var1) {
      return this.getListEntry(var1);
   }
}
