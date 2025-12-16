package com.furniture.shop.member.entity;

public enum MemberGrade {

    BRONZE("브론즈", 300_000),
    SILVER("실버", 1_000_000),
    GOLD("골드", 3_000_000),
    VIP("VIP", -1); // -1이면 다음 등급 없음

    private final String korName;
    private final int nextTarget;  // 다음 등급까지 필요한 누적 금액 기준

    MemberGrade(String korName, int nextTarget) {
        this.korName = korName;
        this.nextTarget = nextTarget;
    }

    public String getKorName() {
        return korName;
    }

    public int getNextTarget() {
        return nextTarget;
    }

    /**
     * ✅ 총 결제 금액 기준으로 "현재 등급" 계산
     */
    public static MemberGrade calculateByTotal(long totalPaid) {
        if (totalPaid >= GOLD.nextTarget) return VIP;
        if (totalPaid >= SILVER.nextTarget) return GOLD;
        if (totalPaid >= BRONZE.nextTarget) return SILVER;
        return BRONZE;
    }

    /**
     * ✅ 현재 등급의 시작 기준 금액
     * (진행도 / 초과금액 계산용)
     */
    public long getBaseAmount() {
        return switch (this) {
            case BRONZE -> 0;
            case SILVER -> BRONZE.nextTarget;
            case GOLD -> SILVER.nextTarget;
            case VIP -> GOLD.nextTarget;
        };
    }
}