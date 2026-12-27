package client.module;

public class Category {
   final int id;
   public static Category category = computeCategory(0);
   public static Category category_2 = computeCategory(1);
   public static Category category_3 = computeCategory(2);
   public static Category category_4 = computeCategory(3);
   public static Category category_5 = computeCategory(4);
   public static Category category_6 = computeCategory(5);
   public static Category category_7 = computeCategory(6);
   public static Category category_8 = computeCategory(7);

   public Category(int var1) {
      this.id = var1;
   }

   public int getId() {
      return this.id;
   }

   static Category computeCategory(int var0) {
      return new Category(var0);
   }
}
