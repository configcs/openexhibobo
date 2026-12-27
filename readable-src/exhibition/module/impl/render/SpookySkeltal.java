package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.module.impl.hud.HUD;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class SpookySkeltal extends Module {
   public static final Map JOINT_ANGLES = new HashMap();

   public SpookySkeltal(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_2;
   }

   public void onToggle() {
      JOINT_ANGLES.clear();
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      boolean var2 = ((HUD)Client.getModuleManager().getObjectForClass(HUD.class)).computeSetting("CLIENT-NAME").getValue().toString().equals("Genesis");
      boolean var3 = GL11.glIsEnabled(2896);
      if (var3) {
         GL11.glDisable(2896);
      }

      RenderUtil.setDepthState(true);
      GL11.glDisable(2848);
      JOINT_ANGLES.keySet().removeIf((java.lang.Object p0) -> SpookySkeltal.lambda$onEvent$0(((net.minecraft.entity.player.EntityPlayer) p0)));
      mc.theWorld.loadedEntityList.forEach((java.lang.Object p0) -> SpookySkeltal.lambda$onEvent$1(false, ((net.minecraft.entity.Entity) p0)));
      RenderUtil.setDepthState(false);
      if (var3) {
         GL11.glEnable(2896);
      }

   }

   public static void recordJointAngles(EntityPlayer var0, ModelPlayer var1) {
      float[][] var2 = (float[][])JOINT_ANGLES.getOrDefault(var0, new float[5][3]);
      var2[0][0] = var1.bipedHead.rotateAngleX;
      var2[0][1] = var1.bipedHead.rotateAngleY;
      var2[0][2] = var1.bipedHead.rotateAngleZ;
      var2[1][0] = var1.bipedRightArm.rotateAngleX;
      var2[1][1] = var1.bipedRightArm.rotateAngleY;
      var2[1][2] = var1.bipedRightArm.rotateAngleZ;
      var2[2][0] = var1.bipedLeftArm.rotateAngleX;
      var2[2][1] = var1.bipedLeftArm.rotateAngleY;
      var2[2][2] = var1.bipedLeftArm.rotateAngleZ;
      var2[3][0] = var1.bipedRightLeg.rotateAngleX;
      var2[3][1] = var1.bipedRightLeg.rotateAngleY;
      var2[3][2] = var1.bipedRightLeg.rotateAngleZ;
      var2[4][0] = var1.bipedLeftLeg.rotateAngleX;
      var2[4][1] = var1.bipedLeftLeg.rotateAngleY;
      var2[4][2] = var1.bipedLeftLeg.rotateAngleZ;
      JOINT_ANGLES.put(var0, var2);
   }

   public static void lambda$onEvent$1(boolean var0, Entity var1) {
      if (var1 instanceof EntityPlayer var2) {
         if (var2 != mc.thePlayer && !var2.isInvisible()) {
            float[][] var3 = (float[][])JOINT_ANGLES.get(var2);
            if (var3 != null) {
               GL11.glPushMatrix();
               GL11.glLineWidth(var0 ? 3.0F : 1.0F);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               Vec3 var4 = RenderUtil.getVec3ForEntityPlayer(var2);
               double var5 = var4.k() - RenderManager.P;
               double var7 = var4.u() - RenderManager.g;
               double var9 = var4.j() - RenderManager.m;
               GL11.glTranslated(var5, var7, var9);
               float var11 = var2.prevRenderYawOffset + (var2.renderYawOffset - var2.prevRenderYawOffset) * mc.timer.renderPartialTicks;
               if (!var0) {
                  GL11.glRotatef(-var11, 0.0F, 1.0F, 0.0F);
               }

               GL11.glTranslated((double)0.0F, (double)0.0F, var2.isSneaking() ? -0.235 : (double)0.0F);
               float var12 = var2.isSneaking() ? 0.6F : 0.75F;
               float var13 = 0.0F;

               try {
                  Render var14 = mc.getRenderManager().getEntityRenderObject(var1);
                  if (var14 != null && mc.getRenderManager().renderEngine != null && var14 instanceof RenderPlayer) {
                     RenderPlayer var15 = (RenderPlayer)var14;
                     if (var15.getMainModel().smallArms) {
                        var13 = 0.05F;
                     }
                  }
               } catch (Exception var16) {
               }

               GL11.glPushMatrix();
               GL11.glTranslated((double)-0.125F, (double)var12, (double)0.0F);
               if (!var0) {
                  if (var3[3][0] != 0.0F) {
                     GL11.glRotatef(var3[3][0] * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                  }

                  if (var3[3][1] != 0.0F) {
                     GL11.glRotatef(var3[3][1] * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                  }

                  if (var3[3][2] != 0.0F) {
                     GL11.glRotatef(var3[3][2] * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                  }
               }

               GL11.glBegin(3);
               GL11.glVertex3d((double)0.0F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.0F, (double)(-var12), (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.125F, (double)var12, (double)0.0F);
               if (!var0) {
                  if (var3[4][0] != 0.0F) {
                     GL11.glRotatef(var3[4][0] * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                  }

                  if (var3[4][1] != 0.0F) {
                     GL11.glRotatef(var3[4][1] * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                  }

                  if (var3[4][2] != 0.0F) {
                     GL11.glRotatef(var3[4][2] * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                  }
               }

               GL11.glBegin(3);
               GL11.glVertex3d((double)0.0F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.0F, (double)(-var12), (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glTranslated((double)0.0F, (double)0.0F, var2.isSneaking() ? (double)0.25F : (double)0.0F);
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.0F, var2.isSneaking() ? -0.05 : (double)0.0F, var2.isSneaking() ? -0.01725 : (double)0.0F);
               GL11.glPushMatrix();
               GL11.glTranslated((double)-0.375F + (double)var13, (double)var12 + 0.55, (double)0.0F);
               if (!var0) {
                  if (var3[1][0] != 0.0F) {
                     GL11.glRotatef(var3[1][0] * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                  }

                  if (var3[1][1] != 0.0F) {
                     GL11.glRotatef(var3[1][1] * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                  }

                  if (var3[1][2] != 0.0F) {
                     GL11.glRotatef(-var3[1][2] * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                  }
               }

               GL11.glBegin(3);
               GL11.glVertex3d((double)0.0F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.0F, (double)-0.5F, (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.375F - (double)var13, (double)var12 + 0.55, (double)0.0F);
               if (!var0) {
                  if (var3[2][0] != 0.0F) {
                     GL11.glRotatef(var3[2][0] * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
                  }

                  if (var3[2][1] != 0.0F) {
                     GL11.glRotatef(var3[2][1] * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
                  }

                  if (var3[2][2] != 0.0F) {
                     GL11.glRotatef(-var3[2][2] * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
                  }
               }

               GL11.glBegin(3);
               GL11.glVertex3d((double)0.0F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.0F, (double)-0.5F, (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glRotatef(var11 - var2.rotationYawHead, 0.0F, 1.0F, 0.0F);
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.0F, (double)var12 + 0.55, (double)0.0F);
               if (!var0 && var3[0][0] != 0.0F) {
                  GL11.glRotatef(var3[0][0] * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
               }

               GL11.glBegin(3);
               GL11.glVertex3d((double)0.0F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.0F, 0.3, (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPopMatrix();
               GL11.glRotatef(var2.isSneaking() ? 25.0F : 0.0F, 1.0F, 0.0F, 0.0F);
               GL11.glTranslated((double)0.0F, var2.isSneaking() ? -0.16175 : (double)0.0F, var2.isSneaking() ? -0.48025 : (double)0.0F);
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.0F, (double)var12, (double)0.0F);
               GL11.glBegin(3);
               GL11.glVertex3d((double)-0.125F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.125F, (double)0.0F, (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.0F, (double)var12, (double)0.0F);
               GL11.glBegin(3);
               GL11.glVertex3d((double)0.0F, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.0F, 0.55, (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               GL11.glTranslated((double)0.0F, (double)var12 + 0.55, (double)0.0F);
               GL11.glBegin(3);
               GL11.glVertex3d((double)-0.375F + (double)var13, (double)0.0F, (double)0.0F);
               GL11.glVertex3d((double)0.375F - (double)var13, (double)0.0F, (double)0.0F);
               GL11.glEnd();
               GL11.glPopMatrix();
               GL11.glPopMatrix();
            }
         }
      }
   }

   public static boolean lambda$onEvent$0(EntityPlayer var0) {
      return !mc.theWorld.loadedEntityList.contains(var0);
   }
}
