package com.team26.project.dto;

public class UserCreationResponseDTO {
    TokenDTO token;
    String dummyPassword;
    public UserCreationResponseDTO(TokenDTO token, String dummyPassword) {
        this.token = token;
        this.dummyPassword = dummyPassword;
    }
    public TokenDTO getToken() {
        return token;
    }
    public void setToken(TokenDTO token) {
        this.token = token;
    }
    public String getDummyPassword() {
        return dummyPassword;
    }
    public void setDummyPassword(String dummyPassword) {
        this.dummyPassword = dummyPassword;
    }
}
