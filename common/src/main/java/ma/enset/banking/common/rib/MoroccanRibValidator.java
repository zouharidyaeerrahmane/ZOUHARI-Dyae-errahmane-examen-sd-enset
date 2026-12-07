package ma.enset.banking.common.rib;

import java.math.BigInteger;
import java.util.regex.Pattern;

/**
 * Validation structurelle d'un RIB marocain (24 chiffres).
 *
 * <p>Un RIB marocain est compose de : code banque (3) + code ville (3) + code agence (3)
 * + numero de compte (11) + cle RIB (2). La cle est calculee par le reste modulo 97.</p>
 *
 * <p>Pour le POC, l'algorithme est volontairement simplifie et isole dans cette classe
 * afin de pouvoir etre remplace par l'appel au service bancaire reel.</p>
 */
public final class MoroccanRibValidator {

    private static final Pattern RIB_24_DIGITS = Pattern.compile("\\d{24}");
    private static final BigInteger MODULUS = BigInteger.valueOf(97);

    private MoroccanRibValidator() {
    }

    public static boolean isValidFormat(String rib) {
        return rib != null && RIB_24_DIGITS.matcher(rib).matches();
    }

    /**
     * Calcule la cle RIB (2 chiffres) a partir des 22 premiers chiffres.
     */
    public static int computeKey(String ribWithoutKey) {
        if (ribWithoutKey == null || !ribWithoutKey.matches("\\d{22}")) {
            throw new IllegalArgumentException("Les 22 premiers chiffres du RIB sont attendus");
        }
        BigInteger base = new BigInteger(ribWithoutKey);
        int remainder = base.multiply(BigInteger.valueOf(100)).mod(MODULUS).intValue();
        return 97 - remainder;
    }

    /**
     * @return true si le RIB contient 24 chiffres et si sa cle est coherente.
     */
    public static boolean hasValidKey(String rib24) {
        if (!isValidFormat(rib24)) {
            return false;
        }
        String expectedKey = String.format("%02d", computeKey(rib24.substring(0, 22)));
        return rib24.substring(22).equals(expectedKey);
    }

    /**
     * Utilitaire de generation d'un RIB valide (utilise dans les tests et le jeu de donnees).
     */
    public static String withKey(String first22Digits) {
        return first22Digits + String.format("%02d", computeKey(first22Digits));
    }
}
