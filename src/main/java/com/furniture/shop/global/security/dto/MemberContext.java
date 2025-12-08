package com.furniture.shop.global.security.dto;

import com.furniture.shop.member.entity.Member;
import com.furniture.shop.member.entity.MemberGrade;
import com.furniture.shop.member.entity.MemberRole;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

@Getter
public class MemberContext implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;
    private Long id;
    private String email;
    private String nickname;
    //private String name;
    //private String phone;
    //private MemberGrade grade;
    private MemberRole role;

    public MemberContext(Member member) { // 엔티티 -> 디티오 변환
        this.id = member.getId();
        this.email = member.getEmail();
        this.nickname = member.getNickname();
        //this.name = member.getName();
        //this.phone = member.getPhone();
        //this.grade = member.getGrade();
        this.role = member.getRole();




    }
}
