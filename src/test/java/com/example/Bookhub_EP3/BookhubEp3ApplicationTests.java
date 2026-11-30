package com.example.Bookhub_EP3;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import com.example.Bookhub_EP3.repository.LibroRepository;
import com.example.Bookhub_EP3.repository.RegionRepository;
import com.example.Bookhub_EP3.repository.UsuarioRepository;
import com.example.Bookhub_EP3.config.DataInitializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "app.seed.password=")
@AutoConfigureMockMvc
class BookhubEp3ApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private LibroRepository libroRepository;

	@Autowired
	private RegionRepository regionRepository;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private DataInitializer dataInitializer;

	@Test
	void contextLoads() {
	}

	@Test
	void inicializaCatalogoYEntregaComunasEnFormatoSeguro() throws Exception {
		assertThat(libroRepository.count()).isGreaterThan(0);
		assertThat(regionRepository.count()).isGreaterThan(0);
		assertThat(usuarioRepository.count()).isZero();

		Integer idRegion = regionRepository.findAll().get(0).getIdRegion();
		mockMvc.perform(get("/api/v1/catalogos/regiones/{idRegion}/comunas", idRegion))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].idComuna").isNumber())
				.andExpect(jsonPath("$[0].idRegion").value(idRegion))
				.andExpect(jsonPath("$[0].region").doesNotExist());

		long cantidadInicial = libroRepository.count();
		dataInitializer.run();
		assertThat(libroRepository.count()).isEqualTo(cantidadInicial);
	}

}
