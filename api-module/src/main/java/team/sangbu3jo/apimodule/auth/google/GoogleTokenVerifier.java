package team.sangbu3jo.apimodule.auth.google;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.Map;

@Component
public class GoogleTokenVerifier {

    private final GoogleIdTokenVerifier verifier;

    public GoogleTokenVerifier(@Value("${app.auth.google-client-id}") String googleClientId) {
        this.verifier = new GoogleIdTokenVerifier.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance()
        )
                .setAudience(Collections.singletonList(googleClientId))
                .build();
    }

    public GoogleUserPayload verify(String idTokenString) {
        try {
            if (idTokenString == null || idTokenString.isBlank() || idTokenString.chars().filter(ch -> ch == '.').count() != 2) {
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }


            GoogleIdToken idToken = verifier.verify(idTokenString);



            if (idToken == null) {
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            GoogleIdToken.Payload payload = idToken.getPayload();

            String issuer = payload.getIssuer();
            if (!"accounts.google.com".equals(issuer) && !"https://accounts.google.com".equals(issuer)) {
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            String email = payload.getEmail();
            Boolean emailVerified = (Boolean) payload.getEmailVerified();
            String sub = payload.getSubject();
            String name = (String) payload.get("name");

            if (email == null || sub == null) {
                throw new ApiException(ErrorCode.AUTH_INVALID_GOOGLE_TOKEN);
            }

            if (emailVerified == null || !emailVerified) {
                throw new ApiException(ErrorCode.AUTH_GOOGLE_EMAIL_NOT_VERIFIED);
            }

            return new GoogleUserPayload(sub, email, name);

        } catch (IllegalArgumentException | GeneralSecurityException | IOException e) {
            throw new ApiException(
                    ErrorCode.AUTH_INVALID_GOOGLE_TOKEN,
                    Map.of("reason", e.getMessage() == null ? "token verify error" : e.getMessage())
            );
        }
    }

    public record GoogleUserPayload(
            String googleSub,
            String email,
            String name
    ) {}
}