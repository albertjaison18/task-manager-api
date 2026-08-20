package com.example.taskmanager.auth;

import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;

@Service
public class JwtService {
    private final byte[] secret; private final long ttl; private final ObjectMapper mapper;
    public JwtService(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.ttl-seconds:3600}") long ttl, ObjectMapper mapper) {
        if (secret.length() < 32) throw new IllegalArgumentException("JWT secret must contain at least 32 characters");
        this.secret=secret.getBytes(StandardCharsets.UTF_8); this.ttl=ttl; this.mapper=mapper;
    }
    public String issue(String email) {
        try {
            String header=encode(mapper.writeValueAsBytes(Map.of("alg","HS256","typ","JWT")));
            long now=Instant.now().getEpochSecond();
            String payload=encode(mapper.writeValueAsBytes(Map.of("sub",email,"iat",now,"exp",now+ttl)));
            String body=header+"."+payload; return body+"."+encode(sign(body));
        } catch(Exception e){ throw new IllegalStateException("Could not issue token",e); }
    }
    public Optional<String> subject(String token) {
        try {
            String[] p=token.split("\\."); if(p.length!=3 || !constantTime(p[2],encode(sign(p[0]+"."+p[1])))) return Optional.empty();
            @SuppressWarnings("unchecked") Map<String,Object> claims=mapper.readValue(Base64.getUrlDecoder().decode(p[1]),Map.class);
            if(((Number)claims.get("exp")).longValue() <= Instant.now().getEpochSecond()) return Optional.empty();
            return Optional.of((String)claims.get("sub"));
        } catch(Exception e){ return Optional.empty(); }
    }
    public long ttl(){return ttl;}
    private byte[] sign(String value) throws Exception { Mac mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret,"HmacSHA256")); return mac.doFinal(value.getBytes(StandardCharsets.UTF_8)); }
    private String encode(byte[] b){return Base64.getUrlEncoder().withoutPadding().encodeToString(b);}
    private boolean constantTime(String a,String b){return java.security.MessageDigest.isEqual(a.getBytes(StandardCharsets.US_ASCII),b.getBytes(StandardCharsets.US_ASCII));}
}
