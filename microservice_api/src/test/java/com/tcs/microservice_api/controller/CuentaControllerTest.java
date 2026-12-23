package com.tcs.microservice_api.controller;

import com.tcs.microservice_api.dto.CuentaDTO;
import com.tcs.microservice_api.service.ICuentaService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuentaControllerTest {
    @Mock
    private ICuentaService cuentaService;

    @InjectMocks
    private CuentaController controller;

    @Test
    void getAccountReturnsServiceResult() {
        CuentaDTO account = CuentaDTO.builder().numeroCuenta("ACC-1").build();
        when(cuentaService.obtenerCuentaPorNumero("ACC-1")).thenReturn(Optional.of(account));

        var response = controller.obtenerCuentaPorNumero("ACC-1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(account, response.getBody());
    }

    @Test
    void deleteAccountReturnsNoContent() {
        var response = controller.eliminarCuenta("ACC-1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(cuentaService).eliminarCuenta("ACC-1");
    }
}