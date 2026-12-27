package client.util;

import client.minecraft.DynamicLights;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.chunk.CompiledChunk;
import net.minecraft.client.renderer.chunk.RenderChunk;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class EntityOcclusionTracker {
   public Entity entity = null;
   public double eyeHeight = (double)0.0F;
   public double lightX = (double)Integer.MIN_VALUE;
   public double lightY = (double)Integer.MIN_VALUE;
   public double lightZ = (double)Integer.MIN_VALUE;
   public int lightLevel = 0;
   public boolean inWater = false;
   public long lastUpdateTime = 0L;
   public Set chunkPositions = new HashSet();
   public final BlockPos$MutableBlockPos mutableBlockPos = new BlockPos$MutableBlockPos();
   public static final long UPDATE_INTERVAL_MS = 500L;

   public EntityOcclusionTracker(Entity var1) {
      this.entity = var1;
      this.eyeHeight = (double)var1.getEyeHeight();
   }

   public void processRenderGlobal(RenderGlobal var1) {
      if (Config.isDynamicLightsFast()) {
         long var2 = System.currentTimeMillis();
         if (var2 < this.lastUpdateTime + UPDATE_INTERVAL_MS) {
            return;
         }

         this.lastUpdateTime = var2;
      }

      double var38 = this.entity.posX - (double)0.5F;
      double var4 = this.entity.posY - (double)0.5F + this.eyeHeight;
      double var6 = this.entity.posZ - (double)0.5F;
      int var8 = DynamicLights.getIntForEntity(this.entity);
      double var9 = var38 - this.lightX;
      double var11 = var4 - this.lightY;
      double var13 = var6 - this.lightZ;
      double var15 = 0.1;
      if (Math.abs(var9) > var15 || Math.abs(var11) > var15 || Math.abs(var13) > var15 || this.lightLevel != var8) {
         this.lightX = var38;
         this.lightY = var4;
         this.lightZ = var6;
         this.lightLevel = var8;
         this.inWater = false;
         WorldClient var17 = var1.getWorldClient();
         if (var17 != null) {
            this.mutableBlockPos.set(net.minecraft.util.MathHelper.floorDouble(var38), net.minecraft.util.MathHelper.floorDouble(var4), net.minecraft.util.MathHelper.floorDouble(var6));
            IBlockState var18 = ((World)var17).getBlockState(this.mutableBlockPos);
            Block var19 = var18.getBlock();
            this.inWater = var19 == Blocks.water;
         }

         HashSet var39 = new HashSet();
         if (var8 > 0) {
            EnumFacing var40 = (net.minecraft.util.MathHelper.floorDouble(var38) & 15) >= 8 ? EnumFacing.EAST : EnumFacing.WEST;
            EnumFacing var20 = (net.minecraft.util.MathHelper.floorDouble(var4) & 15) >= 8 ? EnumFacing.UP : EnumFacing.DOWN;
            EnumFacing var21 = (net.minecraft.util.MathHelper.floorDouble(var6) & 15) >= 8 ? EnumFacing.SOUTH : EnumFacing.NORTH;
            BlockPos var22 = new BlockPos(var38, var4, var6);
            RenderChunk var23 = var1.getRenderChunk(var22);
            BlockPos var24 = this.computeBlockPos(var23, var22, var40);
            RenderChunk var25 = var1.getRenderChunk(var24);
            BlockPos var26 = this.computeBlockPos(var23, var22, var21);
            RenderChunk var27 = var1.getRenderChunk(var26);
            BlockPos var28 = this.computeBlockPos(var25, var24, var21);
            RenderChunk var29 = var1.getRenderChunk(var28);
            BlockPos var30 = this.computeBlockPos(var23, var22, var20);
            RenderChunk var31 = var1.getRenderChunk(var30);
            BlockPos var32 = this.computeBlockPos(var31, var30, var40);
            RenderChunk var33 = var1.getRenderChunk(var32);
            BlockPos var34 = this.computeBlockPos(var31, var30, var21);
            RenderChunk var35 = var1.getRenderChunk(var34);
            BlockPos var36 = this.computeBlockPos(var33, var32, var21);
            RenderChunk var37 = var1.getRenderChunk(var36);
            this.refreshChunk(var23, this.chunkPositions, var39);
            this.refreshChunk(var25, this.chunkPositions, var39);
            this.refreshChunk(var27, this.chunkPositions, var39);
            this.refreshChunk(var29, this.chunkPositions, var39);
            this.refreshChunk(var31, this.chunkPositions, var39);
            this.refreshChunk(var33, this.chunkPositions, var39);
            this.refreshChunk(var35, this.chunkPositions, var39);
            this.refreshChunk(var37, this.chunkPositions, var39);
         }

         this.processRenderGlobal_2(var1);
         this.chunkPositions = var39;
      }

   }

   public BlockPos computeBlockPos(RenderChunk var1, BlockPos var2, EnumFacing var3) {
      return var1 != null ? var1.getBlockPosOffset16(var3) : var2.offset(var3, 16);
   }

   public void refreshChunk(RenderChunk var1, Set var2, Set var3) {
      if (var1 != null) {
         CompiledChunk var4 = var1.getCompiledChunk();
         if (var4 != null && !var4.isEmpty()) {
            var1.s(true);
         }

         BlockPos var5 = var1.getPosition();
         if (var2 != null) {
            var2.remove(var5);
         }

         if (var3 != null) {
            var3.add(var5);
         }
      }

   }

   public void processRenderGlobal_2(RenderGlobal var1) {
      Iterator var3 = this.chunkPositions.iterator();
      if (var3.hasNext()) {
         BlockPos var4 = (BlockPos)var3.next();
         RenderChunk var5 = var1.getRenderChunk(var4);
         this.refreshChunk(var5, (Set)null, (Set)null);
      }

   }

   public Entity getEntity() {
      return this.entity;
   }

   public double getVal_2() {
      return this.lightX;
   }

   public double getVal_3() {
      return this.lightY;
   }

   public double getVal_4() {
      return this.lightZ;
   }

   public int getLightLevel() {
      return this.lightLevel;
   }

   public boolean isInWater() {
      return this.inWater;
   }

   public double getVal() {
      return this.eyeHeight;
   }

   public String toString() {
      String var10000 = String.valueOf(this.entity);
      double var1 = this.eyeHeight;
      String var3 = var10000;
      return "Entity: " + var3 + ", offsetY: " + var1;
   }
}
