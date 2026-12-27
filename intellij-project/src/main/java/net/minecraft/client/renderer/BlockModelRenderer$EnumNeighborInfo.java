package net.minecraft.client.renderer;

import net.minecraft.util.EnumFacing;

public enum BlockModelRenderer$EnumNeighborInfo {
   DOWN(
      new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST, EnumFacing.NORTH, EnumFacing.SOUTH},
      0.5F,
      false,
      new BlockModelRenderer$Orientation[0],
      new BlockModelRenderer$Orientation[0],
      new BlockModelRenderer$Orientation[0],
      new BlockModelRenderer$Orientation[0]
   ),
   UP(
      new EnumFacing[]{EnumFacing.EAST, EnumFacing.WEST, EnumFacing.NORTH, EnumFacing.SOUTH},
      1.0F,
      false,
      new BlockModelRenderer$Orientation[0],
      new BlockModelRenderer$Orientation[0],
      new BlockModelRenderer$Orientation[0],
      new BlockModelRenderer$Orientation[0]
   ),
   NORTH(
      new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN, EnumFacing.EAST, EnumFacing.WEST},
      0.8F,
      true,
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_WEST,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.WEST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.WEST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_WEST
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_EAST,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.EAST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.EAST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_EAST
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_EAST,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.EAST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.EAST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_EAST
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_WEST,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.WEST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.WEST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_WEST
      }
   ),
   SOUTH(
      new EnumFacing[]{EnumFacing.WEST, EnumFacing.EAST, EnumFacing.DOWN, EnumFacing.UP},
      0.8F,
      true,
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_WEST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_WEST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.WEST,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.WEST
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_WEST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_WEST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.WEST,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.WEST
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_EAST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_EAST,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.EAST,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.EAST
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_EAST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_EAST,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.EAST,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.EAST
      }
   ),
   WEST(
      new EnumFacing[]{EnumFacing.UP, EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH},
      0.6F,
      true,
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.SOUTH,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.SOUTH
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.NORTH,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.NORTH
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.NORTH,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.NORTH
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.SOUTH,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.SOUTH
      }
   ),
   EAST(
      new EnumFacing[]{EnumFacing.DOWN, EnumFacing.UP, EnumFacing.NORTH, EnumFacing.SOUTH},
      0.6F,
      true,
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.SOUTH,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.SOUTH
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.NORTH,
         BlockModelRenderer$Orientation.FLIP_DOWN,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.DOWN,
         BlockModelRenderer$Orientation.NORTH
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.NORTH,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_NORTH,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.NORTH
      },
      new BlockModelRenderer$Orientation[]{
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.SOUTH,
         BlockModelRenderer$Orientation.FLIP_UP,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.FLIP_SOUTH,
         BlockModelRenderer$Orientation.UP,
         BlockModelRenderer$Orientation.SOUTH
      }
   );

   public final EnumFacing[] j;
   public final float V;
   public final boolean Q;
   public final BlockModelRenderer$Orientation[] r;
   public final BlockModelRenderer$Orientation[] T;
   public final BlockModelRenderer$Orientation[] L;
   public final BlockModelRenderer$Orientation[] y;
   public static final BlockModelRenderer$EnumNeighborInfo[] VALUES = new BlockModelRenderer$EnumNeighborInfo[6];
   public static final BlockModelRenderer$EnumNeighborInfo[] k = n();

   BlockModelRenderer$EnumNeighborInfo(
      EnumFacing[] arg2,
      float arg3,
      boolean arg4,
      BlockModelRenderer$Orientation[] arg5,
      BlockModelRenderer$Orientation[] arg6,
      BlockModelRenderer$Orientation[] arg7,
      BlockModelRenderer$Orientation[] arg8
   ) {
      this.j = arg2;
      this.V = arg3;
      this.Q = arg4;
      this.r = arg5;
      this.T = arg6;
      this.L = arg7;
      this.y = arg8;
   }

   public static BlockModelRenderer$EnumNeighborInfo getNeighbourInfo(EnumFacing var0) {
      return VALUES[var0.getIndex()];
   }

   public static BlockModelRenderer$EnumNeighborInfo[] n() {
      return new BlockModelRenderer$EnumNeighborInfo[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
   }

   static {
      VALUES[EnumFacing.DOWN.getIndex()] = DOWN;
      VALUES[EnumFacing.UP.getIndex()] = UP;
      VALUES[EnumFacing.NORTH.getIndex()] = NORTH;
      VALUES[EnumFacing.SOUTH.getIndex()] = SOUTH;
      VALUES[EnumFacing.WEST.getIndex()] = WEST;
      VALUES[EnumFacing.EAST.getIndex()] = EAST;
   }
}
