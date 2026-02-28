package com.hashedin.huSpark.dto;

/**
 * DTO returned on successful authentication containing the JWT and expiry.
 */
public class TokenResponse {
    private String token;
    private String tokenType = "Bearer";
    private long expiresIn;

    public TokenResponse() {}

    public TokenResponse(String token, long expiresIn) {
        this.token = token;
        this.expiresIn = expiresIn;
    }

    // getters and setters
    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }
}
