package ku.restaurant.security;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.AttributeConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.Key;
import java.util.Base64;

/**
 * Lab 7: column-level encryption. Encrypts when writing to the database,
 * decrypts when reading from it. The DBMS only ever sees ciphertext.
 */
@Component
public class AttributeEncryptor implements AttributeConverter<String, String> {

    @Value("${db.secret}")
    private String SECRET;
    private static final String AES = "AES";
    private Key key;
    private Cipher cipher;

    @PostConstruct
    public void init() throws Exception {
        key = new SecretKeySpec(SECRET.getBytes(), AES);
        cipher = Cipher.getInstance(AES);
    }

    // synchronized: a Cipher instance is not thread-safe and is shared by all requests
    @Override
    public synchronized String convertToDatabaseColumn(String attribute) {
        if (attribute == null) return null;
        try {
            cipher.init(Cipher.ENCRYPT_MODE, key);

            return Base64
                    .getEncoder()
                    .encodeToString(cipher.doFinal(attribute.getBytes()));

        } catch (IllegalBlockSizeException | BadPaddingException
                 | InvalidKeyException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public synchronized String convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        try {
            cipher.init(Cipher.DECRYPT_MODE, key);

            return new String(
                    cipher.doFinal(
                            Base64.getDecoder().decode(dbData)));

        } catch (InvalidKeyException | BadPaddingException
                 | IllegalBlockSizeException e) {
            throw new IllegalStateException(e);
        }
    }
}
