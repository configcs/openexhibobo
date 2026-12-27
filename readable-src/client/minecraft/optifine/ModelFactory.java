package client.minecraft.optifine;

import client.minecraft.ModelPartExpression;
import client.util.ModelResourceProvider;
import net.minecraft.client.model.ModelRenderer;

public interface ModelFactory extends ModelResourceProvider {
   ModelRenderer computeModelRenderer(String var1);

   ModelPartExpression computeModelPartExpression(String var1);
}
