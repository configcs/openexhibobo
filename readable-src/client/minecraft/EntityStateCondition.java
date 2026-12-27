package client.minecraft;

import client.misc.ShaderValueType;
import client.util.BooleanExpression;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

public enum EntityStateCondition implements BooleanExpression {
   IS_ALIVE("is_alive"),
   IS_BURNING("is_burning"),
   IS_CHILD("is_child"),
   IS_GLOWING("is_glowing"),
   IS_HURT("is_hurt"),
   IS_IN_LAVA("is_in_lava"),
   IS_IN_WATER("is_in_water"),
   IS_INVISIBLE("is_invisible"),
   IS_ON_GROUND("is_on_ground"),
   IS_RIDDEN("is_ridden"),
   IS_RIDING("is_riding"),
   IS_SNEAKING("is_sneaking"),
   IS_SPRINTING("is_sprinting"),
   IS_WET("is_wet");

   public String conditionName;
   public RenderManager renderManager;
   public static final EntityStateCondition[] entityStateConditionArray = values();

   EntityStateCondition(String arg2) {
      this.conditionName = arg2;
      this.renderManager = Minecraft.getMinecraft().getRenderManager();
   }

   public String getText() {
      return this.conditionName;
   }

   @Override
   public ShaderValueType getShaderValueType() {
      return ShaderValueType.BOOL;
   }

   @Override
   public boolean evaluate() {
      Render var1 = this.renderManager.r;
      if (var1 == null) {
         return false;
      }

      if (var1 instanceof RendererLivingEntity var2) {
         EntityLivingBase var3 = var2.m;
         if (var3 == null) {
            return false;
         }

         switch (this) {
            case IS_ALIVE:
               return var3.isEntityAlive();
            case IS_BURNING:
               return var3.isBurning();
            case IS_CHILD:
               return var3.isChild();
            case IS_GLOWING:
            default:
               break;
            case IS_HURT:
               return var3.hurtTime > 0;
            case IS_IN_LAVA:
               return var3.isInLava();
            case IS_IN_WATER:
               return var3.isInWater();
            case IS_INVISIBLE:
               return var3.isInvisible();
            case IS_ON_GROUND:
               return var3.onGround;
            case IS_RIDDEN:
               return var3.riddenByEntity != null;
            case IS_RIDING:
               return var3.isRiding();
            case IS_SNEAKING:
               return var3.isSneaking();
            case IS_SPRINTING:
               return var3.isSprinting();
            case IS_WET:
               return var3.isWet();
         }
      }

      return false;
   }

   public static EntityStateCondition computeEntityStateCondition(String var0) {
      if (var0 == null) {
         return null;
      }

      for (int var2 = 0; var2 < entityStateConditionArray.length; var2++) {
         EntityStateCondition var3 = entityStateConditionArray[var2];
         if (var3.getText().equals(var0)) {
            return var3;
         }
      }

      return null;
   }
}
