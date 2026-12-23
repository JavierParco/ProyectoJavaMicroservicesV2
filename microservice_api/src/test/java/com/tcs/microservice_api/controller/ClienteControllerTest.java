package com.tcs.microservice_api.controller;

import com.tcs.microservice_api.dto.ClienteDTO;
import com.tcs.microservice_api.service.IClienteService;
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

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteControllerTest {
    @Mock
    private IClienteService clienteService;

    @InjectMocks
    private ClienteController controller;

    @AfterEach
    void clearRequestContext() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void createClientReturnsCreatedLocation() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/clientes");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        ClienteDTO input = ClienteDTO.builder().clienteId("CLI-1").build();
        ClienteDTO saved = ClienteDTO.builder().id(7L).clienteId("CLI-1").build();
        when(clienteService.crearCliente(input)).thenReturn(saved);

        var response = controller.crearCliente(input);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("/clientes/CLI-1", response.getHeaders().getLocation().getPath());
        assertSame(saved, response.getBody());
    }

    @Test
    void getMissingClientReturnsNotFound() {
        when(clienteService.obtenerClientePorClienteId("missing")).thenReturn(Optional.empty());

        var response = controller.obtenerClientePorClienteId("missing");

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(clienteService).obtenerClientePorClienteId("missing");
    }
}