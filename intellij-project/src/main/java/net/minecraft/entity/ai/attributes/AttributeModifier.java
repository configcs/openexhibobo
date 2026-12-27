package net.minecraft.entity.ai.attributes;

import io.netty.util.internal.ThreadLocalRandom;
import java.util.UUID;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.Validate;

public class AttributeModifier {
   public final double amount;
   public final int operation;
   public final String name;
   public final UUID id;
   public boolean isSaved;
   public static final long b = 2L;

   public AttributeModifier(String var1, double var2, int var4) {
      this(MathHelper.getRandomUuid(ThreadLocalRandom.current()), var1, var2, var4);
   }

   public AttributeModifier(UUID var1, String var2, double var3, int var5) {
      this.isSaved = true;
      this.id = var1;
      this.name = var2;
      this.amount = var3;
      this.operation = var5;
      Validate.notEmpty(var2, "Modifier name cannot be empty", new Object[0]);
      Validate.inclusiveBetween(0L, b, (long)var5, "Invalid operation");
   }

   public UUID getID() {
      return this.id;
   }

   public String getName() {
      return this.name;
   }

   public int getOperation() {
      return this.operation;
   }

   public double getAmount() {
      return this.amount;
   }

   public boolean isSaved() {
      return this.isSaved;
   }

   public AttributeModifier setSaved(boolean var1) {
      this.isSaved = var1;
      return this;
   }

   public boolean equals(Object var1) {
      if (this == var1) {
         return true;
      } else if (var1 != null && this.getClass() == var1.getClass()) {
         AttributeModifier var2 = (AttributeModifier)var1;
         if (this.id != null) {
            if (!this.id.equals(var2.id)) {
               return false;
            }
         } else if (var2.id != null) {
            return false;
         }

         return true;
      } else {
         return false;
      }
   }

   public int hashCode() {
      return this.id != null ? this.id.hashCode() : 0;
   }

   public String toString() {
      double var10000 = this.amount;
      int var10001 = this.operation;
      String var10002 = this.name;
      String var10003 = String.valueOf(this.id);
      boolean var1 = this.isSaved;
      String var2 = var10003;
      String var3 = var10002;
      int var4 = var10001;
      double var5 = var10000;
      return "AttributeModifier{amount=" + var5 + ", operation=" + var4 + ", name='" + var3 + "', id=" + var2 + ", serialize=" + var1 + "}";
   }
}
