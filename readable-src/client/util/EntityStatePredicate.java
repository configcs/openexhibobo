package client.util;

import client.misc.ShaderValueType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;

public enum EntityStatePredicate implements BooleanExpression {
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

   public String predicateName;
   public RenderManager renderManager;
   public static final EntityStatePredicate[] entityStatePredicateArray = values();

   EntityStatePredicate(String arg2) {
      this.predicateName = arg2;
      this.renderManager = Minecraft.getMinecraft().getRenderManager();
   }

   public String getText() {
      return this.predicateName;
   }

   @Override
   public ShaderValueType getShaderValueType() {
      return ShaderValueType.BOOL;
   }

   @Override
   public boolean evaluate() {
      if (Minecraft.getMinecraft().getRenderViewEntity() instanceof EntityLivingBase var2) {
         switch (this) {
            case IS_ALIVE:
               return var2.isEntityAlive();
            case IS_BURNING:
               return var2.isBurning();
            case IS_CHILD:
               return var2.isChild();
            case IS_GLOWING:
            default:
               break;
            case IS_HURT:
               return var2.hurtTime > 0;
            case IS_IN_LAVA:
               return var2.isInLava();
            case IS_IN_WATER:
               return var2.isInWater();
            case IS_INVISIBLE:
               return var2.isInvisible();
            case IS_ON_GROUND:
               return var2.onGround;
            case IS_RIDDEN:
               return var2.riddenByEntity != null;
            case IS_RIDING:
               return var2.isRiding();
            case IS_SNEAKING:
               return var2.isSneaking();
            case IS_SPRINTING:
               return var2.isSprinting();
            case IS_WET:
               return var2.isWet();
         }
      }

      return false;
   }

   public static EntityStatePredicate computeEntityStatePredicate(String var0) {
      if (var0 == null) {
         return null;
      }

      for (int var2 = 0; var2 < entityStatePredicateArray.length; var2++) {
         EntityStatePredicate var3 = entityStatePredicateArray[var2];
         if (var3.getText().equals(var0)) {
            return var3;
         }
      }

      return null;
   }
}
