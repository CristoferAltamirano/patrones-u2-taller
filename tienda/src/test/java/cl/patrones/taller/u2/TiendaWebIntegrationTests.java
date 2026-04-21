package cl.patrones.taller.u2;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TiendaWebIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void inicioCargaMenuYAvisosConUsuarioAnonimo() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("/categoria/1/lamparas")))
				.andExpect(content().string(containsString("/categoria/2/sillas")))
				.andExpect(content().string(containsString("LumiGlow")))
				.andExpect(content().string(containsString("(Ingresar)")));
	}

	@Test
	void categoriaLamparasIncluyeDescendientesYExcluyeSillas() throws Exception {
		mockMvc.perform(get("/categoria/1/lamparas"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("LumiGlow")))
				.andExpect(content().string(containsString("HaloTouch")))
				.andExpect(content().string(not(containsString("Silla Lounge"))));
	}

	@Test
	void categoriaSillasIncluyeSoloSusProductos() throws Exception {
		mockMvc.perform(get("/categoria/2/sillas"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Silla Lounge")))
				.andExpect(content().string(containsString("Silla Cl")))
				.andExpect(content().string(not(containsString("LumiGlow"))));
	}

	@Test
	@WithUserDetails(value = "jperez@123.cl", userDetailsServiceBeanName = "authService")
	void inicioMuestraAccionesDeUsuarioAutenticado() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("(Salir)")))
				.andExpect(content().string(not(containsString("(Ingresar)"))));
	}
}
