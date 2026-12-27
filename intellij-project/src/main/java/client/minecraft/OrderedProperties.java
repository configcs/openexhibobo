package client.minecraft;

import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Properties;
import java.util.Set;

public class OrderedProperties extends Properties {
   public final Set orderedKeys = new LinkedHashSet();

   public synchronized Object put(Object var1, Object var2) {
      this.orderedKeys.add(var1);
      return super.put(var1, var2);
   }

   public Set keySet() {
      Set var1 = super.keySet();
      this.orderedKeys.retainAll(var1);
      return Collections.unmodifiableSet(this.orderedKeys);
   }

   public synchronized Enumeration keys() {
      return Collections.enumeration(this.keySet());
   }
}
