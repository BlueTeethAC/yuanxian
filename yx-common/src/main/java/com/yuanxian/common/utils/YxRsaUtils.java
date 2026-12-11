package com.yuanxian.common.utils;

import java.util.Base64;
import javax.crypto.Cipher;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/**
 * RSA 加解密工具（登录密码传输加密）
 *
 * @author yuanxian
 */
public class YxRsaUtils
{
    /** 内置私钥（服务端解密用，勿外泄） */
    public static String privateKey = "MIICdgIBADANBgkqhkiG9w0BAQEFAASCAmAwggJcAgEAAoGBAJBhdukzPwLECbKFByYuRg17YR/j01oTaxbru/73MMbAOgPd0OaqvvQ+psWOBeFXoW4zXIuDSXNN1Xjll7arjZH7n9TCLYzvxxcvZ5//C6Qxz0shG5lgVYn8E+oTYE3xJSezv8HVPQEx7qtbVjHOwJcS4EaI0es1ToCO56eSl7djAgMBAAECgYAuufxb+KPZ50wkJH1t0+gEEPwb8AXEzygHYP+Uwrdce3XLLoyfOn9WWLhsk0w/47ZxDdpTpIeu82+1EskI63iDV6KduW2w7PsMRxfW7xOoY7o+hyY64Qcoh29uSC59Wa00lKgrcBbUQgs0dSA1j3qpiLDgwaF83/oucdQI077jQQJBAPoKSMILVFIf5fSQwqoBm3cMNq7aT5HObHHwPALOGMbo6oiC1p2tbq7ExXaGevhzpYhFmXKtNeSg7YbmFA5NaJECQQCT0nVt85p4MFaMQrhEU9XNcDrV5NuL1GpkjfhGP4kMRXs1j4XyzuLcxrPZN2KkYJS1X+D6+8LvsllQQARxuvqzAkAK/9bRinQMJNEV4CRgHC/9nbDuIjZr4JvOq1XIfc6DOY3PsYnFZ/K9h3R0UVgpg9TdWMp2S/5Z72Zjj82ED42xAkALNlx34ZFm6mu2Kd1mOWGvOoML9Fb+zTbgt7AMTAduKdsFngRP/YdRrbS4li3iP/0noMUk5HHN0p5ZqvFrWv5nAkEAok9eV67McobvKvki+lv3QYKjmYQ7J6OcoVgEdXVQw+ki65o1k9niKzV+beOBymMLQtIvL8J/SJ9M9KVRQJCbAw==";

    /** 内置公钥（前端 jsencrypt 加密用） */
    public static String publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQCQYXbpMz8CxAmyhQcmLkYNe2Ef49NaE2sW67v+9zDGwDoD3dDmqr70PqbFjgXhV6FuM1yLg0lzTdV45Ze2q42R+5/Uwi2M78cXL2ef/wukMc9LIRuZYFWJ/BPqE2BN8SUns7/B1T0BMe6rW1YxzsCXEuBGiNHrNU6Ajuenkpe3YwIDAQAB";

    public static String decryptByPrivateKey(String text) throws Exception
    {
        return decryptByPrivateKey(privateKey, text);
    }

    public static String decryptByPrivateKey(String privateKeyString, String text) throws Exception
    {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(Base64.getDecoder().decode(text));
        return new String(result);
    }

    public static String decryptByPublicKey(String publicKeyString, String text) throws Exception
    {
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(x509EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.DECRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(Base64.getDecoder().decode(text));
        return new String(result);
    }

    public static String encryptByPrivateKey(String privateKeyString, String text) throws Exception
    {
        PKCS8EncodedKeySpec pkcs8EncodedKeySpec = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(pkcs8EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, privateKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.getEncoder().encodeToString(result);
    }

    public static String encryptByPublicKey(String publicKeyString, String text) throws Exception
    {
        X509EncodedKeySpec x509EncodedKeySpec = new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyString));
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(x509EncodedKeySpec);
        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] result = cipher.doFinal(text.getBytes());
        return Base64.getEncoder().encodeToString(result);
    }

    public static RsaKeyPair generateKeyPair() throws NoSuchAlgorithmException
    {
        KeyPairGenerator keyPairGen = KeyPairGenerator.getInstance("RSA");
        keyPairGen.initialize(1024, new SecureRandom());
        KeyPair keyPair = keyPairGen.generateKeyPair();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        String publicKeyString = Base64.getEncoder().encodeToString(publicKey.getEncoded());
        String privateKeyString = Base64.getEncoder().encodeToString(privateKey.getEncoded());
        return new RsaKeyPair(publicKeyString, privateKeyString);
    }

    public static class RsaKeyPair
    {
        private String publicKey;
        private String privateKey;

        public RsaKeyPair(String publicKey, String privateKey)
        {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }

        public String getPublicKey() { return publicKey; }
        public String getPrivateKey() { return privateKey; }
    }
}
