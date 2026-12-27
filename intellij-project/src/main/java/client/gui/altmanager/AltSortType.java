package client.gui.altmanager;

public enum AltSortType {
   Chronological("Chronological"),
   Name("Name"),
   Status("Status"),
   TheAltening("TheAltening");

   public final String displayName;
   public static final AltSortType[] altSortTypeArray = getAltSortTypeArray();

   AltSortType(String arg2) {
      this.displayName = arg2;
   }

   @Override
   public String toString() {
      return this.displayName;
   }

   public static AltSortType[] getAltSortTypeArray() {
      return new AltSortType[]{Chronological, Name, Status, TheAltening};
   }
}
