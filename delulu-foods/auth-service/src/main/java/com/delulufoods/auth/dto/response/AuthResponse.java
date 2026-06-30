package com.delulufoods.auth.dto.response;

import com.delulufoods.auth.entity.AuthAccount;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Returned to the client after a successful login or token refresh.
 * Contains both tokens and basic account info.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String accessToken;
    private String refreshToken;

    @Builder.Default
    private String tokenType = "Bearer";

    private Long expiresIn;       // access token TTL in seconds
    private Long accountId;
    private String email;
    private AuthAccount.AccountRole role;
}
