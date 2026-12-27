package client.network;

public enum PlayerCommandAction {
   PRESS_SHIFT_KEY,
   RELEASE_SHIFT_KEY,
   STOP_SLEEPING,
   START_SPRINTING,
   STOP_SPRINTING,
   START_RIDING_JUMP,
   STOP_RIDING_JUMP,
   OPEN_INVENTORY,
   START_FALL_FLYING;

   public static final PlayerCommandAction[] playerCommandActionArray = getPlayerCommandActionArray();

   public static PlayerCommandAction[] getPlayerCommandActionArray() {
      return new PlayerCommandAction[]{
         PRESS_SHIFT_KEY,
         RELEASE_SHIFT_KEY,
         STOP_SLEEPING,
         START_SPRINTING,
         STOP_SPRINTING,
         START_RIDING_JUMP,
         STOP_RIDING_JUMP,
         OPEN_INVENTORY,
         START_FALL_FLYING
      };
   }
}
