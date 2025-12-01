package com.furniture.shop.member.mapper;

import com.furniture.shop.member.dto.request.SignupRequestDto;
import com.furniture.shop.member.entity.Member;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-30T05:15:18+0900",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.8 (Oracle Corporation)"
)
@Component
public class MemberMapperImpl implements MemberMapper {

    @Override
    public Member toEntity(SignupRequestDto dto) {
        if ( dto == null ) {
            return null;
        }

        Member.MemberBuilder member = Member.builder();

        member.nickname( dto.getNickname() );
        member.password( dto.getPassword() );
        member.name( dto.getName() );
        member.email( dto.getEmail() );
        member.phone( dto.getPhone() );

        return member.build();
    }
}
