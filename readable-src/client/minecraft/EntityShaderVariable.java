package client.minecraft;

import client.misc.ShaderValueType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;

public enum EntityShaderVariable implements FloatExpressionVariable {
   LIMB_SWING("limb_swing"),
   LIMB_SWING_SPEED("limb_speed"),
   AGE("age"),
   HEAD_YAW("head_yaw"),
   HEAD_PITCH("head_pitch"),
   SCALE("scale"),
   HEALTH("health"),
   HURT_TIME("hurt_time"),
   IDLE_TIME("idle_time"),
   MAX_HEALTH("max_health"),
   MOVE_FORWARD("move_forward"),
   MOVE_STRAFING("move_strafing"),
   PARTIAL_TICKS("partial_ticks"),
   POS_X("pos_x"),
   POS_Y("pos_y"),
   POS_Z("pos_z"),
   REVENGE_TIME("revenge_time"),
   SWING_PROGRESS("swing_progress");

   public String variableName;
   public RenderManager renderManager;
   public static final EntityShaderVariable[] entityShaderVariableArray = values();

   EntityShaderVariable(String arg2) {
      this.variableName = arg2;
      this.renderManager = Minecraft.getMinecraft().getRenderManager();
   }

   public String getText() {
      return this.variableName;
   }

   @Override
   public ShaderValueType getShaderValueType() {
      return ShaderValueType.FLOAT;
   }

   @Override
   public float getAmount() {
      Render var1 = this.renderManager.r;
      if (var1 == null) {
         return 0.0F;
      }

      if (var1 instanceof RendererLivingEntity var2) {
         switch (this) {
            case LIMB_SWING:
               return var2.e;
            case LIMB_SWING_SPEED:
               return var2.F;
            case AGE:
               return var2.U;
            case HEAD_YAW:
               return var2.i;
            case HEAD_PITCH:
               return var2.j;
            case SCALE:
               return var2.G;
            default:
               EntityLivingBase var3 = var2.m;
               if (var3 == null) {
                  return 0.0F;
               }

               switch (this) {
                  case HEALTH:
                     return var3.getHealth();
                  case HURT_TIME:
                     return var3.hurtTime;
                  case IDLE_TIME:
                     return var3.W();
                  case MAX_HEALTH:
                     return var3.getMaxHealth();
                  case MOVE_FORWARD:
                     return var3.moveForward;
                  case MOVE_STRAFING:
                     return var3.moveStrafing;
                  case PARTIAL_TICKS:
                  default:
                     break;
                  case POS_X:
                     return (float)var3.posX;
                  case POS_Y:
                     return (float)var3.posY;
                  case POS_Z:
                     return (float)var3.posZ;
                  case REVENGE_TIME:
                     return var3.getRevengeTimer();
                  case SWING_PROGRESS:
                     return var3.getSwingProgress(var2.u);
               }
         }
      }

      return 0.0F;
   }

   public static EntityShaderVariable computeEntityShaderVariable(String var0) {
      if (var0 == null) {
         return null;
      }

      for (int var2 = 0; var2 < entityShaderVariableArray.length; var2++) {
         EntityShaderVariable var3 = entityShaderVariableArray[var2];
         if (var3.getText().equals(var0)) {
            return var3;
         }
      }

      return null;
   }
}
