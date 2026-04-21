package cl.patrones.taller.u2.tienda.adapter;

import cl.patrones.taller.u2.bodegaje.domain.Producto;
import cl.patrones.taller.u2.bodegaje.domain.Stock;
import cl.patrones.taller.u2.catalogo.domain.Aviso;
import cl.patrones.taller.u2.catalogo.domain.Categoria;

public class AvisoAdapter extends Aviso {

	public AvisoAdapter(Producto producto, Categoria categoria) {
		setId(producto.getId());
		setSku(producto.getSku());
		setTitulo(producto.getNombre());
		setPrecio(Math.round(producto.getCosto() * 1.3d));
		setImagen(producto.getImagen());
		setStock(producto.getStocks().stream().mapToInt(Stock::getCantidad).sum());
		setCategoria(categoria);
	}
}
