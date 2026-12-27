package net.minecraft.client.resources.data;

import java.util.Collections;
import java.util.List;

public class TextureMetadataSection implements IMetadataSection {
   public final boolean g;
   public final boolean R;
   public final List listMipmaps;

   public TextureMetadataSection(boolean var1, boolean var2, List var3) {
      this.g = var1;
      this.R = var2;
      this.listMipmaps = var3;
   }

   public boolean o() {
      return this.g;
   }

   public boolean M() {
      return this.R;
   }

   public List getListMipmaps() {
      return Collections.unmodifiableList(this.listMipmaps);
   }
}
