package ma.emsi.neo.compte;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.util.Base64;
import java.security.SecureRandom;

public class MotDePasse {
    public static boolean verifier(String motDePasse, String hashStocke){
        try{
            String[] parties = hashStocke.split(":");
            int iterations = Integer.parseInt(parties[0]);
            byte[] sel = Base64.getDecoder().decode(parties[1]);
            byte[] hashBase = Base64.getDecoder().decode(parties[2]);

            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, iterations, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hashTape = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(hashBase, hashTape);
        } catch (Exception e) {
            return false;
        }
    }
    // Crée le hash d'un nouveau mot de passe, au format "iterations:sel:hash"
    public static String hacher(String motDePasse) {
        try {
            // Un sel au hasard, différent pour chaque compte
            byte[] sel = new byte[16];
            new SecureRandom().nextBytes(sel);

            PBEKeySpec spec = new PBEKeySpec(motDePasse.toCharArray(), sel, 210000, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();

            return "210000:" + Base64.getEncoder().encodeToString(sel) + ":"
                    + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Erreur de hachage du mot de passe", e);
        }
    }
}
