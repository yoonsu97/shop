package com.furniture.shop.global.common.exception;

import lombok.Getter;

@Getter
public class CustomException extends RuntimeException {

    private final ErrorCode errorCode;

    public CustomException(ErrorCode errorCode) {
        super(errorCode.getMessage()); // 부모(RuntimeException) 메시지 설정
        this.errorCode = errorCode;
    }

    /**
     * [CustomException]
     * - 비즈니스 로직에서 던지는 공용 예외 클래스
     * - ErrorCode만 넘기면 응답 형태까지 통일되므로 유지보수 쉬움
     *
     * [실무 기준]
     * - RuntimeException 기반으로 만들어야 트랜잭션 롤백이 자동으로 적용됨
     */
}
