package com.cloudpos.merchant.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cloudpos.merchant.service.ProductService;
import com.cloudpos.merchant.vo.ProductImportResult;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new ProductController(productService)).build();
    }

    @Test
    void shouldImportProducts() throws Exception {
        ProductImportResult result = ProductImportResult.builder()
            .totalCount(2)
            .successCount(2)
            .build();
        when(productService.importProducts(any())).thenReturn(result);

        MockMultipartFile file = new MockMultipartFile(
            "file",
            "products.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            new ByteArrayInputStream("demo".getBytes())
        );

        mockMvc.perform(multipart("/api/product/import").file(file))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.totalCount").value(2))
            .andExpect(jsonPath("$.data.successCount").value(2));
    }

    @Test
    void shouldDownloadImportTemplate() throws Exception {
        mockMvc.perform(get("/api/product/import-template"))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-disposition",
                org.hamcrest.Matchers.containsString("cloudpos-product-import-template.xlsx")));
    }
}
