package com.yhd.order_taking_system.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Cipher;
import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * RSA加密工具类
 */
public class RsaUtils {

    private static final Logger logger = LoggerFactory.getLogger(RsaUtils.class);

    // 默认密钥长度
    private static final int KEY_SIZE = 2048;

    // 固定的公钥和私钥（实际项目中应该从配置文件或安全存储中加载）
    private static final String PUBLIC_KEY ="-----BEGIN PUBLIC KEY-----\n" +
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAqs0IeO3oAXweqp3OvKrLoKNXAwHmv9VTVVGfDBi3y6pbfVGry5dHTe050SM+iE7Bb6KwEPtasT/DYrEaB5qNUnYFeaLSsTMPVN5PuKQWsviN0gCSQPo2TLCwtZQtcmW94nFFgDdIG0kdN3Mk4tUEP+VnAdGTK4csVj2ietsRQ2mvX8k+5rOsGDDrWSvhqGveeMZ5ycMo3qg+pbsFpEzYm+X5uZUobKZRcAnNdv5B7pVrNcrZhHKd2euDt8GCdbcnL1Deong0LCCZS10klzshFaKG5bsNCoOLLMRVraV/RlDx+NEhVBIOxfVhB7cE3vlR2mxychGyvqplvz7Yzl8JGwIDAQAB\n" +
            "-----END PUBLIC KEY-----";

    private static final String PRIVATE_KEY ="-----BEGIN PRIVATE KEY-----\n" +
            "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCqzQh47egBfB6qnc68qsugo1cDAea/1VNVUZ8MGLfLqlt9UavLl0dN7TnRIz6ITsFvorAQ+1qxP8NisRoHmo1SdgV5otKxMw9U3k+4pBay+I3SAJJA+jZMsLC1lC1yZb3icUWAN0gbSR03cyTi1QQ/5WcB0ZMrhyxWPaJ62xFDaa9fyT7ms6wYMOtZK+Goa954xnnJwyjeqD6luwWkTNib5fm5lShsplFwCc12/kHulWs1ytmEcp3Z64O3wYJ1tycvUN6ieDQsIJlLXSSXOyEVoobluw0Kg4ssxFWtpX9GUPH40SFUEg7F9WEHtwTe+VHabHJyEbK+qmW/PtjOXwkbAgMBAAECggEAAMXuKeNPJOKTnktvP3oOc0BfXnYdvfSQl1bylLLFR44Sh/Ncsbk862S4LvLX5PS7pMO5xE8++S/ECf2p6SrmmjRKkLhkom9hZw2dPXAQt5KvIao6/0Gis/TWIpxJxbYhhpWOA6c8aP3gZ1CFdDlpTC4U/0nG6XAyioQQ6OQg+eB4syqsAEbknTnt/oKt5DsZI7JFijvbSRmJokmZV9f+mXs/ZyBztqJmFdfhHUS1RQ3TwXkfum42tpcOBP65pechYHHYvQ0FLLgoMt+hOHTaZ6E2kvW3hslabjBBnIBAZlxPqneoKGjVc/qdvR1ggglkX+15/0Qw76JfY2v2tZyqYQKBgQDEauG+18N0pYv6XlaqH4xno8+Ip5wx/GJDXiJp0pjZRDkSvEahBTZUq7FKkkwtWEOBOr2I+qnJiqmEAF0nhY7kGX3Az0a4+nc/JHTCFIQrx8BXLMuNl3vNn3zkXlGxRqLzymwnBAjK9iEKUmuyk/ISl4R3W2LVM+5VttdNLHRz6QKBgQDenNppYQHbTMghf7eH3SkReNpC9mBU+uAZWF2saGxHtG1vAgjFLBYyom9Ff5l0SgL6HfXXidWmKzceKc46LjDwCUNtA7mgz918WtS+eywlyVLD/t5lIJTI4K1wqAn3d0y/YQc+I3WJS3SCqWava1SOFimgtCXGGybB+NsQUDDGYwKBgQCMxLEfblFFczPb7uqbqFqfGHavULiP1nqyH2/4eZdT9yIUPF0+H5ctnZNFh44S3XQb1PZrioJO0BLnaL9aiMy8y0wl+CeOgOsflMgdJEkJe3Jsx8zmoE95Mbl3jeVscNxubn+OgsSueTF6zVEkPgW6r16fkB5IAJzqT00EoTygqQKBgGdB/HGK5LCTUfVv53Km3EjVdPBAlfh1EgPPoEu7eBZek7A9ElJbG8TK4bAr+sMdHXpk8UbUEXztaLieDaGhEWQV9+eWJcF5CbSH8UyVl6nDU5fEHeZskXcH+Itb9puKA9h1qkVhb0CK9nUxHIdb0rHBh/eZ+DeHGpg41Wwgti8fAoGAMB5RD99QLi9dkZYX8OG+SEl46Ye54BjMyWuN/K2ztN5EZnBHA4MH9/kx1fXqK9e8nMz3PGI4K/r8WfJnGOpSMvCdQFGqbFE0qPe6UWx2AcbwdJscWRjdw2COuW5Scnpi6AGHW17T2oQb/FHZLs2onj/uu0Yo7ShyHY+VIoP9990=\n" +
            "-----END PRIVATE KEY-----\n";
    /**
     * 获取公钥
     * @return 公钥字符串
     */
    public static String getPublicKey() {
        return PUBLIC_KEY;
    }

    /**
     * 获取私钥
     * @return 私钥字符串
     */
    public static String getPrivateKey() {
        return PRIVATE_KEY;
    }

    /**
     * 使用公钥加密数据
     * @param data 待加密数据
     * @param publicKey 公钥
     * @return 加密后的数据
     */
    public static String encrypt(String data, String publicKey) {
        try {
            // 对公钥进行解码
            byte[] publicKeyBytes = Base64.getDecoder().decode(publicKey);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicKeyBytes);

            // 获取公钥实例
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PublicKey pubKey = keyFactory.generatePublic(keySpec);

            // 使用公钥加密数据
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.ENCRYPT_MODE, pubKey);

            byte[] encryptedData = cipher.doFinal(data.getBytes("UTF-8"));
            return Base64.getEncoder().encodeToString(encryptedData);
        } catch (Exception e) {
            logger.error("RSA加密失败", e);
            return null;
        }
    }


    /**
     * 使用私钥解密数据
     * @param encryptedData 加密数据
     * @param privateKey 私钥
     * @return 解密后的数据
     */
    public static String decrypt(String encryptedData, String privateKey) {
        try {
            // 检查输入参数
            if (encryptedData == null || encryptedData.isEmpty()) {
                logger.error("加密数据为空");
                return null;
            }

            if (privateKey == null || privateKey.isEmpty()) {
                logger.error("私钥为空");
                return null;
            }

            // 对私钥进行解码（支持URL安全的Base64编码）
            byte[] privateKeyBytes = Base64.getDecoder().decode(privateKey.getBytes("UTF-8"));
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);

            // 获取私钥实例
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            PrivateKey privKey = keyFactory.generatePrivate(keySpec);

            // 使用私钥解密数据（支持URL安全的Base64编码）
            Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
            cipher.init(Cipher.DECRYPT_MODE, privKey);

            // 解码加密数据（支持URL安全的Base64编码）
            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedData.getBytes("UTF-8"));

            // 执行解密
            byte[] decryptedData = cipher.doFinal(encryptedBytes);
            return new String(decryptedData, "UTF-8");
        } catch (Exception e) {
            logger.error("RSA解密失败: encryptedData length=" + (encryptedData != null ? encryptedData.length() : "null") +
                         ", privateKey length=" + (privateKey != null ? privateKey.length() : "null"), e);
            return null;
        }
    }



    /**
     * 生成RSA密钥对
     * @return KeyPair对象
     */
    public static KeyPair generateKeyPair() {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
            keyPairGenerator.initialize(KEY_SIZE);
            return keyPairGenerator.generateKeyPair();
        } catch (Exception e) {
            logger.error("生成RSA密钥对失败", e);
            return null;
        }
    }

    /**
     * 将公钥转换为字符串
     * @param publicKey 公钥
     * @return 公钥字符串
     */
    public static String publicKeyToString(PublicKey publicKey) {
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    /**
     * 将私钥转换为字符串
     * @param privateKey 私钥
     * @return 私钥字符串
     */
    public static String privateKeyToString(PrivateKey privateKey) {
        return Base64.getEncoder().encodeToString(privateKey.getEncoded());
    }
}
