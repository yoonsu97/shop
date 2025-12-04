package com.furniture.shop.member.service;

import com.furniture.shop.global.auth.entity.RefreshToken;
//import com.furniture.shop.global.auth.jwt.JwtProvider;
import com.furniture.shop.global.auth.repository.RefreshTokenRepository;
//import com.furniture.shop.global.common.exception.CustomException;
//import com.furniture.shop.global.auth.util.RefreshTokenHashUtil;
import com.furniture.shop.global.common.exception.*;
import com.furniture.shop.member.dto.request.LoginRequestDto;
import com.furniture.shop.member.dto.request.SignupRequestDto;
import com.furniture.shop.member.dto.response.LoginResponseDto;
import com.furniture.shop.member.dto.response.SignupResponseDto;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberGrade;
import com.furniture.shop.member.entity.MemberRole;
import com.furniture.shop.member.mapper.MemberMapper;
import com.furniture.shop.member.repository.MemberRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

import static com.furniture.shop.global.common.exception.ErrorCode.*; // 코드 간결성 및 가독성 향상 위한 errorcode. 을 생략 가능하다.

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final MemberMapper memberMapper;
//    private final RefreshTokenRepository refreshTokenRepository;
//    private final JwtProvider jwtProvider;


    //회원가입.
    public SignupResponseDto signup(SignupRequestDto requestDto) {

        // 중복 체크
        validateDuplicate(requestDto);

        // Dto -> Entity (MapStruct 자동 변환)
        Member member = memberMapper.toEntity(requestDto);

        // 비밀번호 암호화 적용
        member.updatePassword(passwordEncoder.encode(member.getPassword()));

        // 저장
        Member saveMember = memberRepository.save(member);

        return new SignupResponseDto(saveMember);
    }

    // 회원가입 중복검사용
    private void validateDuplicate(SignupRequestDto dto) {
        // 로그인은 이메일 기반.
        // 이메일 중복 체크
        if (memberRepository.existsByEmail(dto.getEmail())) {
            throw new CustomException(EMAIL_ALREADY_EXISTS);
        }

        // 전화번호 중복 체크
        if (memberRepository.existsByPhone(dto.getPhone())) {
            throw new CustomException(PHONE_ALREADY_EXISTS);
        }

        // 닉네임 중복 체크
        if (memberRepository.existsByNickname(dto.getNickname())) {
            throw new CustomException(NICKNAME_ALREADY_EXISTS);
        }

    }

    // 이메일 중복검사 api
    public boolean isEmailAvailable(String email) {
        return !memberRepository.existsByEmail(email);
    }

    // 닉네임 중복검사 api
    public boolean isNicknameAvailable(String nickname) {
        return !memberRepository.existsByNickname(nickname);
    }

    // 전화번호 중복검사 api
    public boolean isPhoneAvailable(String phone) {
        return !memberRepository.existsByPhone(phone);
    }


    public List<Member> getAdminMemberList(String keyword, String role) {

        // 검색 조건이 완전히 비어 있으면 전체 조회
        if ((keyword == null || keyword.isBlank()) &&
                (role == null || role.isBlank())) {
            return memberRepository.findAll();
        }

        // role은 String으로 받아오니 Enum으로 변환
        MemberRole memberRole = null;

        if (role != null && !role.isBlank()) {
            // "USER" 또는 "ADMIN" → MemberRole.USER, MemberRole.ADMIN
            memberRole = MemberRole.valueOf(role);
        }

        // 레포지토리 검색 실행
        return memberRepository.searchMember(keyword, memberRole);
    }

    // 관리자 회원 상세조회
    public Member getMemberDetail(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new CustomException(MEMBER_NOT_FOUND));
    }

    // TODO: [로그인 기능 구현 예정]
    // - email 기반 조회
    // - password matches()
    // - SoftDelete 검사
    // - JWT 발급(추가 예정)

//    // JWT 로그인
//    public LoginResponseDto login(LoginRequestDto requestDto) {
//        // 회원조회
//        Member member = memberRepository.findByEmail(requestDto.getEmail())
//                .orElseThrow(() -> new CustomException(MEMBER_NOT_FOUND));
//        // 탈퇴회원인지 확인
//        if (member.isDeleted()) {
//            throw new CustomException(DELETED_MEMBER);
//        }
//        // 비밀번호 검증
//        if (!passwordEncoder.matches(requestDto.getPassword(),member.getPassword())) {
//            throw new CustomException(INVALID_PASSWORD);
//        }
//        // JWT 발급
//        String access = jwtProvider.createAccessToken(member.getEmail(), member.getRole().name());
//        String refresh = jwtProvider.createRefreshToken(member.getEmail());
//
//        // Refresh Token은 해싱하여 저장
//        String refreshHash = RefreshTokenHashUtil.sha256(refresh);
//
//        RefreshToken refreshTokenEntity = RefreshToken.builder()
//                .member(member)
//                .refreshTokenHash(refreshHash)
//                // .deviceInfo(null)   // 기기 정보
//                // .ipAddress(null)    // ip주소
//                .expiresAt(LocalDateTime.now().plusDays(14))
//                .build();
//
//        refreshTokenRepository.save(refreshTokenEntity);
//
//        // 3. 로그인 응답 Dto 반환 (refreshToken 원본은 클라이언트에 전달)
//        return LoginResponseDto.of(member, access, refresh);
//    }
}
