package net.minecraft.client.renderer.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.model.ModelZombieVillager;
import net.minecraft.client.renderer.entity.layers.LayerCustomHead;
import net.minecraft.client.renderer.entity.layers.LayerHeldItem;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.layers.LayerVillagerArmor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.ResourceLocation;

public class RenderZombie extends RenderBiped {
   public static final ResourceLocation zombieTextures = new ResourceLocation("textures/entity/zombie/zombie.png");
   public static final ResourceLocation zombieVillagerTextures = new ResourceLocation("textures/entity/zombie/zombie_villager.png");
   public final ModelBiped w;
   public final ModelZombieVillager zombieVillagerModel;
   public final List d;
   public final List q;

   public RenderZombie(RenderManager var1) {
      super(var1, new ModelZombie(), 0.5F, 1.0F);
      LayerRenderer var2 = (LayerRenderer)this.layerRenderers.get(0);
      this.w = this.modelBipedMain;
      this.zombieVillagerModel = new ModelZombieVillager();
      this.addLayer(new LayerHeldItem(this));
      RenderZombie$1 var3 = new RenderZombie$1(this, this);
      this.addLayer(var3);
      this.q = Lists.newArrayList(this.layerRenderers);
      if (var2 instanceof LayerCustomHead) {
         this.removeLayer(var2);
         this.addLayer(new LayerCustomHead(this.zombieVillagerModel.bipedHead));
      }

      this.removeLayer(var3);
      this.addLayer(new LayerVillagerArmor(this));
      this.d = Lists.newArrayList(this.layerRenderers);
   }

   public void doRender(EntityZombie var1, double var2, double var4, double var6, float var8, float var9) {
      this.s(var1);
      super.doRender(var1, var2, var4, var6, var8, var9);
   }

   public ResourceLocation getEntityTexture(EntityZombie var1) {
      return var1.isVillager() ? zombieVillagerTextures : zombieTextures;
   }

   public void s(EntityZombie var1) {
      if (var1.isVillager()) {
         this.mainModel = this.zombieVillagerModel;
         this.layerRenderers = this.d;
      } else {
         this.mainModel = this.w;
         this.layerRenderers = this.q;
      }

      this.modelBipedMain = (ModelBiped)this.mainModel;
   }

   public void rotateCorpse(EntityZombie var1, float var2, float var3, float var4) {
      if (var1.isConverting()) {
         var3 += (float)(Math.cos((double)var1.ticksExisted * (double)3.25F) * Math.PI * (double)0.25F);
      }

      super.rotateCorpse(var1, var2, var3, var4);
   }

   public ResourceLocation getEntityTexture(EntityLiving var1) {
      return this.getEntityTexture((EntityZombie)var1);
   }

   public void doRender(EntityLiving var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityZombie)var1, var2, var4, var6, var8, var9);
   }

   public void rotateCorpse(EntityLivingBase var1, float var2, float var3, float var4) {
      this.rotateCorpse((EntityZombie)var1, var2, var3, var4);
   }

   public void doRender(EntityLivingBase var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityZombie)var1, var2, var4, var6, var8, var9);
   }

   public ResourceLocation getEntityTexture(Entity var1) {
      return this.getEntityTexture((EntityZombie)var1);
   }

   public void doRender(Entity var1, double var2, double var4, double var6, float var8, float var9) {
      this.doRender((EntityZombie)var1, var2, var4, var6, var8, var9);
   }
}
