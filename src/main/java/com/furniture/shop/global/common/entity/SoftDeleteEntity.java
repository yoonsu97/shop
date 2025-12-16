package com.furniture.shop.global.common.entity;

import com.furniture.shop.global.common.exception.CustomException;
import com.furniture.shop.global.common.exception.ErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@MappedSuperclass
public abstract class SoftDeleteEntity extends BaseTimeEntity {
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }

    /**
     * 공통 Soft Delete 처리
     *
     * 실제로 DB에서 레코드를 삭제하지 않고 deletedAt 필드에
     * 현재 시간을 기록해 논리적으로 삭제된 상태로 만든다.
     * 탈퇴, 숨김 처리 등 데이터 보존이 필요한 엔티티에서 사용된다.
     */
    protected void markAsDeleted() {
        if (isDeleted()) {
            throw new CustomException(ErrorCode.ALREADY_DELETED_MEMBER);
        }
        this.deletedAt = LocalDateTime.now();
    }

    /**
     * 삭제 여부 확인
     *
     * deletedAt 값이 null이 아니면 이미 논리 삭제된 상태로 판단한다.
     * 서비스/도메인 로직에서 데이터 접근 제한 시 사용된다.
     */
    protected void restore() {
        if (!isDeleted()) {
            throw new CustomException(ErrorCode.NOT_DELETED_MEMBER);
        }
        this.deletedAt = null;
    }

    /**
    ❗ "is_deleted" 를 엔티티 필드로 쓰는 건 권장 ❌

    (SoftDelete는 boolean이 아니라 시간 기록이 필요해서)

    ✔ DB 컬럼명을 "is_deleted" 로 쓰는 것은 가능

    → @Column(name = "is_deleted") 로 해결됨

    ✔ 엔티티는 deletedAt 유지해야 한다

    → SoftDelete의 핵심이기 때문
     */
}
