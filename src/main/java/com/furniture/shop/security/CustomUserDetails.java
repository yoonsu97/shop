package com.furniture.shop.security;

import com.furniture.shop.global.security.dto.MemberContext;
import com.furniture.shop.member.entity.Member;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

public class CustomUserDetails implements UserDetails, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private final MemberContext member;
    private final String password;

    public CustomUserDetails(MemberContext memberContext, String password) {
        this.member = memberContext;
        this.password = password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority(member.getRole().name()));
    }

    @Override
    public String getPassword() {
        return this.password;
    }

    @Override
    public String getUsername() {
        return member.getEmail();
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return member.getDeletedAt() == null; }
    // 이게 시큐리티 이용해서 막는 방법. 위에 것들도 활용 최대한 하는게 맞음. 굳이 직접 따로 재정의할필요없음

    public Long getMemberId() { return member.getId(); }

    public String getEmail() { return member.getEmail(); }

    public String getNickname() { return member.getNickname(); }

    public MemberContext getMember() { return member; }
}