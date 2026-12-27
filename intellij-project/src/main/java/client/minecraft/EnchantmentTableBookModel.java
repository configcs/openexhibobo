package client.minecraft;

import client.misc.CustomEntityModel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityEnchantmentTableRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntityEnchantmentTable;

public class EnchantmentTableBookModel extends CustomEntityModel {
   public EnchantmentTableBookModel() {
      super(TileEntityEnchantmentTable.class, "book", 0.0F);
   }

   public ModelBase getModelBase() {
      return new ModelBook();
   }

   public ModelRenderer computeModelRenderer(ModelBase var1, String var2) {
      if (!(var1 instanceof ModelBook var3)) {
         return null;
      } else {
         return var2.equals("cover_right") ? var3.coverRight : (var2.equals("cover_left") ? var3.coverLeft : (var2.equals("pages_right") ? var3.Y : (var2.equals("pages_left") ? var3.V : (var2.equals("flipping_page_right") ? var3.L : (var2.equals("flipping_page_left") ? var3.P : (var2.equals("book_spine") ? var3.Z : null))))));
      }
   }

   public String[] getTextArray() {
      return new String[]{"cover_right", "cover_left", "pages_right", "pages_left", "flipping_page_right", "flipping_page_left", "book_spine"};
   }

   public ModelTextureBinding computeModelTextureBinding(ModelBase var1, float var2) {
      TileEntityRendererDispatcher var3 = TileEntityRendererDispatcher.instance;
      Object var4 = var3.getSpecialRendererByClass(TileEntityEnchantmentTable.class);
      if (!(var4 instanceof TileEntityEnchantmentTableRenderer)) {
         return null;
      } else {
         if (((TileEntitySpecialRenderer)var4).getEntityClass() == null) {
            var4 = new TileEntityEnchantmentTableRenderer();
            ((TileEntitySpecialRenderer)var4).setRendererDispatcher(var3);
         }

         if (!Reflector.reflectorField_69.exists()) {
            Config.warn("Field not found: TileEntityEnchantmentTableRenderer.modelBook");
            return null;
         } else {
            Reflector.setFieldValue(var4, Reflector.reflectorField_69, var1);
            return (ModelTextureBinding)var4;
         }
      }
   }
}
