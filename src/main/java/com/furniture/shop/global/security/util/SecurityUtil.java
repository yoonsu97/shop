package com.furniture.shop.global.security.util;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;

@Component
public class SecurityUtil {

    public boolean isAdmin(Collection<? extends GrantedAuthority> authorities) {
        return authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
    }

    public boolean isOwner(Long ownerId, Long currentUserId) {
        return ownerId.equals(currentUserId);
    }

    public boolean isOwnerOrAdmin(Long ownerId, Long currentUserId,
                                  Collection<? extends GrantedAuthority> authorities) {

        return isOwner(ownerId, currentUserId) || isAdmin(authorities);
    }
}
