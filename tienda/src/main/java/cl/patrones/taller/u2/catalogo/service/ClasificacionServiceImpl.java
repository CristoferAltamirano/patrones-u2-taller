package cl.patrones.taller.u2.catalogo.service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import cl.patrones.taller.u2.catalogo.domain.Clasificacion;
import cl.patrones.taller.u2.catalogo.repository.ClasificacionRepository;

@Service
public class ClasificacionServiceImpl implements ClasificacionService {

	private final ClasificacionRepository repository;

	public ClasificacionServiceImpl(ClasificacionRepository repository) {
		this.repository = repository;
	}

	@Override
	public List<Clasificacion> getClasificacionesPorCategoriaIds(Collection<Long> categoriaIds) {
		if (categoriaIds.isEmpty()) {
			return List.of();
		}
		return repository.findByCategoriaIdIn(categoriaIds);
	}

	@Override
	public List<Clasificacion> getClasificacionesPorSku(Collection<String> skus) {
		if (skus.isEmpty()) {
			return List.of();
		}
		return repository.findBySkuIn(skus);
	}

	@Override
	public Optional<Clasificacion> getClasificacionPorSku(String sku) {
		return repository.findFirstBySku(sku);
	}
}
