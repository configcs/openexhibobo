package net.minecraft.world.border;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.world.ChunkCoordIntPair;

public class WorldBorder {
   public final List listeners = Lists.newArrayList();
   public double centerX = (double)0.0F;
   public double centerZ = (double)0.0F;
   public double startDiameter = (double)6.0E7F;
   public double endDiameter;
   public long endTime;
   public long startTime;
   public int worldSize;
   public double Z;
   public double a;
   public int C;
   public int P;

   public WorldBorder() {
      this.endDiameter = this.startDiameter;
      this.worldSize = 29999984;
      this.Z = 0.2;
      this.a = (double)5.0F;
      this.C = 15;
      this.P = 5;
   }

   public boolean contains(BlockPos var1) {
      return (double)(var1.getX() + 1) > this.v() && (double)var1.getX() < this.T() && (double)(var1.getZ() + 1) > this.y() && (double)var1.getZ() < this.U();
   }

   public boolean contains(ChunkCoordIntPair var1) {
      return (double)var1.getXEnd() > this.v() && (double)var1.getXStart() < this.T() && (double)var1.getZEnd() > this.y() && (double)var1.getZStart() < this.U();
   }

   public boolean contains(AxisAlignedBB var1) {
      return var1.maxX > this.v() && var1.minX < this.T() && var1.maxZ > this.y() && var1.minZ < this.U();
   }

   public double getClosestDistance(Entity var1) {
      return this.getClosestDistance(var1.posX, var1.posZ);
   }

   public double getClosestDistance(double var1, double var3) {
      double var6 = var3 - this.y();
      double var8 = this.U() - var3;
      double var10 = var1 - this.v();
      double var12 = this.T() - var1;
      double var14 = Math.min(var10, var12);
      var14 = Math.min(var14, var6);
      return Math.min(var14, var8);
   }

   public EnumBorderStatus getStatus() {
      return this.endDiameter < this.startDiameter ? EnumBorderStatus.SHRINKING : (this.endDiameter > this.startDiameter ? EnumBorderStatus.GROWING : EnumBorderStatus.STATIONARY);
   }

   public double v() {
      double var1 = this.getCenterX() - this.getDiameter() / (double)2.0F;
      if (var1 < (double)(-this.worldSize)) {
         var1 = (double)(-this.worldSize);
      }

      return var1;
   }

   public double y() {
      double var1 = this.getCenterZ() - this.getDiameter() / (double)2.0F;
      if (var1 < (double)(-this.worldSize)) {
         var1 = (double)(-this.worldSize);
      }

      return var1;
   }

   public double T() {
      double var1 = this.getCenterX() + this.getDiameter() / (double)2.0F;
      if (var1 > (double)this.worldSize) {
         var1 = (double)this.worldSize;
      }

      return var1;
   }

   public double U() {
      double var1 = this.getCenterZ() + this.getDiameter() / (double)2.0F;
      if (var1 > (double)this.worldSize) {
         var1 = (double)this.worldSize;
      }

      return var1;
   }

   public double getCenterX() {
      return this.centerX;
   }

   public double getCenterZ() {
      return this.centerZ;
   }

   public void setCenter(double var1, double var3) {
      this.centerX = var1;
      this.centerZ = var3;

      for(IBorderListener var7 : client.util.DecompilerRuntime.<IBorderListener>asIterable(this.getListeners())) {
         var7.onCenterChanged(this, var1, var3);
      }

   }

   public double getDiameter() {
      if (this.getStatus() != EnumBorderStatus.STATIONARY) {
         double var1 = (double)((float)(System.currentTimeMillis() - this.startTime) / (float)(this.endTime - this.startTime));
         if (var1 < (double)1.0F) {
            return this.startDiameter + (this.endDiameter - this.startDiameter) * var1;
         }

         this.setTransition(this.endDiameter);
      }

      return this.startDiameter;
   }

   public long getTimeUntilTarget() {
      return this.getStatus() != EnumBorderStatus.STATIONARY ? this.endTime - System.currentTimeMillis() : 0L;
   }

   public double getTargetSize() {
      return this.endDiameter;
   }

   public void setTransition(double var1) {
      this.startDiameter = var1;
      this.endDiameter = var1;
      this.endTime = System.currentTimeMillis();
      this.startTime = this.endTime;
      Iterator var4 = this.getListeners().iterator();
      if (var4.hasNext()) {
         IBorderListener var5 = (IBorderListener)var4.next();
         var5.onSizeChanged(this, var1);
      }

   }

   public void setTransition(double var1, double var3, long var5) {
      this.startDiameter = var1;
      this.endDiameter = var3;
      this.startTime = System.currentTimeMillis();
      this.endTime = this.startTime + var5;
      Iterator var8 = this.getListeners().iterator();
      if (var8.hasNext()) {
         IBorderListener var9 = (IBorderListener)var8.next();
         var9.onTransitionStarted(this, var1, var3, var5);
      }

   }

   public List getListeners() {
      return Lists.newArrayList(this.listeners);
   }

   public void addListener(IBorderListener var1) {
      this.listeners.add(var1);
   }

   public void setSize(int var1) {
      this.worldSize = var1;
   }

   public int getSize() {
      return this.worldSize;
   }

   public double O() {
      return this.a;
   }

   public void m(double var1) {
      this.a = var1;

      for(IBorderListener var5 : client.util.DecompilerRuntime.<IBorderListener>asIterable(this.getListeners())) {
         var5.D(this, var1);
      }

   }

   public double z() {
      return this.Z;
   }

   public void k(double var1) {
      this.Z = var1;
      Iterator var4 = this.getListeners().iterator();
      if (var4.hasNext()) {
         IBorderListener var5 = (IBorderListener)var4.next();
         var5.k(this, var1);
      }

   }

   public double getResizeSpeed() {
      return this.endTime == this.startTime ? (double)0.0F : Math.abs(this.startDiameter - this.endDiameter) / (double)(this.endTime - this.startTime);
   }

   public int C() {
      return this.C;
   }

   public void H(int var1) {
      this.C = var1;

      for(IBorderListener var4 : client.util.DecompilerRuntime.<IBorderListener>asIterable(this.getListeners())) {
         var4.r(this, var1);
      }

   }

   public int e() {
      return this.P;
   }

   public void G(int var1) {
      this.P = var1;

      for(IBorderListener var4 : client.util.DecompilerRuntime.<IBorderListener>asIterable(this.getListeners())) {
         var4.k(this, var1);
      }

   }
}
