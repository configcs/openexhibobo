package client.minecraft;

import net.minecraft.util.ResourceLocation;

public interface ModelTextureBinding {
   Class getEntityClass();

   void setEntityClass(Class var1);

   ResourceLocation getTextureLocation();

   void setTextureLocation(ResourceLocation var1);
}
