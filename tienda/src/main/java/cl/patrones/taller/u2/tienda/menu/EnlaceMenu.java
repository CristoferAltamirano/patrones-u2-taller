package cl.patrones.taller.u2.tienda.menu;

import java.util.List;

import cl.patrones.taller.u2.tienda.menu.util.Slugger;

public class EnlaceMenu implements ItemMenu {

	private final String texto;
	private final String enlace;
	private final String slug;
	private final List<? extends ItemMenu> hijos;

	public EnlaceMenu(String texto, String enlace) {
		this(texto, enlace, List.of());
	}

	public EnlaceMenu(String texto, String enlace, List<? extends ItemMenu> hijos) {
		this.texto = texto;
		this.enlace = enlace;
		this.slug = Slugger.toSlug(texto);
		this.hijos = List.copyOf(hijos);
	}

	@Override
	public String getTexto() {
		return texto;
	}

	@Override
	public String getSlug() {
		return slug;
	}

	@Override
	public String getEnlace() {
		return enlace;
	}

	@Override
	public boolean tieneHijos() {
		return !hijos.isEmpty();
	}

	@Override
	public List<? extends ItemMenu> getHijos() {
		return hijos;
	}
}
