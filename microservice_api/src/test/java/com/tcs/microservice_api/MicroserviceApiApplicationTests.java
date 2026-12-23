package com.tcs.microservice_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MicroserviceApiApplicationTests {
	@Autowired
	private MockMvc mockMvc;

	@Test
	void createClientPersistsAndCanBeRetrievedOverHttp() throws Exception {
		mockMvc.perform(post("/clientes")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "nombre": "Ana Perez",
							  "genero": "Femenino",
							  "edad": 30,
							  "identificacion": "INT-CLIENT-001",
							  "direccion": "Calle 1",
							  "telefono": "0991111111",
							  "clienteId": "INT-CLI-001",
							  "contrasena": "secreto",
							  "estado": true
							}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.clienteId").value("INT-CLI-001"))
				.andExpect(jsonPath("$.contrasena").value("********"));

		mockMvc.perform(get("/clientes/INT-CLI-001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nombre").value("Ana Perez"));
	}

	@Test
	void createAccountAndCreditMovementUpdatesPersistedBalance() throws Exception {
		createClient("INT-CLI-002", "INT-CLIENT-002");

		mockMvc.perform(post("/cuentas")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "numeroCuenta": "INT-ACC-002",
							  "tipoCuenta": "AHORRO",
							  "saldoInicial": 100.00,
							  "estado": true,
							  "clienteId": "INT-CLI-002"
							}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.saldoActual").value(100.00));

		mockMvc.perform(post("/movimientos")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "numeroCuenta": "INT-ACC-002",
							  "tipoMovimiento": "CREDITO",
							  "valor": 25.00
							}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.saldoPostMovimiento").value(125.00));

		mockMvc.perform(post("/movimientos")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "numeroCuenta": "INT-ACC-002",
							  "tipoMovimiento": "DEBITO",
							  "valor": 20.00
							}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.saldoPostMovimiento").value(105.00));

		mockMvc.perform(post("/movimientos")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "numeroCuenta": "INT-ACC-002",
							  "tipoMovimiento": "DEBITO",
							  "valor": 10.00
							}
							"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.saldoPostMovimiento").value(95.00));

		mockMvc.perform(post("/movimientos")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "numeroCuenta": "INT-ACC-002",
							  "tipoMovimiento": "DEBITO",
							  "valor": 980.00
							}
							"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/cuentas/INT-ACC-002"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.saldoActual").value(95.00));
	}

	@Test
	void invalidClientRequestReturnsValidationDetails() throws Exception {
		mockMvc.perform(post("/clientes")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "nombre": "",
							  "identificacion": "INT-CLIENT-003",
							  "clienteId": "INT-CLI-003",
							  "contrasena": "secreto",
							  "estado": true

							}
							"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.nombre").value(containsString("nombre")));
	}

	private void createClient(String clienteId, String identificacion) throws Exception {
		mockMvc.perform(post("/clientes")
					.contentType(MediaType.APPLICATION_JSON)
					.content("""
							{
							  "nombre": "Cliente Integracion",
							  "identificacion": "%s",
							  "clienteId": "%s",
							  "contrasena": "secreto",
							  "estado": true
							}
							""".formatted(identificacion, clienteId)))
				.andExpect(status().isCreated());
	}

}
