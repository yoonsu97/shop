package com.furniture.shop.global.common.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.furniture.shop.global.common.exception.dto.ErrorResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * [GlobalExceptionHandler]
 * - ControllerAdvice를 사용하여 전체 API 예외를 한곳에서 관리
 * - 각 예외 타입에 맞춘 @ExceptionHandler 추가 가능
 * - 일관된 JSON 형태로 오류 응답 제공
 *
 * [실무 기준]
 * - CustomException은 예상된 비즈니스 오류
 * - 그 외 Exception은 서버 오류 → 500 처리
 */
//@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * CustomException 발생 시 잡아서 ErrorResponse로 변환
     */
    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleCustomException(CustomException ex) {

        ErrorCode errorCode = ex.getErrorCode();

        ErrorResponse response = ErrorResponse.builder()
                .status(errorCode.getHttpStatus().value())
                .error(errorCode.name())
                .message(errorCode.getMessage())
                .build();

        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    /**
     * 예측하지 못한 모든 예외 처리 (서버 오류)
     * 실무에서 반드시 필요함 (내부 에러 노출 방지)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {

        ErrorResponse response = ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("INTERNAL_SERVER_ERROR")
                .message("서버 오류가 발생했습니다.")
                .build();

        ex.printStackTrace(); // [DEBUG] 개발 단계에서만

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}