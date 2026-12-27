package client.misc;

public enum Direction8 {
   INSTANCE,
   UP_RIGHT,
   RIGHT,
   DOWN_RIGHT,
   DOWN,
   DOWN_LEFT,
   LEFT,
   UP_LEFT;

   public static final Direction8[] VALUES = values();
   public static final Direction8[] direction8Array = getDirection8Array();

   public static Direction8[] getDirection8Array() {
      return new Direction8[]{INSTANCE, UP_RIGHT, RIGHT, DOWN_RIGHT, DOWN, DOWN_LEFT, LEFT, UP_LEFT};
   }
}
