package net.minecraft.client.renderer;

import net.minecraft.util.EnumFacing;

public enum EnumFaceDirection {
   DOWN(
      new EnumFaceDirection$VertexInformation[]{
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         )
      }
   ),
   UP(
      new EnumFaceDirection$VertexInformation[]{
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         )
      }
   ),
   NORTH(
      new EnumFaceDirection$VertexInformation[]{
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         )
      }
   ),
   SOUTH(
      new EnumFaceDirection$VertexInformation[]{
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         )
      }
   ),
   WEST(
      new EnumFaceDirection$VertexInformation[]{
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.WEST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         )
      }
   ),
   EAST(
      new EnumFaceDirection$VertexInformation[]{
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.SOUTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.DOWN_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         ),
         new EnumFaceDirection$VertexInformation(
            EnumFaceDirection$Constants.EAST_INDEX, EnumFaceDirection$Constants.UP_INDEX, EnumFaceDirection$Constants.NORTH_INDEX
         )
      }
   );

   public static final EnumFaceDirection[] facings = new EnumFaceDirection[6];
   public final EnumFaceDirection$VertexInformation[] vertexInfos;
   public static final EnumFaceDirection[] l = t();

   public static EnumFaceDirection getFacing(EnumFacing var0) {
      return facings[var0.getIndex()];
   }

   EnumFaceDirection(EnumFaceDirection$VertexInformation[] arg2) {
      this.vertexInfos = arg2;
   }

   public EnumFaceDirection$VertexInformation getVertexInformation(int var1) {
      return this.vertexInfos[var1];
   }

   public static EnumFaceDirection[] t() {
      return new EnumFaceDirection[]{DOWN, UP, NORTH, SOUTH, WEST, EAST};
   }

   static {
      facings[EnumFaceDirection$Constants.DOWN_INDEX] = DOWN;
      facings[EnumFaceDirection$Constants.UP_INDEX] = UP;
      facings[EnumFaceDirection$Constants.NORTH_INDEX] = NORTH;
      facings[EnumFaceDirection$Constants.SOUTH_INDEX] = SOUTH;
      facings[EnumFaceDirection$Constants.WEST_INDEX] = WEST;
      facings[EnumFaceDirection$Constants.EAST_INDEX] = EAST;
   }
}
