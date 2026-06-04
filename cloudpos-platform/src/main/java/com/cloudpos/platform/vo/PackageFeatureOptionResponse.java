package com.cloudpos.platform.vo;

import lombok.Builder;
import lombok.Data;

/**
 * Selectable package feature option exposed to the platform console.
 */
@Data
@Builder
public class PackageFeatureOptionResponse {

    private String code;
    private String label;
}
