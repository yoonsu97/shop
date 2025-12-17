package com.furniture.shop.security;

import com.furniture.shop.global.security.dto.MemberContext;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final MemberRepository memberRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("이메일이 존재하지 않습니다: " + email));

        // 탈퇴 회원은 인증 단계에서 차단
        /*if (member.isDeleted()) {
            throw new UsernameNotFoundException("탈퇴한 회원입니다.");
        }*/
        MemberContext memberContext = new MemberContext(member);
        return new CustomUserDetails(memberContext, member.getPassword());
    }
}
