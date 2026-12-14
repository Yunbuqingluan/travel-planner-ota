package edu.travel.platform.util;
import java.lang.reflect.*;
import java.text.SimpleDateFormat;
import java.util.*;
public final class JsonUtil {
    private JsonUtil() {}
    public static String toJson(Object o) {
        if (o == null) return "null";
        StringBuilder sb = new StringBuilder();
        write(o, sb);
        return sb.toString();
    }
    public static String toJson(String code, Object data, String message) {
        Map<String,Object> m = new LinkedHashMap<>();
        m.put("code", code);
        m.put("message", message);
        m.put("data", data);
        return toJson(m);
    }
    private static void write(Object o, StringBuilder sb) {
        if (o == null) { sb.append("null"); return; }
        Class<?> c = o.getClass();
        if (o instanceof String || o instanceof Character || c.isEnum()) { str(String.valueOf(o), sb); return; }
        if (o instanceof Number || o instanceof Boolean) { sb.append(o); return; }
        if (o instanceof java.util.Date) {
            str(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((java.util.Date)o), sb); return;
        }
        if (o instanceof Collection<?>) {
            sb.append('['); boolean first = true;
            for (Object e : (Collection<?>)o) { if(!first) sb.append(','); first=false; write(e, sb); }
            sb.append(']'); return;
        }
        if (o instanceof Map<?,?>) {
            sb.append('{'); boolean first = true;
            for (Map.Entry<?,?> e : ((Map<?,?>)o).entrySet()) {
                if(!first) sb.append(','); first=false;
                str(String.valueOf(e.getKey()), sb); sb.append(':'); write(e.getValue(), sb);
            }
            sb.append('}'); return;
        }
        if (c.isArray()) {
            sb.append('['); int n = Array.getLength(o);
            for (int i=0;i<n;i++){ if(i>0) sb.append(','); write(Array.get(o,i), sb); }
            sb.append(']'); return;
        }
        sb.append('{'); boolean first = true;
        for (Field f : c.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            f.setAccessible(true);
            try {
                if(!first) sb.append(','); first=false;
                str(f.getName(), sb); sb.append(':'); write(f.get(o), sb);
            } catch (IllegalAccessException ignored) {}
        }
        sb.append('}');
    }
    private static void str(String s, StringBuilder sb) {
        sb.append('"');
        for (int i=0;i<s.length();i++){
            char ch=s.charAt(i);
            if(ch=='"') sb.append("\\\"");
            else if(ch=='\\') sb.append("\\\\");
            else if(ch=='\n') sb.append("\\n");
            else if(ch=='\r') sb.append("\\r");
            else if(ch<0x20) sb.append(String.format("\\u%04x",(int)ch));
            else sb.append(ch);
        }
        sb.append('"');
    }
    @SuppressWarnings("unchecked")
    public static Map<String,Object> parseObject(String s) {
        Map<String,Object> m = new HashMap<>();
        if (s == null || s.trim().isEmpty()) return m;
        s = s.trim();
        if (s.startsWith("{")) s = s.substring(1, s.length()-1);
        for (String part : splitTop(s)) {
            int i = part.indexOf(':');
            if (i < 0) continue;
            String k = part.substring(0,i).trim().replace("\"","");
            String v = part.substring(i+1).trim();
            m.put(k, parseValue(v));
        }
        return m;
    }
    private static Object parseValue(String v) {
        if (v.equals("true") || v.equals("false")) return Boolean.valueOf(v);
        if (v.matches("-?\\d+")) return Long.parseLong(v);
        if (v.matches("-?\\d+\\.\\d+")) return Double.parseDouble(v);
        return unescape(v.replace("\"",""));
    }
    /** 解码 JSON 字符串里的 Unicode 转义（跨站调用方可能采用 ASCII 转义） */
    private static String unescape(String s) {
        if (s == null || s.indexOf("\\u") < 0) return s;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            if (i + 5 < s.length() && s.charAt(i) == '\\' && s.charAt(i + 1) == 'u') {
                try {
                    sb.append((char) Integer.parseInt(s.substring(i + 2, i + 6), 16));
                    i += 5; continue;
                } catch (Exception ignored) {}
            }
            sb.append(s.charAt(i));
        }
        return sb.toString();
    }
    private static List<String> splitTop(String s) {
        List<String> out = new ArrayList<>(); int depth=0; boolean q=false; StringBuilder sb=new StringBuilder();
        for(char c: s.toCharArray()){
            if(c=='"') q=!q;
            if(!q){ if(c=='{'||c=='[') depth++; else if(c=='}'||c==']') depth--; }
            if(c==',' && depth==0 && !q){ out.add(sb.toString()); sb=new StringBuilder(); }
            else sb.append(c);
        }
        if(sb.length()>0) out.add(sb.toString());
        return out;
    }
}
