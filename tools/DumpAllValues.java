import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;

public class DumpAllValues {
    static String b64(String s){ return Base64.getEncoder().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8)); }
    public static void main(String[] args) throws Exception {
        File clientJar = new File(args[0]);
        File libsJar = new File(args[1]);
        List<String> names = Files.readAllLines(Paths.get(args[2]));
        PrintWriter out = new PrintWriter(new BufferedWriter(new FileWriter(args[3])));
        URLClassLoader cl = new URLClassLoader(new URL[]{clientJar.toURI().toURL(), libsJar.toURI().toURL()}, ClassLoader.getPlatformClassLoader());
        int ok=0, fail=0;
        for (String name : names) {
            name = name.trim(); if (name.isEmpty()) continue;
            try {
                Class<?> c = Class.forName(name, true, cl);
                out.println("CLASS\t"+name+"\tOK");
                for (Field f : c.getDeclaredFields()) {
                    if (!Modifier.isStatic(f.getModifiers())) continue;
                    String d = desc(f.getType());
                    if (d == null) {
                        try { f.setAccessible(true); Object ov = f.get(null); out.println("OTHER\t"+name+"\t"+f.getName()+"\t"+f.getType().getName()+"\t"+(ov==null?"N":"NONNULL")); } catch (Throwable t) {}
                        continue;
                    }
                    try {
                        f.setAccessible(true);
                        Object v = f.get(null);
                        String enc = encode(v, f.getType());
                        out.println("FIELD\t"+name+"\t"+f.getName()+"\t"+d+"\t"+enc);
                    } catch (Throwable t) { out.println("FIELDERR\t"+name+"\t"+f.getName()+"\t"+t); }
                }
                ok++;
            } catch (Throwable t) {
                out.println("CLASS\t"+name+"\tERR\t"+t.getClass().getName()+": "+String.valueOf(t.getMessage()).replace('\n',' ').replace('\t',' '));
                fail++;
            }
            out.flush();
        }
        out.println("DONE\t"+ok+"\t"+fail);
        out.close();
        System.out.println("DONE ok="+ok+" fail="+fail);
        Runtime.getRuntime().halt(0);
    }
    static String desc(Class<?> t){
        if(t==boolean.class) return "Z"; if(t==byte.class) return "B"; if(t==char.class) return "C"; if(t==short.class) return "S";
        if(t==int.class) return "I"; if(t==long.class) return "J"; if(t==float.class) return "F"; if(t==double.class) return "D";
        if(t==String.class) return "Ljava/lang/String;";
        if(t==String[].class) return "[Ljava/lang/String;";
        if(t==boolean[].class) return "[Z"; if(t==byte[].class) return "[B"; if(t==char[].class) return "[C"; if(t==short[].class) return "[S";
        if(t==int[].class) return "[I"; if(t==long[].class) return "[J"; if(t==float[].class) return "[F"; if(t==double[].class) return "[D";
        if(t==Integer[].class) return "[Ljava/lang/Integer;"; if(t==Long[].class) return "[Ljava/lang/Long;"; if(t==Boolean[].class) return "[Ljava/lang/Boolean;";
        return null;
    }
    static String encode(Object v, Class<?> t){
        if(v==null) return "N";
        if(v instanceof String) return "S:"+b64((String)v);
        if(t==boolean.class) return "Z:"+((Boolean)v);
        if(t==byte.class) return "B:"+((Byte)v);
        if(t==char.class) return "C:"+(int)((Character)v);
        if(t==short.class) return "S:"+((Short)v);
        if(t==int.class) return "I:"+((Integer)v);
        if(t==long.class) return "J:"+((Long)v);
        if(t==float.class) return "F:"+Float.floatToRawIntBits((Float)v);
        if(t==double.class) return "D:"+Double.doubleToRawLongBits((Double)v);
        if(t==String[].class){
            StringBuilder sb=new StringBuilder("A:");
            String[] a=(String[])v;
            for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]==null?"~":b64(a[i])); }
            return sb.toString();
        }
        if(t==boolean[].class){ boolean[] a=(boolean[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]?1:0);} return sb.toString(); }
        if(t==byte[].class){ byte[] a=(byte[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]);} return sb.toString(); }
        if(t==char[].class){ char[] a=(char[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append((int)a[i]);} return sb.toString(); }
        if(t==short[].class){ short[] a=(short[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]);} return sb.toString(); }
        if(t==int[].class){ int[] a=(int[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]);} return sb.toString(); }
        if(t==long[].class){ long[] a=(long[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]);} return sb.toString(); }
        if(t==float[].class){ float[] a=(float[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(Float.floatToRawIntBits(a[i]));} return sb.toString(); }
        if(t==double[].class){ double[] a=(double[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(Double.doubleToRawLongBits(a[i]));} return sb.toString(); }
        if(t==Integer[].class){ Integer[] a=(Integer[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]==null?"~":a[i]);} return sb.toString(); }
        if(t==Long[].class){ Long[] a=(Long[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]==null?"~":a[i]);} return sb.toString(); }
        if(t==Boolean[].class){ Boolean[] a=(Boolean[])v; StringBuilder sb=new StringBuilder("A:"); for(int i=0;i<a.length;i++){ if(i>0) sb.append(','); sb.append(a[i]==null?"~":(a[i]?1:0));} return sb.toString(); }
        return "N";
    }
}