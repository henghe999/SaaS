package com.cloudpos.merchant.service.impl;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cloudpos.merchant.entity.MemberEntity;
import com.cloudpos.merchant.mapper.CouponMapper;
import com.cloudpos.merchant.mapper.CouponTemplateMapper;
import com.cloudpos.merchant.mapper.MemberMapper;
import com.cloudpos.merchant.vo.MemberCouponResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CouponTemplateServiceImplTest {

    @Mock
    private CouponMapper couponMapper;
    @Mock
    private MemberMapper memberMapper;
    @Mock
    private CouponTemplateMapper couponTemplateMapper;

    @InjectMocks
    private CouponTemplateServiceImpl couponTemplateService;

    @Test
    void shouldReturnEmptyListWhenMemberHasNoCoupons() {
        MemberEntity member = new MemberEntity();
        member.setId(1L);

        when(memberMapper.selectById(1L)).thenReturn(member);
        when(couponMapper.selectList(any())).thenReturn(List.of());

        List<MemberCouponResponse> result = couponTemplateService.listMemberCoupons(1L, null);

        assertTrue(result.isEmpty());
    }
}
