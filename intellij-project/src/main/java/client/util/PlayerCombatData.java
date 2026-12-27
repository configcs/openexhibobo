package client.util;

public class PlayerCombatData {
   public boolean wasDamaged;
   public int serverHurtTick = -1;
   public int lastAttackTick = -1;
   public int lastHitTick = -1;
   public int hitWindowEndTick = -1;
   public int previousHurtTime;
   public int windowStartTick = -1;
   public int lastWindowMask;

   public PlayerCombatData() {
   }
}
