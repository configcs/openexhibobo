package net.minecraft.nbt;

import com.google.common.collect.Lists;
import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NBTTagList extends NBTBase {
   public static final Logger LOGGER = LogManager.getLogger();
   public List tagList = Lists.newArrayList();
   public byte tagType = 0;

   void write(DataOutput var1) throws IOException {
      if (!this.tagList.isEmpty()) {
         this.tagType = ((NBTBase)this.tagList.get(0)).getId();
      } else {
         this.tagType = 0;
      }

      var1.writeByte(this.tagType);
      var1.writeInt(this.tagList.size());

      for(int var3 = 0; var3 < this.tagList.size(); ++var3) {
         ((NBTBase)this.tagList.get(var3)).write(var1);
      }

   }

   void read(DataInput var1, int var2, NBTSizeTracker var3) throws IOException {
      var3.read(296L);
      if (var2 > 512) {
         throw new RuntimeException("Tried to read NBT tag with too high complexity, depth > 512");
      } else {
         this.tagType = var1.readByte();
         int var5 = var1.readInt();
         if (this.tagType == 0 && var5 > 0) {
            throw new RuntimeException("Missing type on ListTag");
         } else {
            var3.read(32L * (long)var5);
            this.tagList = Lists.newArrayListWithCapacity(var5);
            int var6 = 0;
            if (var6 < var5) {
               NBTBase var7 = NBTBase.createNewByType(this.tagType);
               var7.read(var1, var2 + 1, var3);
               this.tagList.add(var7);
               ++var6;
            }

         }
      }
   }

   public byte getId() {
      return 9;
   }

   public String toString() {
      StringBuilder var2 = new StringBuilder("[");
      int var3 = 0;
      if (var3 < this.tagList.size()) {
         if (var3 != 0) {
            var2.append(',');
         }

         var2.append(var3).append(':').append(this.tagList.get(var3));
         ++var3;
      }

      return var2.append(']').toString();
   }

   public void appendTag(NBTBase var1) {
      if (var1.getId() == 0) {
         LOGGER.warn("Invalid TagEnd added to ListTag");
      } else {
         if (this.tagType == 0) {
            this.tagType = var1.getId();
         } else if (this.tagType != var1.getId()) {
            LOGGER.warn("Adding mismatching tag types to tag list");
            return;
         }

         this.tagList.add(var1);
      }

   }

   public void set(int var1, NBTBase var2) {
      if (var2.getId() == 0) {
         LOGGER.warn("Invalid TagEnd added to ListTag");
      } else if (var1 >= 0 && var1 < this.tagList.size()) {
         if (this.tagType == 0) {
            this.tagType = var2.getId();
         } else if (this.tagType != var2.getId()) {
            LOGGER.warn("Adding mismatching tag types to tag list");
            return;
         }

         this.tagList.set(var1, var2);
      } else {
         LOGGER.warn("index out of bounds to set tag in tag list");
      }

   }

   public NBTBase removeTag(int var1) {
      return (NBTBase)this.tagList.remove(var1);
   }

   public boolean hasNoTags() {
      return this.tagList.isEmpty();
   }

   public NBTTagCompound getCompoundTagAt(int var1) {
      if (var1 >= 0 && var1 < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(var1);
         return var2.getId() == 10 ? (NBTTagCompound)var2 : new NBTTagCompound();
      } else {
         return new NBTTagCompound();
      }
   }

   public int[] getIntArrayAt(int var1) {
      if (var1 >= 0 && var1 < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(var1);
         return var2.getId() == 11 ? ((NBTTagIntArray)var2).getIntArray() : new int[0];
      } else {
         return new int[0];
      }
   }

   public double getDoubleAt(int var1) {
      if (var1 >= 0 && var1 < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(var1);
         return var2.getId() == 6 ? ((NBTTagDouble)var2).getDouble() : (double)0.0F;
      } else {
         return (double)0.0F;
      }
   }

   public float getFloatAt(int var1) {
      if (var1 >= 0 && var1 < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(var1);
         return var2.getId() == 5 ? ((NBTTagFloat)var2).getFloat() : 0.0F;
      } else {
         return 0.0F;
      }
   }

   public String getStringTagAt(int var1) {
      if (var1 >= 0 && var1 < this.tagList.size()) {
         NBTBase var2 = (NBTBase)this.tagList.get(var1);
         return var2.getId() == 8 ? var2.getString() : var2.toString();
      } else {
         return "";
      }
   }

   public NBTBase get(int var1) {
      return (NBTBase)(var1 >= 0 && var1 < this.tagList.size() ? (NBTBase)this.tagList.get(var1) : new NBTTagEnd());
   }

   public int tagCount() {
      return this.tagList.size();
   }

   public NBTBase copy() {
      NBTTagList var2 = new NBTTagList();
      var2.tagType = this.tagType;
      Iterator var3 = this.tagList.iterator();
      if (var3.hasNext()) {
         NBTBase var4 = (NBTBase)var3.next();
         NBTBase var5 = var4.copy();
         var2.tagList.add(var5);
      }

      return var2;
   }

   public boolean equals(Object var1) {
      if (super.equals(var1)) {
         NBTTagList var2 = (NBTTagList)var1;
         if (this.tagType == var2.tagType) {
            return this.tagList.equals(var2.tagList);
         }
      }

      return false;
   }

   public int hashCode() {
      return super.hashCode() ^ this.tagList.hashCode();
   }

   public int getTagType() {
      return this.tagType;
   }
}
