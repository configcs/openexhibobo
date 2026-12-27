package client.misc;

public final class InventoryItemScores {
   public int bestSwordSlot = -1;
   public double swordScore;
   public final int[] valueArray = new int[]{-1, -1, -1, -1};
   public final double[] valArray = new double[]{(double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F};
   public int bestPickaxeSlot = -1;
   public float pickaxeScore = 1.0F;
   public int bestSpadeSlot = -1;
   public float spadeScore = 1.0F;
   public int bestAxeSlot = -1;
   public float axeScore = 1.0F;

   public InventoryItemScores() {
   }
}
