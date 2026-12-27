package client.event;

import client.module.Category;

public interface EventListener {
   default Category getCategory() {
      return Category.category_4;
   }

   default int getPriority() {
      return this.getCategory().getId();
   }

   String getMain();

   void onEvent(Event var1);
}
