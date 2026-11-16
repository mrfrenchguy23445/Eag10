package net.minecraft.util;

import java.io.UnsupportedEncodingException;
import net.lax1dude.eaglercraft.v1_8.EaglercraftRandom;
import net.lax1dude.eaglercraft.v1_8.crypto.SHA1Digest;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;
import net.minecraft.util.EaglerCrypto.Key;
import net.minecraft.util.EaglerCrypto.KeyPair;
import net.minecraft.util.EaglerCrypto.PrivateKey;
import net.minecraft.util.EaglerCrypto.PublicKey;
import net.minecraft.util.EaglerCrypto.SecretKey;

/**
 * Eaglercraft: the JCE (java.security / javax.crypto) is unavailable in the browser, so the
 * secret key and digest operations use the Eaglercraft implementations. The RSA steps of the
 * vanilla protocol are not used by the Eaglercraft connection protocol.
 */
public class CryptManager
{
    private static final Logger LOGGER = LogManager.getLogger();

    /**
     * Generate a new shared secret AES key from a secure random source
     */
    public static SecretKey createNewSharedKey()
    {
        byte[] abyte = new byte[16];
        (new EaglercraftRandom()).nextBytes(abyte);
        return new SecretKey(abyte);
    }

    /**
     * Generates RSA KeyPair
     */
    public static KeyPair generateKeyPair()
    {
        return new KeyPair(new PublicKey(new byte[0]), new PrivateKey(new byte[0]));
    }

    /**
     * Compute a serverId hash for use by sendSessionRequest()
     */
    public static byte[] getServerIdHash(String serverId, PublicKey publicKey, SecretKey secretKey)
    {
        try
        {
            return digestOperation(new byte[][] {serverId.getBytes("ISO_8859_1"), secretKey.getEncoded(), publicKey.getEncoded()});
        }
        catch (UnsupportedEncodingException unsupportedencodingexception)
        {
            unsupportedencodingexception.printStackTrace();
            return null;
        }
    }

    /**
     * Compute a SHA-1 message digest on arbitrary byte[] data
     */
    private static byte[] digestOperation(byte[]... data)
    {
        SHA1Digest sha1digest = new SHA1Digest();

        for (byte[] abyte : data)
        {
            sha1digest.update(abyte, 0, abyte.length);
        }

        byte[] abyte1 = new byte[sha1digest.getDigestSize()];
        sha1digest.doFinal(abyte1, 0);
        return abyte1;
    }

    /**
     * Create a new PublicKey from encoded X.509 data
     */
    public static PublicKey decodePublicKey(byte[] encodedKey)
    {
        return new PublicKey(encodedKey);
    }

    /**
     * Decrypt shared secret AES key
     */
    public static SecretKey decryptSharedKey(PrivateKey key, byte[] secretKeyEncrypted)
    {
        return new SecretKey(decryptData(key, secretKeyEncrypted));
    }

    /**
     * The browser client does not perform RSA, data is passed through unchanged
     */
    public static byte[] encryptData(Key key, byte[] data)
    {
        return data;
    }

    /**
     * The browser client does not perform RSA, data is passed through unchanged
     */
    public static byte[] decryptData(Key key, byte[] data)
    {
        return data;
    }
}
