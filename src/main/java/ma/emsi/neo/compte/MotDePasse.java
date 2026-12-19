package ma.emsi.neo.compte;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.util.Base64;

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
}
