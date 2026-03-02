package com.example.cloudjob4serviceproductmanagement.product.controller;

import com.example.cloudjob4serviceproductmanagement.product.entity.FinancialProduct;
import com.example.cloudjob4serviceproductmanagement.product.service.FinancialProductDataService;
import com.example.cloudjob4serviceproductmanagement.product.vo.ResponseVo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class FinacialProductDataControllerTest {

    @InjectMocks
    private FinacialProductDataController finacialProductDataController;

    @Mock
    private FinancialProductDataService financialProductService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testUpdateProductSuccess() {
        // Arrange
        Integer id = 1;
        FinancialProduct productData = new FinancialProduct();
        productData.setId(id);
        productData.setPrdName("Test Product");

        // Mock the service call
        doNothing().when(financialProductService).updateById(productData);

        // Act
        ResponseEntity<ResponseVo> response = finacialProductDataController.update(id, productData);

        // Assert
        assertEquals(ResponseEntity.class, response.getClass());
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(productData, response.getBody().getData());
        verify(financialProductService, times(1)).updateById(productData);
    }

    @Test
    public void testUpdateProductThrowsException() {
        // Arrange
        Integer id = 1;
        FinancialProduct productData = new FinancialProduct();
        productData.setId(id);
        productData.setPrdName("Test Product");

        // Mock the service to throw an exception
        doThrow(new RuntimeException("Update failed")).when(financialProductService).updateById(productData);

        // Act
        ResponseEntity<ResponseVo> response = finacialProductDataController.update(id, productData);

        // Assert
        assertEquals(ResponseEntity.class, response.getClass());
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("500", response.getBody().getCode());
        verify(financialProductService, times(1)).updateById(productData);
    }
}
