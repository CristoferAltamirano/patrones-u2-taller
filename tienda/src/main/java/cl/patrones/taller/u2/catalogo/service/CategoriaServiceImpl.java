package cl.patrones.taller.u2.catalogo.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.repository.CategoriaRepository;

@Service
public class CategoriaServiceImpl implements CategoriaService {

	private final CategoriaRepository repository;
	
	public CategoriaServiceImpl(CategoriaRepository repository) {
		this.repository = repository;
	}
	
	@Override
	public List<Categoria> getCategorias() {
		return repository.findAll();
	}

	@Override
	public Optional<Categoria> getCategoriaPorId(Long id) {
		return repository.findById(id);
	}

	@Override
	public List<Categoria> getCategoriaYDescendientes(Long id) {
		var categorias = repository.findAll();
		var categoriasPorId = new HashMap<Long, Categoria>();
		var hijosPorPadre = new HashMap<Long, List<Categoria>>();
		for (Categoria categoria : categorias) {
			categoriasPorId.put(categoria.getId(), categoria);
			if (categoria.getPadre() != null) {
				hijosPorPadre.computeIfAbsent(categoria.getPadre().getId(), key -> new ArrayList<>()).add(categoria);
			}
		}
		var categoria = categoriasPorId.get(id);
		if (categoria == null) {
			return List.of();
		}
		var resultado = new ArrayList<Categoria>();
		agregarCategoriaYDescendientes(categoria, hijosPorPadre, resultado);
		return resultado;
	}

	private void agregarCategoriaYDescendientes(
			Categoria categoria,
			Map<Long, List<Categoria>> hijosPorPadre,
			List<Categoria> resultado
	) {
		resultado.add(categoria);
		for (Categoria hija : hijosPorPadre.getOrDefault(categoria.getId(), List.of())) {
			agregarCategoriaYDescendientes(hija, hijosPorPadre, resultado);
		}
	}
	
}
