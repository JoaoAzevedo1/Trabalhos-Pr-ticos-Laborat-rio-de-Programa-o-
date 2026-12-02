package biblioteca.seguranca;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Senha {
    private Senha() {}

    public static boolean confere(char[] senha, String hash) {
        String[] partes = hash.split("\\$", -1);
        if (partes.length != 4 || !partes[0].equals("pbkdf2-sha256")) {
            return false;
        }

        try {
            int iteracoes = Integer.parseInt(partes[1]);
            byte[] sal = Base64.getDecoder().decode(partes[2]);
            byte[] esperado = Base64.getDecoder().decode(partes[3]);
            if (iteracoes < 600_000 || iteracoes > 2_000_000 || sal.length < 16 || esperado.length != 32) {
                return false;
            }
            PBEKeySpec spec = new PBEKeySpec(senha, sal, iteracoes, 256);
            try {
                byte[] calculado = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                        .generateSecret(spec).getEncoded();
                return MessageDigest.isEqual(esperado, calculado);
            } finally {
                spec.clearPassword();
            }
        } catch (IllegalArgumentException e) {
            return false;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Falha ao verificar a senha.", e);
        }
    }
}
