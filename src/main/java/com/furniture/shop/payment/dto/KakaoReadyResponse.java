package com.furniture.shop.payment.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KakaoReadyResponse {
    private String tid;                    // 카카오 결제 고유번호
    private String next_redirect_pc_url;   // 결제창 URL
}
