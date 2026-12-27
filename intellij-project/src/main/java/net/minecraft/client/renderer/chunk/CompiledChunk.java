package net.minecraft.client.renderer.chunk;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import net.minecraft.client.renderer.WorldRenderer$State;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;

public class CompiledChunk {
   public static final CompiledChunk DUMMY = new CompiledChunk$1();
   public final boolean[] layersUsed;
   public final boolean[] layersStarted;
   public boolean empty;
   public final List tileEntities;
   public SetVisibility setVisibility;
   public WorldRenderer$State state;
   public BitSet[] s;

   public CompiledChunk() {
      this.layersUsed = new boolean[RenderChunk.u.length];
      this.layersStarted = new boolean[RenderChunk.u.length];
      this.empty = true;
      this.tileEntities = Lists.newArrayList();
      this.setVisibility = new SetVisibility();
      this.s = new BitSet[RenderChunk.u.length];
   }

   public boolean isEmpty() {
      return this.empty;
   }

   public void setLayerUsed(EnumWorldBlockLayer var1) {
      this.empty = false;
      this.layersUsed[var1.ordinal()] = true;
   }

   public boolean isLayerEmpty(EnumWorldBlockLayer var1) {
      return !this.layersUsed[var1.ordinal()];
   }

   public void setLayerStarted(EnumWorldBlockLayer var1) {
      this.layersStarted[var1.ordinal()] = true;
   }

   public boolean isLayerStarted(EnumWorldBlockLayer var1) {
      return this.layersStarted[var1.ordinal()];
   }

   public List getTileEntities() {
      return this.tileEntities;
   }

   public void addTileEntity(TileEntity var1) {
      this.tileEntities.add(var1);
   }

   public boolean isVisible(EnumFacing var1, EnumFacing var2) {
      return this.setVisibility.isVisible(var1, var2);
   }

   public void setVisibility(SetVisibility var1) {
      this.setVisibility = var1;
   }

   public WorldRenderer$State getState() {
      return this.state;
   }

   public void setState(WorldRenderer$State var1) {
      this.state = var1;
   }

   public BitSet F(EnumWorldBlockLayer var1) {
      return this.s[var1.ordinal()];
   }

   public void X(EnumWorldBlockLayer var1, BitSet var2) {
      this.s[var1.ordinal()] = var2;
   }
}
