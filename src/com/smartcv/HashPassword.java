package com.smartcv;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class HashPassword {
    //REFERENCE FOR AID [AUTHOR] - Alexander Obregon / [STATE] - ONLINE / [ACCESSED] - 26/03/2025 / [REFLINK] - (https://medium.com/@AlexanderObregon/what-is-sha-256-hashing-in-java-0d46dfb83888)
    public static class ShaPasswordHash extends HashPassword{
        //hashing our password allows some security although not preventive of rainbow table attacks it provides more security than having nothing
        //to ensure data protection laws it won't be encrypted
        public static String shaPasswdHash(String password) {
            try {
                //create message digest
                MessageDigest messagedigest = MessageDigest.getInstance("SHA-256");
                //create an array of bytes and get the bytes of our password
                byte[] encodedHash = messagedigest.digest(password.getBytes());
                // Convert byte array to a Hexadecimal String
                return Base64.getEncoder().encodeToString(encodedHash);
            } catch (NoSuchAlgorithmException e) {
                //throw an exception event
                throw new RuntimeException("The SHA-256 algorithm could not hash this password!", e);
            }
        }
    }
}
