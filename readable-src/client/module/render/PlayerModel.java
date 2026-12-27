package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.RenderEntityEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.Setting;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelChicken;
import net.minecraft.client.model.ModelCow;
import net.minecraft.client.model.ModelCreeper;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.model.ModelSheep1;
import net.minecraft.client.model.ModelZombie;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class PlayerModel extends Module {
   public static final ResourceLocation resource = new ResourceLocation("textures/entity/zombie/zombie.png");
   public static final ResourceLocation resource_2 = new ResourceLocation("textures/entity/creeper/creeper.png");
   public static final ResourceLocation resource_3 = new ResourceLocation("textures/entity/chicken.png");
   public static final ResourceLocation resource_4 = new ResourceLocation("textures/entity/pig/pig.png");
   public static final ResourceLocation resource_5 = new ResourceLocation("textures/entity/cow/cow.png");
   public static final ResourceLocation resource_6 = new ResourceLocation("textures/entity/sheep/sheep.png");
   public ModelBase modelBase;
   public ModelBase modelBase_2;
   public ModelBase modelBase_3;
   public ModelBase modelBase_4;
   public ModelBase modelBase_5;
   public ModelBase modelBase_6;
   public boolean savedSneaking;
   public boolean savedBipedSneak;
   public boolean savedModelRiding;
   public Entity entity;
   public boolean poseModified;

   public PlayerModel(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("STATE", new Setting("STATE", new ModeSetting("State", "None", new String[]{"None", "Sneak", "Sit"}), "Visual player pose."));
      this.settingMap.put("MODEL", new Setting("MODEL", new ModeSetting("Model", "Default", new String[]{"Default", "Zombie", "Creeper", "Chicken", "Pig", "Cow", "Sheep"}), "Visual player model."));
      this.settingMap.put("SCALE", new Setting("SCALE", (double)1.0F, "Visual player scale.", 0.1, (double)0.5F, (double)3.0F));
   }

   public void onEnable() {
      this.modelBase = new ModelZombie();
      this.modelBase_2 = new ModelCreeper();
      this.modelBase_3 = new ModelChicken();
      this.modelBase_4 = new ModelPig();
      this.modelBase_5 = new ModelCow();
      this.modelBase_6 = new ModelSheep1();
      this.poseModified = false;
   }

   public void onDisable() {
      this.modelBase = null;
      this.modelBase_2 = null;
      this.modelBase_3 = null;
      this.modelBase_4 = null;
      this.modelBase_5 = null;
      this.modelBase_6 = null;
      if (mc.thePlayer != null && this.poseModified) {
         mc.thePlayer.setSneaking(mc.gameSettings.keyBindSneak.isKeyDown());
         if (mc.thePlayer.ridingEntity == mc.thePlayer) {
            mc.thePlayer.ridingEntity = null;
         }

         this.poseModified = false;
      }

   }

   @EventSubscribe(
      x = {RenderEntityEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof RenderEntityEvent var3) {
         if (var3.getEntityLivingBase() == mc.thePlayer) {
            String var4 = ((ModeSetting)((Setting)this.settingMap.get("STATE")).getValue()).getText_2();
            String var5 = ((ModeSetting)((Setting)this.settingMap.get("MODEL")).getValue()).getText_2();
            float var6 = ((Number)((Setting)this.settingMap.get("SCALE")).getValue()).floatValue();
            if (var3.isPreRender()) {
               boolean var7 = !var4.equals("None");
               boolean var8 = !var5.equals("Default");
               boolean var9 = var6 != 1.0F;
               if (!var7 && !var8 && !var9) {
                  return;
               }

               Render var10 = mc.getRenderManager().getEntityRenderObject(mc.thePlayer);
               if (!(var10 instanceof RendererLivingEntity)) {
                  return;
               }

               RendererLivingEntity var11 = (RendererLivingEntity)var10;
               this.savedSneaking = mc.thePlayer.isSneaking();
               this.entity = mc.thePlayer.ridingEntity;
               this.savedModelRiding = var11.mainModel.isRiding;
               this.savedBipedSneak = var11.mainModel instanceof ModelBiped && ((ModelBiped)var11.mainModel).isSneak;
               if (var4.equals("Sneak")) {
                  mc.thePlayer.setSneaking(true);
               }

               if (var4.equals("Sit")) {
                  mc.thePlayer.ridingEntity = mc.thePlayer;
               }

               if (var4.equals("Sneak") && var11.mainModel instanceof ModelBiped) {
                  ((ModelBiped)var11.mainModel).isSneak = true;
               }

               if (var4.equals("Sit")) {
                  var11.mainModel.isRiding = true;
               }

               this.poseModified = var7;
               if (var8 || var9) {
                  var3.setCancelled(true);
                  this.renderCustomModel(var11, var5, var6, var3);
                  this.processRendererLivingEntity(var11);
               }
            } else {
               if (!this.poseModified) {
                  return;
               }

               Render var12 = mc.getRenderManager().getEntityRenderObject(mc.thePlayer);
               if (var12 instanceof RendererLivingEntity) {
                  this.processRendererLivingEntity((RendererLivingEntity)var12);
               }
            }

         }
      }
   }

   public void renderCustomModel(RendererLivingEntity var1, String var2, float var3, RenderEntityEvent var4) {
      GlStateManager.pushMatrix();
      if (var3 != 1.0F) {
         GlStateManager.scale(var3, var3, var3);
      }

      ModelBase var6 = var1.mainModel;
      boolean var7 = !var2.equals("Default");
      if (var7) {
         ModelBase var8 = this.computeModelBase(var2);
         if (var8 == null) {
            GlStateManager.popMatrix();
            return;
         }

         var1.mainModel = var8;
         var8.isRiding = var6.isRiding;
         if (var8 instanceof ModelBiped && var6 instanceof ModelBiped) {
            ((ModelBiped)var8).isSneak = ((ModelBiped)var6).isSneak;
         }

         mc.getTextureManager().bindTexture(this.computeResourceLocation(var2));
      }

      GlStateManager.enableAlpha();

      try {
         var1.mainModel.setLivingAnimations(mc.thePlayer, var4.getAmount(), var4.getAmount_2(), mc.timer.renderPartialTicks);
      } catch (ClassCastException var9) {
      }

      var1.mainModel.setRotationAngles(var4.getAmount(), var4.getAmount_2(), var4.getAmount_3(), var4.getAmount_4(), var4.getAmount_5(), var4.getAmount_7(), mc.thePlayer);
      if (var7) {
         var1.mainModel.render(mc.thePlayer, var4.getAmount(), var4.getAmount_2(), var4.getAmount_3(), var4.getAmount_4(), var4.getAmount_5(), var4.getAmount_7());
      } else {
         var1.renderModel(mc.thePlayer, var4.getAmount(), var4.getAmount_2(), var4.getAmount_3(), var4.getAmount_4(), var4.getAmount_5(), var4.getAmount_7());
      }

      var1.mainModel = var6;
      GlStateManager.popMatrix();
   }

   public void processRendererLivingEntity(RendererLivingEntity var1) {
      mc.thePlayer.setSneaking(this.savedSneaking);
      mc.thePlayer.ridingEntity = this.entity;
      var1.mainModel.isRiding = this.savedModelRiding;
      if (var1.mainModel instanceof ModelBiped) {
         ((ModelBiped)var1.mainModel).isSneak = this.savedBipedSneak;
      }

      this.poseModified = false;
   }

   public ModelBase computeModelBase(String var1) {
      switch (var1) {
         case "Zombie" -> {
            return this.modelBase;
         }
         case "Creeper" -> {
            return this.modelBase_2;
         }
         case "Chicken" -> {
            return this.modelBase_3;
         }
         case "Pig" -> {
            return this.modelBase_4;
         }
         case "Cow" -> {
            return this.modelBase_5;
         }
         case "Sheep" -> {
            return this.modelBase_6;
         }
         default -> {
            return null;
         }
      }
   }

   public ResourceLocation computeResourceLocation(String var1) {
      switch (var1) {
         case "Zombie" -> {
            return resource;
         }
         case "Creeper" -> {
            return resource_2;
         }
         case "Chicken" -> {
            return resource_3;
         }
         case "Pig" -> {
            return resource_4;
         }
         case "Cow" -> {
            return resource_5;
         }
         case "Sheep" -> {
            return resource_6;
         }
         default -> {
            return null;
         }
      }
   }
}
