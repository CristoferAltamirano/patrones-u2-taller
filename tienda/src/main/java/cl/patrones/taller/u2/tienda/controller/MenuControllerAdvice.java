package cl.patrones.taller.u2.tienda.controller;


import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.service.CategoriaService;
import cl.patrones.taller.u2.tienda.menu.ItemMenu;
import cl.patrones.taller.u2.tienda.menu.CategoriaMenuAdapter;
import cl.patrones.taller.u2.tienda.menu.EnlaceMenu;

@ControllerAdvice
public class MenuControllerAdvice {

	private final CategoriaService categoriaService;

	public MenuControllerAdvice(CategoriaService categoriaService) {
		this.categoriaService = categoriaService;
	}

	@ModelAttribute("menu")
	public List<ItemMenu> menu() {
		var categorias = categoriaService.getCategorias();
		return List.of(
			new EnlaceMenu("Inicio", "/"),
			new EnlaceMenu("Categorias", "/categoria", adaptarCategorias(categorias)),
			new EnlaceMenu("Ubicacion", "/ubicacion"),
			new EnlaceMenu("Contacto", "/contacto")
		);
	}

	private List<ItemMenu> adaptarCategorias(List<Categoria> categorias) {
		var categoriasRaiz = new ArrayList<Categoria>();
		var hijosPorPadre = new HashMap<Long, List<Categoria>>();
		for (Categoria categoria : categorias) {
			if (categoria.getPadre() == null) {
				categoriasRaiz.add(categoria);
				continue;
			}
			hijosPorPadre.computeIfAbsent(categoria.getPadre().getId(), key -> new ArrayList<>()).add(categoria);
		}
		categoriasRaiz.sort(Comparator.comparing(Categoria::getId));
		return categoriasRaiz.stream()
				.map(categoria -> adaptarCategoria(categoria, hijosPorPadre))
				.toList();
	}

	private ItemMenu adaptarCategoria(Categoria categoria, Map<Long, List<Categoria>> hijosPorPadre) {
		var hijos = new ArrayList<>(hijosPorPadre.getOrDefault(categoria.getId(), List.of()));
		hijos.sort(Comparator.comparing(Categoria::getId));
		return new CategoriaMenuAdapter(
				categoria,
				hijos.stream()
						.map(hija -> adaptarCategoria(hija, hijosPorPadre))
						.toList()
		);
	}
	
}
