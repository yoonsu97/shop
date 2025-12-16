package com.furniture.shop.global.common.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // ------------------------------
    // 400 BAD REQUEST (요청 잘못됨)
    // ------------------------------
    EMAIL_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "이미 사용 중인 이메일입니다."),
    PHONE_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "이미 사용 중인 전화번호입니다."),
    NICKNAME_ALREADY_EXISTS(HttpStatus.BAD_REQUEST, "이미 사용 중인 닉네임입니다."),
    SAME_NICKNAME(HttpStatus.BAD_REQUEST, "현재 사용 중인 닉네임입니다."),

    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "비밀번호가 일치하지 않습니다."),
    PASSWORD_NOT_MATCH(HttpStatus.BAD_REQUEST, "새 비밀번호와 확인 비밀번호가 일치하지 않습니다."),
    SAME_PASSWORD(HttpStatus.BAD_REQUEST, "새 비밀번호가 현재 비밀번호와 같습니다."),

    INVALID_INPUT(HttpStatus.BAD_REQUEST, "입력값이 올바르지 않습니다."),
    ADDRESS_INCOMPLETE(HttpStatus.BAD_REQUEST, "주소 정보가 충분하지 않습니다."),
    DEFAULT_ADDRESS_REQUIRED(HttpStatus.BAD_REQUEST, "기본 배송지를 설정해야 합니다."),
    ADDRESS_LIMIT_EXCEEDED(HttpStatus.BAD_REQUEST, "배송지는 최대 5개까지 등록할 수 있습니다."),

    DELETED_MEMBER(HttpStatus.BAD_REQUEST, "탈퇴한 회원입니다."),
    LOGIN_FAILED(HttpStatus.BAD_REQUEST, "아이디 또는 비밀번호가 올바르지 않습니다."),

    INVALID_CATEGORY_REQUEST(HttpStatus.BAD_REQUEST, "잘못된 카테고리 요청입니다."),
    MAIN_CATEGORY_NAME_REQUIRED(HttpStatus.BAD_REQUEST, "대분류명을 입력해야 합니다."),
    SUB_CATEGORY_NAME_REQUIRED(HttpStatus.BAD_REQUEST, "소분류명을 입력해야 합니다."),

    // ------------------------------
    // 401 UNAUTHORIZED (인증 실패)
    // ------------------------------
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증이 필요합니다."),

    // ------------------------------
    // 403 FORBIDDEN (인가 실패)
    // ------------------------------
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),

    // ------------------------------
    // 404 NOT FOUND (존재하지 않는 리소스)
    // ------------------------------
    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND, "회원을 찾을 수 없습니다."),
    ADDRESS_NOT_FOUND(HttpStatus.NOT_FOUND, "배송지를 찾을 수 없습니다."),
    CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "카테고리를 찾을 수 없습니다."),
    PARENT_CATEGORY_NOT_FOUND(HttpStatus.NOT_FOUND, "부모 카테고리를 찾을 수 없습니다."),

    // ------------------------------
    // 409 CONFLICT (데이터 충돌)
    // ------------------------------
    DUPLICATE_MAIN_CATEGORY(HttpStatus.CONFLICT, "이미 존재하는 대분류명입니다."),
    DUPLICATE_SUB_CATEGORY(HttpStatus.CONFLICT, "이미 존재하는 소분류명입니다."),
    EMAIL_VERIFICATION_FAILED(HttpStatus.CONFLICT, "이메일 인증에 실패했습니다."),
    REFRESH_TOKEN_EXPIRED(HttpStatus.CONFLICT, "리프레시 토큰이 만료되었습니다."),

    CATEGORY_HAS_PRODUCTS(HttpStatus.CONFLICT, "상품이 등록된 카테고리는 삭제할 수 없습니다.");

    private final HttpStatus httpStatus;
    private final String message;
}
