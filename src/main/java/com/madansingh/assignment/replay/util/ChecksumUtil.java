package com.madansingh.assignment.replay.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ChecksumUtil {

    private static final ObjectMapper mapper = new ObjectMapper()
            .configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS,true);

    public static String canonicalJson(Object obj){
        try{
            Object canonical = canonicalizeRecursive(obj);
            return mapper.writeValueAsString(canonical);
        }
        catch (Exception e){
            throw new RuntimeException("Failed to canonicalize JSON",e);
        }
    }

    @SuppressWarnings("unchecked")
    private static Object canonicalizeRecursive(Object o){
        if(o==null)
            return null;

        if(o instanceof Map<?,?> m){
            TreeMap<String,Object> treeMap = new TreeMap<>();
            for(Map.Entry<?,?> entry:m.entrySet()){
                treeMap.put(String.valueOf(entry.getKey()),canonicalizeRecursive(entry.getValue()));
            }
            return treeMap;
        }
        if (o.getClass().isArray()) {
            int length = java.lang.reflect.Array.getLength(o);
            List<Object> list = new ArrayList<>(length);
            for (int i = 0; i < length; i++) {
                list.add(canonicalizeRecursive(java.lang.reflect.Array.get(o, i)));
            }
            return list;
        }
        if(o instanceof Iterable<?> iterable){
            return StreamSupport.stream(iterable.spliterator(), false)
                    .map(ChecksumUtil::canonicalizeRecursive)
                    .collect(Collectors.toList());
        }
        return o;
    }

    public static String sha256Hex(String input){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[]  sum = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb =  new StringBuilder();
            for(byte b:sum)
                sb.append(String.format("%02x",b));
            return sb.toString();
        }catch (Exception ex){
            throw new RuntimeException(ex);
        }
    }
}
