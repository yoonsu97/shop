package com.furniture.shop.member.mapper;

import com.furniture.shop.member.dto.request.SignupRequestDto;
import com.furniture.shop.member.entity.Member;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

//StudentMapper.java
//@Mapper를 이용하여 mapper임을 알려주고, MapStruct를 이용해 코드를 generate해야 함을 알려준다.
//componentModel="spring"을 통해서 spring container에 Bean으로 등록 해 준다.
//unmappedTargetPolicy IGNORE 만약, target class에 매핑되지 않는 필드가 있으면, null로 넣게 되고, 따로 report하지 않는다.
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MemberMapper {
    Member toEntity(SignupRequestDto dto);
    /**
     * SignupRequestDto → Member 기본 변환
     *
     * - password는 평문 상태 그대로 들어오므로
     *   Service에서 반드시 passwordEncoder.encode() 후 설정해야 함.
     *
     * - grade/role 기본값도 Service에서 설정해야 한다.
     */

    /**
     * [MemberMapper]
     * - Member 관련 DTO ↔ Entity 변환을 자동 처리하는 MapStruct 매퍼 인터페이스.
     *
     * [componentModel = "spring"]
     * - MapStruct가 구현체를 자동 생성하고 스프링 빈으로 등록해줌.
     *   → Service 계층에서 DI(의존성 주입)로 사용 가능.
     *
     * [unmappedTargetPolicy = ReportingPolicy.IGNORE]
     * - DTO에 없는 필드(grade, role, createdAt 등)가 엔티티에 있어도
     *   매핑 누락 경고를 무시한다.
     *   → 우리가 Service에서 따로 설정할 예정이므로 무시해도 됨.
     *
     * [중요]
     * - MapStruct는 단순한 필드 복사만 한다.
     * - 비밀번호 암호화, Role 기본값, Grade 기본값 같은 비즈니스 로직은
     *   절대 Mapper에서 처리하지 않는다.
     * - 그런 로직은 반드시 Service에서 처리해야 한다.
     */
}
