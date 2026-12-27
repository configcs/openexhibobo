package net.minecraft.entity.monster;

import java.util.Random;
import net.minecraft.block.BlockSilverfish;
import net.minecraft.block.BlockSilverfish$EnumType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.world.World;

public class EntitySilverfish$AISummonSilverfish extends EntityAIBase {
   public EntitySilverfish silverfish;
   public int t;
   public static final String a = "mobGriefing";
   public static final long b = -8988741083030618092L;

   public EntitySilverfish$AISummonSilverfish(EntitySilverfish var1) {
      this.silverfish = var1;
   }

   public void C() {
      if (this.t == 0) {
         this.t = (int)b;
      }

   }

   public boolean shouldExecute() {
      return this.t > 0;
   }

   public void updateTask() {
      --this.t;
      if (this.t <= 0) {
         World var2 = this.silverfish.worldObj;
         Random var3 = this.silverfish.getRNG();
         BlockPos var4 = new BlockPos(this.silverfish);

         for(int var5 = 0; var5 <= 5 && var5 >= -5; var5 = var5 <= 0 ? 1 - var5 : 0 - var5) {
            for(int var6 = 0; var6 <= 10 && var6 >= -10; var6 = var6 <= 0 ? 1 - var6 : 0 - var6) {
               for(int var7 = 0; var7 <= 10 && var7 >= -10; var7 = var7 <= 0 ? 1 - var7 : 0 - var7) {
                  BlockPos var8 = var4.add(var6, var5, var7);
                  IBlockState var9 = var2.getBlockState(var8);
                  if (var9.getBlock() == Blocks.monster_egg) {
                     if (var2.getGameRules().getBoolean("mobGriefing")) {
                        var2.destroyBlock(var8, true);
                     } else {
                        var2.setBlockState(var8, ((BlockSilverfish$EnumType)var9.getValue(BlockSilverfish.VARIANT)).getModelBlock(), 3);
                     }

                     if (var3.nextBoolean()) {
                        return;
                     }
                  }
               }
            }
         }
      }

   }
}
