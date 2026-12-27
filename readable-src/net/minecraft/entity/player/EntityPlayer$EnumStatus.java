package net.minecraft.entity.player;

public enum EntityPlayer$EnumStatus {
   OK,
   NOT_POSSIBLE_HERE,
   NOT_POSSIBLE_NOW,
   TOO_FAR_AWAY,
   OTHER_PROBLEM,
   NOT_SAFE;

   public static final EntityPlayer$EnumStatus[] $VALUES = y();

   public static EntityPlayer$EnumStatus[] y() {
      return new EntityPlayer$EnumStatus[]{OK, NOT_POSSIBLE_HERE, NOT_POSSIBLE_NOW, TOO_FAR_AWAY, OTHER_PROBLEM, NOT_SAFE};
   }
}
