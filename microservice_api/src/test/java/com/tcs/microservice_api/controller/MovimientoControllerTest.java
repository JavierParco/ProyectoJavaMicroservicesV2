package com.tcs.microservice_api.controller;

import com.tcs.microservice_api.dto.MovimientoDTO;
import com.tcs.microservice_api.dto.MovimientoRequestDTO;
import com.tcs.microservice_api.entity.TipoMovimiento;
import com.tcs.microservice_api.service.IMovimientoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoControllerTest {
    @Mock
    private IMovimientoService movimientoService;

    @InjectMocks
    private MovimientoController controller;

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void registerMovementReturnsCreatedLocation() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/movimientos");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        MovimientoRequestDTO input = MovimientoRequestDTO.builder()
                .numeroCuenta("ACC-1").tipoMovimiento(TipoMovimiento.CREDITO).valor(BigDecimal.TEN).build();
        MovimientoDTO saved = MovimientoDTO.builder().id(12L).build();
        when(movimientoService.registrarMovimiento(input)).thenReturn(saved);

        var response = controller.registrarMovimiento(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("/movimientos/12", response.getHeaders().getLocation().getPath());
        assertSame(saved, response.getBody());
    }

    @Test
    void getMissingMovementReturnsNotFound() {
        when(movimientoService.obtenerMovimientoPorId(99L)).thenReturn(Optional.empty());

        var response = controller.obtenerMovimientoPorId(99L);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }
}