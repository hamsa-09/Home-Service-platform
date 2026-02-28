package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.ServiceSummaryDto;
import com.hashedin.huSpark.service.CatalogService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class CatalogControllerTest {

    @Mock
    private CatalogService catalogService;

    @InjectMocks
    private CatalogController catalogController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testList_returnPage() {
        ServiceSummaryDto s = new ServiceSummaryDto();
        s.setId(1L);
        s.setTitle("S1");
        when(catalogService.listServices(null, PageRequest.of(0,10), null)).thenReturn(new PageImpl<>(List.of(s)));

        ResponseEntity<?> resp = catalogController.list(0,10,null,null);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    @Test
    void testGetService_returnsOk() {
        ServiceSummaryDto s = new ServiceSummaryDto();
        s.setId(2L);
        s.setTitle("S2");
        when(catalogService.getService(2L)).thenReturn(null);

        ResponseEntity<?> resp = catalogController.get(2L);
        // controller delegates to service; because we returned null, body is null but status is OK
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }
}
