package market.free.tochka.tools;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Bitcoin address validator.
 */
public class Validation {
    private static final String ALPHABET = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz";

    public static boolean validateBitcoinAddress(String addr) {
        if (addr.length() < 26 || addr.length() > 35)
            return false;
        byte[] decoded = decodeBase58To25Bytes(addr);
        if (decoded == null)
            return false;

        byte[] hash1 = sha256(Arrays.copyOfRange(decoded, 0, 21));
        byte[] hash2 = sha256(hash1);

        return Arrays.equals(Arrays.copyOfRange(hash2, 0, 4), Arrays.copyOfRange(decoded, 21, 25));
    }

    private static byte[] decodeBase58To25Bytes(String input) {
        BigInteger num = BigInteger.ZERO;
        for (char t : input.toCharArray()) {
            int p = ALPHABET.indexOf(t);
            if (p == -1)
                return null;
            num = num.multiply(BigInteger.valueOf(58)).add(BigInteger.valueOf(p));
        }

        byte[] result = new byte[25];
        byte[] numBytes = num.toByteArray();
        System.arraycopy(numBytes, 0, result, result.length - numBytes.length, numBytes.length);
        return result;
    }

    private static byte[] sha256(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(data);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * Validate Ethereum address
     *
     */
    public static boolean validateEthereumAddress(String addr) {
        String regex = "^0x[0-9a-f]{40}$";
        //System.out.println("Incoming Address " + addr);
        return addr.matches(regex);
    }

    /**
     * Is probably valid us zip code.
     *
     * @param zip the zip
     * @return the boolean
     */
    public static boolean isProbablyValidUSZipCode(CharSequence zip) {

        String[] patterns = {"#####", "#####-####", "##### ####", "#########"};
        try {
            for (String pattern : patterns) {
                if (Strings.checkAgainstPattern(zip, pattern)) {
                    return true;
                }
            }
            return false;
        }
        catch (NullPointerException ignored) {
            return false;
        }
    }
}
