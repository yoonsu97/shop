package com.furniture.shop.member.service;

import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemberService {

    private  final MemberRepository memberRepository;

    /*// 기본 회원 생성 메서드 (테스트용)
    public Member createMember(String username,
                               String password,
                               String email,
                               String nickname,
                               String phone) {
        Member member = Member.builder()
                .username(username)
                .password(password)
                .email(email)
                .nickname(nickname)
                .phone(phone)
                .build();
        return memberRepository.save(member);
    }*/
}
