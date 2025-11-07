package com.smallworlds.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

public class CompressionUtil
{


//    public static byte[] decompress(byte[] data)
//    {
//        return data;
//    }

    public static String compress(String param1)
{
//    var _loc2_ = Base64.getDecoder().decode(param1);
    byte[] b = param1.getBytes();
    //compress byte array
    byte[] compressed = compress(b);


    return new String(Base64.getEncoder().encode(compressed));
}

    public static String uncompress(String param1) throws IOException {
    var _loc2_ = Base64.getDecoder().decode(param1);

    return new String(decompress(_loc2_));
}

    public static byte[] decompress(byte[] data) throws IOException {
        try (InputStream ms = new ByteArrayInputStream(data);
             InflaterInputStream s = new InflaterInputStream(ms)) {
            return s.readAllBytes();
        }
    }
        public static byte[] compress(byte[] in)
    {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            DeflaterOutputStream defl = new DeflaterOutputStream(out);
            defl.write(in);
            defl.flush();
            defl.close();

            return out.toByteArray();
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(150);
            return null;
        }
    }


    public static Object uncompressObject(String rep) {
        try {
            return decompress(Base64.getDecoder().decode(rep));
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static String compressObject(Object gameRepresentation) {
        try {
            return Base64.getEncoder().encodeToString(compress(gameRepresentation.toString().getBytes()));
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
