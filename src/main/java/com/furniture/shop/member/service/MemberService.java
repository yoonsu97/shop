package com.furniture.shop.member.service;

import com.furniture.shop.global.common.exception.*;
import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.dto.request.SignupRequestDto;
import com.furniture.shop.member.dto.request.UpdateMemberRequestDto;
import com.furniture.shop.member.dto.request.UpdatePasswordRequestDto;
import com.furniture.shop.member.dto.response.MemberResponseDto;
import com.furniture.shop.member.dto.response.SignupResponseDto;
import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberAddress;
import com.furniture.shop.member.entity.MemberGrade;
import com.furniture.shop.member.entity.MemberRole;
import com.furniture.shop.member.mapper.MemberMapper;
import com.furniture.shop.member.repository.MemberAddressRepository;
import com.furniture.shop.member.repository.MemberRepository;
import com.furniture.shop.order.entity.OrderStatus;
import com.furniture.shop.order.repository.OrderRepository;
import com.furniture.shop.security.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final MemberMapper memberMapper;
    private final MemberAddressRepository memberAddressRepository;
    private final OrderRepository orderRepository;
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
            throw new CustomException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        // 전화번호 중복 체크
        if (memberRepository.existsByPhone(dto.getPhone())) {
            throw new CustomException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        // 닉네임 중복 체크
        if (memberRepository.existsByNickname(dto.getNickname())) {
            throw new CustomException(ErrorCode.NICKNAME_ALREADY_EXISTS);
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


    @Transactional(readOnly = true)
    public Page<MemberResponseDto> getAdminMemberList(String keyword, String role, Pageable pageable) {

        // role은 String으로 받아오니 Enum으로 변환
        MemberRole memberRole = null;

        if (role != null && !role.isBlank()) {
            // "USER" 또는 "ADMIN" → MemberRole.USER, MemberRole.ADMIN
            memberRole = MemberRole.valueOf("ROLE_"+role);
        }

        // 레포지토리 검색 실행
        return memberRepository.searchMember(keyword, memberRole, pageable).map(MemberResponseDto::new);
    }

    // 관리자 회원 상세조회
    public Member getMemberDetail(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));
    }

    // 관리자 회원 수정(CS 대비용. 사용자가 직접 바꿔달라고 한 경우 추후 사용할 수도 있기에 일단 넣어둠)
    public void updateMember(Long memberId, UpdateMemberRequestDto dto) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        if (member.isDeleted()) {
            throw new CustomException(ErrorCode.DELETED_MEMBER);
        }

        // 닉네임 중복 검사 (자기 자신 제외)
        if (!member.getNickname().equals(dto.getNickname()) &&
                memberRepository.existsByNickname(dto.getNickname())) {
            throw new CustomException(ErrorCode.NICKNAME_ALREADY_EXISTS);
        }

        // 전화번호 중복 검사
        if (!member.getPhone().equals(dto.getPhone()) &&
                memberRepository.existsByPhone(dto.getPhone())) {
            throw new CustomException(ErrorCode.PHONE_ALREADY_EXISTS);
        }

        // 실제 저장
        member.updateNickname(dto.getNickname());
        member.updatePhone(dto.getPhone());
    }

    // 비밀번호 수정
    public void updatePassword(Long memberId, UpdatePasswordRequestDto dto) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        if (member.isDeleted()) {
            throw new CustomException(ErrorCode.DELETED_MEMBER);
        }

        // 현재 비밀번호 확인
        if (!passwordEncoder.matches(dto.getCurrentPassword(), member.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_PASSWORD);
        }

        // 새 비밀번호 저장
        member.updatePassword(passwordEncoder.encode(dto.getNewPassword()));
    }

    public String resetPassword(String email) {
        Member member = memberRepository.findByEmail(email)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        if (member.isDeleted()) {
            throw new CustomException(ErrorCode.DELETED_MEMBER);
        }

        // 임시 비밀번호 생성 (8자리)
        String temPw = UUID.randomUUID().toString().substring(0, 8);

        // 새 비밀번호 암호화
        member.updatePassword(passwordEncoder.encode(temPw));

        return temPw;
    }

    private static final List<OrderStatus> IN_PROGRESS_STATUSES =
            List.of(
                    OrderStatus.PENDING,
                    OrderStatus.PAID,
                    OrderStatus.PREPARING,
                    OrderStatus.SHIPPING
            );

    // 회원 탈퇴
    public void deleteMyAccount() {
        Member member = getCurrentMember();

        if (orderRepository.existsInProgressOrder(member.getId(), IN_PROGRESS_STATUSES)) {
            throw new CustomException(ErrorCode.CANNOT_WITHDRAW_DURING_ORDER);
        }

        member.softDelete();
    }

    // 관리자 강제 탈퇴 (진행 중 주문 있으면 불가)
    public void adminDeleteMember(Long memberId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        if (orderRepository.existsInProgressOrder(memberId, IN_PROGRESS_STATUSES)) {
            throw new CustomException(ErrorCode.CANNOT_WITHDRAW_DURING_ORDER);
        }

        member.softDelete();
    }

    // 회원 복구
    public void restoreMember(Long memberId) {

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        member.restoreMember(); // 엔티티에서 상태 검증 + 복구
    }

    // 사용자 현재 로그인 사용자 조회(마이페이지)
    public Member getCurrentMember() {

        Object principal = SecurityContextHolder.getContext()
                .getAuthentication().getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {
            throw new CustomException(ErrorCode.UNAUTHORIZED);
        }

        Member member = memberRepository.findById(userDetails.getMemberId())
                .orElseThrow(() -> new CustomException(ErrorCode.MEMBER_NOT_FOUND));

        if (member.isDeleted()) {
            throw new CustomException(ErrorCode.DELETED_MEMBER);
        }

        return member;
    }


    // 사용자 닉네임 변경 기능 (마이페이지)
    public void updateMyNickname(String nickname) {

        Member member = getCurrentMember();

        if (member.isDeleted()) {
            throw new CustomException(ErrorCode.DELETED_MEMBER);
        }

        // 자기 자신과 같은 닉네임이면 처리할 필요 없음
        if (member.getNickname().equals(nickname)) {
            return;
        }

        // 닉네임 중복 체크
        if (memberRepository.existsByNickname(nickname)) {
            throw new CustomException(ErrorCode.NICKNAME_ALREADY_EXISTS);
        }

        member.updateNickname(nickname);
    }

    // 사용자 비밀번호 변경 기능 (마이페이지)
    public void updateMyPassword(UpdatePasswordRequestDto dto) {

        Member member = getCurrentMember();

        // dto 내부 검증 (새 비번 = 확인 비번)
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new CustomException(ErrorCode.PASSWORD_NOT_MATCH);
        }

        // 엔티티에 비밀번호 변경 위임
        member.changePassword(dto.getCurrentPassword(), dto.getNewPassword(), passwordEncoder);
    }

    public void updateNickname(String newNickname) {

        Member member = getCurrentMember();

        if (member.isDeleted()) {
            throw new CustomException(ErrorCode.DELETED_MEMBER);
        }

        // 기존 닉네임과 동일한 경우
        if (member.getNickname().equals(newNickname)) {
            throw new CustomException(ErrorCode.SAME_NICKNAME);
        }

        // 다른 회원이 사용 중인지 체크
        if (memberRepository.existsByNickname(newNickname)) {
            throw new CustomException(ErrorCode.NICKNAME_ALREADY_EXISTS);
        }

        member.updateNickname(newNickname);
    }

    // 배송지 목록 조회
    @Transactional(readOnly = true)
    public List<MemberAddress> getMyAddresses() {
        Member member = getCurrentMember();
        return memberAddressRepository
                .findByMemberOrderByIsDefaultDescCreatedAtDesc(member);
    }

    // 기본 배송지 조회
    @Transactional(readOnly = true)
    public Optional<MemberAddress> getDefaultAddress() {
        Member member = getCurrentMember();
        return memberAddressRepository.findByMemberAndIsDefaultTrue(member);
    }

    // 배송지 등록
    public void addAddress(String recipient, Address address, boolean setAsDefault) {

        Member member = getCurrentMember();

        // 주소 개수 제한
        long count = memberAddressRepository.countByMember(member);
        if (count >= 5) {
            throw new CustomException(ErrorCode.ADDRESS_LIMIT_EXCEEDED);
        }

        // 첫 주소면 무조건 기본배송지
        boolean isFirstAddress = (count == 0);

        boolean makeDefault = isFirstAddress || setAsDefault;

        // 기본배송지로 설정할 경우 기존 기본배송지 전부 해제
        if (makeDefault) {
            memberAddressRepository.clearDefaultByMember(member);
        }

        // 주소 저장
        MemberAddress newAddress = MemberAddress.builder()
                .member(member)
                .recipient(recipient)
                .address(address)
                .isDefault(makeDefault) // 첫 주소면 자동 기본설정
                .build();

        memberAddressRepository.save(newAddress);
    }

    // 배송지 수정
    public void updateAddress(Long addressId,
                              String recipient,
                              Address address,
                              boolean setAsDefault) {

        Member member = getCurrentMember();

        MemberAddress addr = memberAddressRepository.findByIdAndMember(addressId, member)
                .orElseThrow(() -> new CustomException(ErrorCode.ADDRESS_NOT_FOUND));

        // 1. 주소 / 수령인 수정
        addr.update(recipient, address);

        // 2. 기본 배송지로 설정 요청이 있는 경우만 처리
        if (setAsDefault && !addr.isDefault()) {

            // 기존 기본 배송지 해제
            memberAddressRepository.findByMemberAndIsDefaultTrue(member)
                    .ifPresent(a -> a.setDefault(false));

            // 현재 주소를 기본 배송지로 설정
            addr.setDefault(true);
        }
    }


    // 배송지 삭제
    public void deleteAddress(Long addressId) {

        Member member = getCurrentMember();

        MemberAddress addr = memberAddressRepository.findByIdAndMember(addressId, member)
                .orElseThrow(() -> new CustomException(ErrorCode.ADDRESS_NOT_FOUND));

        boolean wasDefault = addr.isDefault();

        memberAddressRepository.delete(addr);

        // 기본 배송지 삭제 시 → 다른 배송지 중 하나를 기본으로 설정
        if (wasDefault) {
            List<MemberAddress> others = memberAddressRepository.findByMemberOrderByIsDefaultDescCreatedAtDesc(member);

            if (!others.isEmpty()) {
                MemberAddress nextDefault = others.get(0);
                nextDefault.setDefault(true);
            }
        }
    }

    // 기본 배송지 설정
    public void setDefaultAddress(Long addressId) {

        Member member = getCurrentMember();

        MemberAddress addr = memberAddressRepository.findByIdAndMember(addressId, member)
                .orElseThrow(() -> new CustomException(ErrorCode.ADDRESS_NOT_FOUND));


        // 이미 기본 배송지면 아무 것도 하지 않음
        if (addr.isDefault()) {
            return;
        }
        // 기존 기본 배송지 해제
        memberAddressRepository.findByMemberAndIsDefaultTrue(member)
                .ifPresent(a -> a.setDefault(false));

        // 새로운 기본 배송지 설정
        addr.setDefault(true);
    }

    // 남은 금액 계산
    public long getNextGradeRemaining(Member member) {

        long totalPaid = orderRepository.sumPaidTotalPrice(member.getId());

        // ✅ 계산용 현재 등급
        MemberGrade grade = MemberGrade.calculateByTotal(totalPaid);

        int target = grade.getNextTarget();

        // VIP는 다음 등급 없음
        if (target == -1) return 0;

        long remaining = target - totalPaid;
        return Math.max(remaining, 0);
    }

    public int getNextGradeProgress(Member member) {

        long totalPaid = orderRepository.sumPaidTotalPrice(member.getId());

        // ✅ 계산용 현재 등급
        MemberGrade grade = MemberGrade.calculateByTotal(totalPaid);

        // VIP는 항상 100%
        if (grade == MemberGrade.VIP) return 100;

        long base = grade.getBaseAmount();     // 현재 등급 시작점
        long target = grade.getNextTarget();   // 다음 등급 기준점

        double progress = ((double) (totalPaid - base) / (target - base)) * 100;

        return (int) Math.min(Math.max(progress, 0), 100);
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
