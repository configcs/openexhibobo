package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.BlockPos;

public interface IBlockState {
   Collection getPropertyNames();

   Comparable getValue(IProperty var1);

   IBlockState withProperty(IProperty var1, Comparable var2);

   IBlockState cycleProperty(IProperty var1);

   ImmutableMap getProperties();

   Block getBlock();

   default Material O() {
      return this.getBlock().getMaterial();
   }

   default float F(EntityPlayerSP var1, WorldClient var2, BlockPos var3) {
      return this.getBlock().G(var1, var2, var3);
   }
}
