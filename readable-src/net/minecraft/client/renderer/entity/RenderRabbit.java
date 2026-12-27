package net.minecraft.client.renderer.entity;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

public class RenderRabbit extends RenderLiving {
   public static final ResourceLocation BROWN = new ResourceLocation("textures/entity/rabbit/brown.png");
   public static final ResourceLocation WHITE = new ResourceLocation("textures/entity/rabbit/white.png");
   public static final ResourceLocation BLACK = new ResourceLocation("textures/entity/rabbit/black.png");
   public static final ResourceLocation y = new ResourceLocation("textures/entity/rabbit/gold.png");
   public static final ResourceLocation d = new ResourceLocation("textures/entity/rabbit/salt.png");
   public static final ResourceLocation q = new ResourceLocation("textures/entity/rabbit/white_splotched.png");
   public static final ResourceLocation TOAST = new ResourceLocation("textures/entity/rabbit/toast.png");
   public static final ResourceLocation CAERBANNOG = new ResourceLocation("textures/entity/rabbit/caerbannog.png");

   public RenderRabbit(RenderManager var1, ModelBase var2, float var3) {
      super(var1, var2, var3);
   }

   public ResourceLocation getEntityTexture(EntityRabbit var1) {
      String var2 = EnumChatFormatting.getTextWithoutFormattingCodes(var1.getName());
      if (var2 != null && var2.equals("Toast")) {
         return TOAST;
      } else {
         switch (var1.getRabbitType()) {
            case 0:
            default:
               return BROWN;
            case 1:
               return WHITE;
            case 2:
               return BLACK;
            case 3:
               return q;
            case 4:
               return y;
            case 5:
               return d;
            case 99:
               return CAERBANNOG;
         }
      }
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityRabbit)var1);
   }
}
