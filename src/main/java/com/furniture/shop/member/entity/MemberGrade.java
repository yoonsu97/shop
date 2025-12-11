package com.furniture.shop.member.entity;

public enum MemberGrade {

    BRONZE("브론즈", 300_000),
    SILVER("실버", 1_000_000),
    GOLD("골드", 3_000_000),
    VIP("VIP", -1); // -1이면 다음 등급 없음

    private final String korName;
    private final int nextTarget;  // 다음 등급까지 필요한 금액의 기준점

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

    public static MemberGrade gradeByTotal(long price) {
        if (price >= 3_000_000) return VIP;
        if (price >= 1_000_000) return GOLD;
        if (price >= 300_000) return SILVER;
        return BRONZE;
    }
}

