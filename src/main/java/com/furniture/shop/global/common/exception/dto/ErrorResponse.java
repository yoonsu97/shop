package com.furniture.shop.global.common.exception.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * [ErrorResponse]
 * - 모든 예외 응답을 동일한 형식으로 통일
 * - status: HTTP 상태코드 숫자
 * - error: ErrorCode enum 이름
 * - message: 사용자에게 보여줄 메시지
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private int status; // HTTP 코드 (예: 400, 404)
    private String error; // 에러 코드 이름
    private String message; // 사용자에게 보여줄 메시지
}