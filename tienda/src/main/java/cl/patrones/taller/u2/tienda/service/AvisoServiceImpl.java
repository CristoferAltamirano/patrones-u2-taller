package cl.patrones.taller.u2.tienda.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.patrones.taller.u2.bodegaje.domain.Producto;
import cl.patrones.taller.u2.bodegaje.service.BodegajeService;
import cl.patrones.taller.u2.catalogo.domain.Aviso;
import cl.patrones.taller.u2.catalogo.domain.Categoria;
import cl.patrones.taller.u2.catalogo.domain.Clasificacion;
import cl.patrones.taller.u2.catalogo.service.CategoriaService;
import cl.patrones.taller.u2.catalogo.service.ClasificacionService;
import cl.patrones.taller.u2.tienda.adapter.AvisoAdapter;

@Service
@Transactional(readOnly = true)
public class AvisoServiceImpl implements AvisoService {

	private final BodegajeService bodegajeService;
	private final ClasificacionService clasificacionService;
	private final CategoriaService categoriaService;

	public AvisoServiceImpl(
			BodegajeService bodegajeService,
			ClasificacionService clasificacionService,
			CategoriaService categoriaService
	) {
		this.bodegajeService = bodegajeService;
		this.clasificacionService = clasificacionService;
		this.categoriaService = categoriaService;
	}

	@Override
	public List<Aviso> getAvisos() {
		var productos = bodegajeService.getProductos();
		var clasificaciones = clasificacionService.getClasificacionesPorSku(
				productos.stream().map(Producto::getSku).toList()
		);
		return adaptar(productos, clasificaciones);
	}

	@Override
	public List<Aviso> getAvisosPorCategoria(Long categoriaId) {
		var categorias = categoriaService.getCategoriaYDescendientes(categoriaId);
		var categoriaIds = categorias.stream().map(Categoria::getId).toList();
		var clasificaciones = clasificacionService.getClasificacionesPorCategoriaIds(categoriaIds);
		var skus = clasificaciones.stream().map(Clasificacion::getSku).distinct().toArray(String[]::new);
		if (skus.length == 0) {
			return List.of();
		}
		var productos = bodegajeService.getProductosBySku(skus);
		return adaptar(productos, clasificaciones);
	}

	private List<Aviso> adaptar(List<Producto> productos, List<Clasificacion> clasificaciones) {
		var categoriasPorSku = clasificaciones.stream()
				.collect(Collectors.toMap(Clasificacion::getSku, Clasificacion::getCategoria, (actual, siguiente) -> actual));
		return productos.stream()
				.filter(producto -> categoriasPorSku.containsKey(producto.getSku()))
				.map(producto -> new AvisoAdapter(producto, categoriasPorSku.get(producto.getSku())))
				.map(Aviso.class::cast)
				.toList();
	}
}
