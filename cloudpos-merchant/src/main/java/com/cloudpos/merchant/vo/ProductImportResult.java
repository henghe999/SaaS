package com.cloudpos.merchant.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductImportResult {

    private Integer totalCount;
    private Integer successCount;
}
