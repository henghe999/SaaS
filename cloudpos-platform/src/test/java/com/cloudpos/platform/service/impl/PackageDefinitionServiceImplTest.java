package com.cloudpos.platform.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.cloudpos.common.exception.BusinessException;
import com.cloudpos.platform.dto.PackageDefinitionSaveRequest;
import com.cloudpos.platform.entity.PackageDefinitionEntity;
import com.cloudpos.platform.mapper.PackageDefinitionMapper;
import com.cloudpos.platform.mapper.TenantSubscriptionMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class PackageDefinitionServiceImplTest {

    @Mock
    private PackageDefinitionMapper packageDefinitionMapper;
    @Mock
    private TenantSubscriptionMapper tenantSubscriptionMapper;

    @InjectMocks
    private PackageDefinitionServiceImpl packageDefinitionService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(packageDefinitionService, "baseMapper", packageDefinitionMapper);
    }

    @Test
    void shouldNormalizePackageCodeWhenCreatingPackage() {
        when(packageDefinitionMapper.selectCount(any())).thenReturn(0L, 0L);
        when(packageDefinitionMapper.insert(any(PackageDefinitionEntity.class))).thenAnswer(invocation -> {
            PackageDefinitionEntity entity = invocation.getArgument(0);
            entity.setId(9L);
            return 1;
        });

        PackageDefinitionEntity result = packageDefinitionService.create(createRequest(" Trial ", 9));

        assertEquals("trial", result.getPackageCode());
    }

    @Test
    void shouldRejectDuplicatedSortOrderWhenCreatingPackage() {
        when(packageDefinitionMapper.selectCount(any())).thenReturn(0L, 1L);

        assertThrows(BusinessException.class, () -> packageDefinitionService.create(createRequest("trial", 1)));
    }

    private PackageDefinitionSaveRequest createRequest(String packageCode, int sortOrder) {
        PackageDefinitionSaveRequest request = new PackageDefinitionSaveRequest();
        request.setPackageName("体验版");
        request.setPackageCode(packageCode);
        request.setPackagePrice(new BigDecimal("99.00"));
        request.setFeatureCodes(List.of("product_management", "pos_checkout", "pos_shift"));
        request.setSortOrder(sortOrder);
        request.setStatus(1);
        return request;
    }
}
