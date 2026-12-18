package in.johnrafaellim.expensetrackerapi.util;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/*
 * THE BIG PICTURE
 * Imagine a theme park. When you enter, the park gives you a WRISTBAND.
 * The wristband says who you are and when it stops working.
 * It also has a SPECIAL STAMP that only the park knows how to make.
 *
 * - A JWT token is the wristband.
 * - The "secret" is the special stamp machine.
 * - This class MAKES wristbands and CHECKS wristbands.
 */
@Component
public class JwtTokenUtil {

    // How long a wristband works: 5 hours.
    // 5 hours x 60 minutes x 60 seconds = 18,000 seconds.
    private static final long JWT_TOKEN_VALIDITY = 5 * 60 * 60; // seconds

    // The secret password only our app knows.
    // Spring reads it from application.properties (jwt.secret=...)
    // and puts it in this box for us.
    @Value("${jwt.secret}")
    private String secret;

    /*
     * FUNCTION 1: getSigningKey()
     * Our secret is written in a code language called "base64",
     * like a message in secret writing.
     * This function translates it back into the real key
     * (the "stamp machine") that we use to stamp and check wristbands.
     *
     * We use this one function everywhere so the stamp is
     * ALWAYS exactly the same. Different stamps would never match!
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    /*
     * FUNCTION 2: generateToken()
     * This is the person at the gate who MAKES your wristband.
     * Step by step:
     *   1. Take a blank wristband (the builder).
     *   2. Write your name on it (subject = your username).
     *   3. Write the time you got it (issuedAt = right now).
     *   4. Write when it stops working (expiration = now + 5 hours).
     *   5. Press the special stamp on it (signWith = the secret key).
     *   6. Hand it over as one neat piece of text (compact).
     */
    public String generateToken(UserDetails userDetails) {
        // A box for extra notes on the wristband. We have none, so it's empty.
        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .claims(claims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + JWT_TOKEN_VALIDITY * 1000))
                .signWith(getSigningKey())
                .compact();
    }

    /*
     * FUNCTION 3: getUsernameFromToken()
     * You show your wristband and someone asks, "What's your name?"
     * This function reads the NAME written on the wristband.
     * It does not do the hard work itself. It asks the helper
     * below (getClaimFromToken) to find the "subject" (the name).
     */
    public String getUsernameFromToken(String jwtToken) {
        return getClaimFromToken(jwtToken, Claims::getSubject);
    }

    /*
     * FUNCTION 4: getClaimFromToken()
     * This is the guard who CHECKS the wristband and reads it.
     * Step by step:
     *   1. Get the special stamp machine (verifyWith).
     *   2. Look at the wristband and check the stamp (parseSignedClaims).
     *      - If the stamp is fake, or someone changed the writing,
     *        or the wristband is too old, the guard throws an error
     *        and you are NOT let in.
     *   3. If it's real, open it up and take out what's written
     *      inside (getPayload).
     *   4. Pick out the one thing we asked for (claimsResolver),
     *      like the name or the expiry time.
     *
     * The "<T>" and "Function" part just means "tell me WHICH piece
     * of information you want, and I'll hand you that piece."
     */
    private <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsResolver.apply(claims);
    }
}