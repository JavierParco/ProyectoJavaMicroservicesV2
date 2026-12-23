package com.tcs.microservice_api.service;

import com.tcs.microservice_api.dto.MovimientoRequestDTO;
import com.tcs.microservice_api.entity.Cuenta;
import com.tcs.microservice_api.entity.Movimiento;
import com.tcs.microservice_api.entity.TipoMovimiento;
import com.tcs.microservice_api.exception.SaldoInsuficienteException;
import com.tcs.microservice_api.repository.ClienteRepository;
import com.tcs.microservice_api.repository.CuentaRepository;
import com.tcs.microservice_api.repository.MovimientoRepository;
import com.tcs.microservice_api.service.Impl.MovimientoServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceImplTest {
    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private MovimientoServiceImpl service;

    @Test
    void creditUpdatesAndPersistsAccountBalance() {
        Cuenta account = Cuenta.builder().id(4L).numeroCuenta("ACC-1").saldoActual(new BigDecimal("100.00"))
                .estado(true).build();
        MovimientoRequestDTO request = MovimientoRequestDTO.builder().numeroCuenta("ACC-1")
                .tipoMovimiento(TipoMovimiento.CREDITO).valor(new BigDecimal("25.00")).build();
        when(cuentaRepository.findByNumeroCuentaForUpdate("ACC-1")).thenReturn(Optional.of(account));
        when(movimientoRepository.save(any(Movimiento.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.registrarMovimiento(request);

        assertEquals(new BigDecimal("125.00"), account.getSaldoActual());
        assertEquals(new BigDecimal("125.00"), response.getSaldoPostMovimiento());
        verify(cuentaRepository).findByNumeroCuentaForUpdate("ACC-1");
        verify(cuentaRepository).save(account);
        verify(movimientoRepository).save(any(Movimiento.class));
    }

    @Test
    void debitAboveAvailableBalanceDoesNotPersistChanges() {
        Cuenta account = Cuenta.builder().id(4L).numeroCuenta("ACC-1").saldoActual(new BigDecimal("10.00"))
                .estado(true).build();
        MovimientoRequestDTO request = MovimientoRequestDTO.builder().numeroCuenta("ACC-1")
                .tipoMovimiento(TipoMovimiento.DEBITO).valor(new BigDecimal("20.00")).build();
        when(cuentaRepository.findByNumeroCuentaForUpdate("ACC-1")).thenReturn(Optional.of(account));
        when(movimientoRepository.sumByCuentaAndTipoAndFechaRange(any(), any(), any(), any()))
                .thenReturn(BigDecimal.ZERO);

        assertThrows(SaldoInsuficienteException.class, () -> service.registrarMovimiento(request));

        assertEquals(new BigDecimal("10.00"), account.getSaldoActual());
        verify(cuentaRepository, never()).save(any(Cuenta.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }

    @Test
    void debitExceedingDailyLimitDoesNotPersistChanges() {
        Cuenta account = Cuenta.builder().id(4L).numeroCuenta("ACC-1").saldoActual(new BigDecimal("2000.00"))
                .estado(true).build();
        MovimientoRequestDTO request = MovimientoRequestDTO.builder().numeroCuenta("ACC-1")
                .tipoMovimiento(TipoMovimiento.DEBITO).valor(new BigDecimal("101.00")).build();
        when(cuentaRepository.findByNumeroCuentaForUpdate("ACC-1")).thenReturn(Optional.of(account));
        when(movimientoRepository.sumByCuentaAndTipoAndFechaRange(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("900.00"));

        assertThrows(SaldoInsuficienteException.class, () -> service.registrarMovimiento(request));

        assertEquals(new BigDecimal("2000.00"), account.getSaldoActual());
        verify(cuentaRepository, never()).save(any(Cuenta.class));
        verify(movimientoRepository, never()).save(any(Movimiento.class));
    }
}