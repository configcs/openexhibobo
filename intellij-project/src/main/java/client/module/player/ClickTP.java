package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.RenderUtil;
import exhibition.Client;
import exhibition.management.command.impl.Teleport;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockSign;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ClickTP extends Module {
   public boolean isTargetValid;
   public int teleportCooldown;
   public BlockPos blockPos;
   public static final String TELEPORT = "Teleport";
   public static final long TELEPORT_COOLDOWN = -7076009803285266430L;

   public ClickTP(ModuleInfo var1) {
      super(var1);
   }

   public MovingObjectPosition getMovingObjectPosition() {
      Vec3 var1 = mc.thePlayer.o(mc.timer.renderPartialTicks);
      Vec3 var2 = mc.thePlayer.getLook(mc.timer.renderPartialTicks);
      Vec3 var3 = var1.addVector(var2.xCoord * (double)250.0F, var2.yCoord * (double)250.0F, var2.zCoord * (double)250.0F);
      return mc.thePlayer.worldObj.rayTraceBlocks(var1, var3, false, true, true);
   }

   @EventSubscribe(
      x = {PlayerMotionEvent.class, Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      try {
         if (!mc.thePlayer.isSneaking() || mc.thePlayer.getHeldItem() != null && mc.thePlayer.getHeldItem().getItem() instanceof ItemFood || mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock) {
            return;
         }
      } catch (Exception var15) {
      }

      if (var1 instanceof PlayerMotionEvent var3) {
         if (var3.isPre()) {
            MovingObjectPosition var4 = this.getMovingObjectPosition();
            if (var4 != null && this.isTargetValid && Mouse.getEventButtonState() && Mouse.getEventButton() == 1 && this.teleportCooldown == 0 && mc.inGameHasFocus && var4.entityHit == null && !(getBlockForBlockPos(this.getMovingObjectPosition().getBlockPos()) instanceof BlockChest)) {
               if (!Teleport.teleportActive) {
                  this.blockPos = var4.getBlockPos();
                  double var5 = (double)(this.blockPos.getY() + 6) - mc.thePlayer.posY;
                  Client.commandManager.computeCommand("Teleport").execute(new String[]{String.valueOf(this.blockPos.getX()), String.valueOf(this.blockPos.getZ()), String.valueOf(var5)});
                  this.teleportCooldown = (int)TELEPORT_COOLDOWN;
               } else {
                  Teleport.cancelRequested = true;
               }
            }

            if (this.teleportCooldown > 0) {
               --this.teleportCooldown;
            }
         }
      }

      if (var1 instanceof Render3DEvent var16) {
         try {
            MovingObjectPosition var17 = this.getMovingObjectPosition();
            if (var17 != null) {
               int var18 = var17.getBlockPos().getX();
               int var6 = var17.getBlockPos().getY();
               int var7 = var17.getBlockPos().getZ();
               Block var8 = computeBlock(var18, var6, var7);
               Block var9 = computeBlock(var18, var6 + 1, var7);
               Block var10 = computeBlock(var18, var6 + 2, var7);
               boolean var11 = !(var8 instanceof BlockSign) && var8.getMaterial().isSolid();
               boolean var12 = !(var9 instanceof BlockSign) && var8.getMaterial().isSolid();
               boolean var13 = !(var10 instanceof BlockSign) && var8.getMaterial().isSolid();
               if (getBlockForBlockPos(var17.getBlockPos()).getMaterial() != Material.air && var11 && var12 && var13 && !(getBlockForBlockPos(var17.getBlockPos()) instanceof BlockChest)) {
                  this.isTargetValid = true;
                  GL11.glPushMatrix();
                  RenderUtil.begin3D();
                  mc.entityRenderer.setupCameraTransform(var16.partialTicks, 2);
                  GL11.glColor4d(0.6, (double)0.0F, (double)0.0F, (double)0.25F);
                  RenderUtil.drawFilledBox(new AxisAlignedBB((double)var18 - RenderManager.P, (double)var6 - RenderManager.g, (double)var7 - RenderManager.m, (double)var18 - RenderManager.P + (double)1.0F, (double)var6 + getBlockForBlockPos(var17.getBlockPos()).getBlockBoundsMaxY() - RenderManager.g, (double)var7 - RenderManager.m + (double)1.0F));
                  GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
                  RenderUtil.end3D();
                  GL11.glPopMatrix();
               } else {
                  this.isTargetValid = false;
               }
            }
         } catch (Exception var14) {
         }
      }

   }

   public static Block computeBlock(int var0, int var1, int var2) {
      return mc.theWorld.getBlockState(new BlockPos(var0, var1, var2)).getBlock();
   }

   public static Block getBlockForBlockPos(BlockPos var0) {
      return mc.theWorld.getBlockState(var0).getBlock();
   }
}
