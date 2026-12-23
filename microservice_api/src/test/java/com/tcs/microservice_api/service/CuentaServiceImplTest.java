package com.tcs.microservice_api.service;

import com.tcs.microservice_api.dto.CuentaDTO;
import com.tcs.microservice_api.entity.Cliente;
import com.tcs.microservice_api.entity.Cuenta;
import com.tcs.microservice_api.entity.TipoCuenta;
import com.tcs.microservice_api.exception.ResourceNotFoundException;
import com.tcs.microservice_api.repository.ClienteRepository;
import com.tcs.microservice_api.repository.CuentaRepository;
import com.tcs.microservice_api.service.Impl.CuentaServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuentaServiceImplTest {
    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private CuentaServiceImpl service;

    @Test
    void createAccountInitializesCurrentBalanceFromOpeningBalance() {
        Cliente client = Cliente.builder().id(3L).clienteId("CLI-1").build();
        CuentaDTO input = CuentaDTO.builder().numeroCuenta("ACC-1").tipoCuenta(TipoCuenta.AHORRO)
                .saldoInicial(new BigDecimal("250.00")).clienteId("CLI-1").build();
        when(clienteRepository.findByClienteId("CLI-1")).thenReturn(Optional.of(client));
        when(cuentaRepository.findByNumeroCuenta("ACC-1")).thenReturn(Optional.empty());
        when(cuentaRepository.save(any(Cuenta.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CuentaDTO response = service.crearCuenta(input);

        assertEquals(new BigDecimal("250.00"), response.getSaldoActual());
        assertEquals("CLI-1", response.getClienteId());
        verify(cuentaRepository).save(any(Cuenta.class));
    }

    @Test
    void createAccountForUnknownClientIsRejected() {
        CuentaDTO input = CuentaDTO.builder().numeroCuenta("ACC-1").clienteId("missing").build();
        when(clienteRepository.findByClienteId("missing")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.crearCuenta(input));
    }
}