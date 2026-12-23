package com.tcs.microservice_api.service;

import com.tcs.microservice_api.dto.ClienteDTO;
import com.tcs.microservice_api.entity.Cliente;
import com.tcs.microservice_api.exception.DuplicateResourceException;
import com.tcs.microservice_api.repository.ClienteRepository;
import com.tcs.microservice_api.repository.PersonaRepository;
import com.tcs.microservice_api.service.Impl.ClienteServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {
    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PersonaRepository personaRepository;

    @InjectMocks
    private ClienteServiceImpl service;

    @Test
    void createClientPersistsAndMasksPasswordInResponse() {
        ClienteDTO input = ClienteDTO.builder()
                .nombre("Ana").identificacion("ID-1").clienteId("CLI-1")
                .contrasena("secret").build();
        when(clienteRepository.findByClienteId("CLI-1")).thenReturn(Optional.empty());
        when(personaRepository.findByIdentificacion("ID-1")).thenReturn(Optional.empty());
        when(clienteRepository.save(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente client = invocation.getArgument(0);
            client.setId(5L);
            return client;
        });

        ClienteDTO response = service.crearCliente(input);

        assertEquals(5L, response.getId());
        assertEquals("********", response.getContrasena());
        verify(clienteRepository).save(any(Cliente.class));
    }

    @Test
    void createDuplicateBusinessIdIsRejectedBeforeSave() {
        ClienteDTO input = ClienteDTO.builder().clienteId("CLI-1").identificacion("ID-1").build();
        when(clienteRepository.findByClienteId("CLI-1")).thenReturn(Optional.of(Cliente.builder().build()));

        assertThrows(DuplicateResourceException.class, () -> service.crearCliente(input));

        verify(clienteRepository, never()).save(any(Cliente.class));
    }
}