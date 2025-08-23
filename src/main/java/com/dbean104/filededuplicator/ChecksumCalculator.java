package com.dbean104.filededuplicator;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ChecksumCalculator {

    private final MessageDigest messageDigest;

    public ChecksumCalculator() {
        this.messageDigest = initialiseMessageDigest();
    }

    public String checksum(byte[] data) {
        final byte[] hash = messageDigest.digest(data);
        return new BigInteger(1, hash).toString(16);
    }

    private MessageDigest initialiseMessageDigest() {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException nsae) {
            throw new IllegalStateException(nsae);
        }
    }
}
