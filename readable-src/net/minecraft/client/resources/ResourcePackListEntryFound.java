package net.minecraft.client.resources;

import net.minecraft.client.gui.GuiScreenResourcePacks;

public class ResourcePackListEntryFound extends ResourcePackListEntry {
   public final ResourcePackRepository$Entry r;

   public ResourcePackListEntryFound(GuiScreenResourcePacks var1, ResourcePackRepository$Entry var2) {
      super(var1);
      this.r = var2;
   }

   public void l() {
      this.r.bindTexturePackIcon(this.mc.getTextureManager());
   }

   public int F() {
      return this.r.w();
   }

   public String G() {
      return this.r.getTexturePackDescription();
   }

   public String L() {
      return this.r.getResourcePackName();
   }

   public ResourcePackRepository$Entry N() {
      return this.r;
   }
}
