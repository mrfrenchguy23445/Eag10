package net.minecraft.util;

/**
 * Eaglercraft: the browser targets have no java.security or javax.crypto providers, so the
 * protocol handshake uses these plain key holders instead of the JCE key types.
 */
public class EaglerCrypto
{
    public static class Key
    {
        protected final byte[] encoded;
        private final String algorithm;

        public Key(byte[] encoded, String algorithm)
        {
            this.encoded = encoded;
            this.algorithm = algorithm;
        }

        public byte[] getEncoded()
        {
            return this.encoded;
        }

        public String getAlgorithm()
        {
            return this.algorithm;
        }
    }

    public static class SecretKey extends Key
    {
        public SecretKey(byte[] encoded)
        {
            super(encoded, "AES");
        }
    }

    public static class PublicKey extends Key
    {
        public PublicKey(byte[] encoded)
        {
            super(encoded, "RSA");
        }
    }

    public static class PrivateKey extends Key
    {
        public PrivateKey(byte[] encoded)
        {
            super(encoded, "RSA");
        }
    }

    public static class KeyPair
    {
        private final PublicKey publicKey;
        private final PrivateKey privateKey;

        public KeyPair(PublicKey publicKey, PrivateKey privateKey)
        {
            this.publicKey = publicKey;
            this.privateKey = privateKey;
        }

        public PublicKey getPublic()
        {
            return this.publicKey;
        }

        public PrivateKey getPrivate()
        {
            return this.privateKey;
        }
    }
}
