package com.furniture.shop.member.controller;

import com.furniture.shop.global.vo.Address;
import com.furniture.shop.member.dto.request.AddressRequestDto;
import com.furniture.shop.member.entity.MemberAddress;
import com.furniture.shop.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/mypage/api/addresses")
public class MemberAddressController {

    private final MemberService memberService;

    // 내 배송지 전체 조회
    @GetMapping
    public ResponseEntity<List<MemberAddress>> getMyAddresses() {
        List<MemberAddress> addresses = memberService.getMyAddresses();
        return ResponseEntity.ok(addresses);
    }

    @PostMapping
    public ResponseEntity<Void> address(@RequestBody AddressRequestDto dto) {
        Address address = new Address();
        address.setZipcode(dto.getZipcode());
        address.setAddress1(dto.getAddress1());
        address.setAddress2(dto.getAddress2());
        address.setPhone(dto.getPhone());

        memberService.addAddress(
                dto.getRecipient(),
                address,
                dto.isSetAsDefault()
        );

        return ResponseEntity.created(URI.create("/mypage")).build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> updateAddress(@PathVariable Long id,
                                              @RequestBody AddressRequestDto dto) {

        Address address = new Address();
        address.setZipcode(dto.getZipcode());
        address.setAddress1(dto.getAddress1());
        address.setAddress2(dto.getAddress2());
        address.setPhone(dto.getPhone());

        memberService.updateAddress(
                id,
                dto.getRecipient(),
                address,
                dto.isSetAsDefault()
        );

        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long id) {

        memberService.deleteAddress(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/default")
    public ResponseEntity<Void> setDefaultAddress(@PathVariable Long id) {

        memberService.setDefaultAddress(id);
        return ResponseEntity.ok().build();
    }
}
