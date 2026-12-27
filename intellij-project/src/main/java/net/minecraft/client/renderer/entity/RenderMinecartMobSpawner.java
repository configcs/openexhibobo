package net.minecraft.client.renderer.entity;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.tileentity.TileEntityMobSpawnerRenderer;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.init.Blocks;

public class RenderMinecartMobSpawner extends RenderMinecart {
   public RenderMinecartMobSpawner(RenderManager var1) {
      super(var1);
   }

   public void g(EntityMinecartMobSpawner var1, float var2, IBlockState var3) {
      super.g(var1, var2, var3);
      if (var3.getBlock() == Blocks.mob_spawner) {
         TileEntityMobSpawnerRenderer.renderMob(var1.H(), var1.posX, var1.posY, var1.posZ, var2);
      }

   }

   public void g(EntityMinecart var1, float var2, IBlockState var3) {
      this.g((EntityMinecartMobSpawner)var1, var2, var3);
   }
}
