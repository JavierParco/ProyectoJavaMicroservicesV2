package com.tcs.microservice_api.controller;

import com.tcs.microservice_api.exception.InvalidInputException;
import com.tcs.microservice_api.service.IMovimientoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class ReporteControllerTest {
    @Mock
    private IMovimientoService movimientoService;

    @InjectMocks
    private ReporteController controller;

    @Test
    void rejectsDateRangeInReverseOrder() {
        assertThrows(InvalidInputException.class, () -> controller.generarReporte(
                "CLI-1", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 1, 1)));

        verifyNoInteractions(movimientoService);
    }
}