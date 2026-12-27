package client.misc;

public enum HitResultType {
   VALID_HIT,
   BLOCK_INTERACTION,
   MISSED_SWING;

   public static final HitResultType[] hitResultTypeArray = getHitResultTypeArray();

   public static HitResultType[] getHitResultTypeArray() {
      return new HitResultType[]{VALID_HIT, BLOCK_INTERACTION, MISSED_SWING};
   }
}
