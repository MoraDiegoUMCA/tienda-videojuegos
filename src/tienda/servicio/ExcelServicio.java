package tienda.servicio;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import tienda.modelo.DetallePedido;
import tienda.modelo.Pedido;
import tienda.modelo.Videojuego;
import tienda.repositorio.PedidoRepositorio;
import tienda.repositorio.VideojuegoRepositorio;

/**
 * Genera un reporte .xlsx real con Apache POI: una hoja de inventario y otra de pedidos.
 */
public class ExcelServicio {

    private final VideojuegoRepositorio videojuegos = new VideojuegoRepositorio();
    private final PedidoRepositorio pedidos = new PedidoRepositorio();

    public byte[] generarReporte() throws SQLException, IOException {
        try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Font negrita = libro.createFont();
            negrita.setBold(true);
            CellStyle estiloEncabezado = libro.createCellStyle();
            estiloEncabezado.setFont(negrita);

            hojaInventario(libro.createSheet("Inventario"), estiloEncabezado);
            hojaPedidos(libro.createSheet("Pedidos"), estiloEncabezado);

            libro.write(salida);
            return salida.toByteArray();
        }
    }

    private void hojaInventario(Sheet hoja, CellStyle estilo) throws SQLException {
        encabezado(hoja, estilo, "ID", "Videojuego", "Categoría", "Plataforma", "Valoración", "Precio", "Stock");
        List<Videojuego> lista = videojuegos.buscar(null, 0, null);
        int fila = 1;
        for (Videojuego v : lista) {
            Row r = hoja.createRow(fila++);
            r.createCell(0).setCellValue(v.getId());
            r.createCell(1).setCellValue(v.getNombre());
            r.createCell(2).setCellValue(v.getNombreCategoria());
            r.createCell(3).setCellValue(v.getPlataforma());
            r.createCell(4).setCellValue(v.getValoracion().doubleValue());
            r.createCell(5).setCellValue(v.getPrecio().doubleValue());
            r.createCell(6).setCellValue(v.getStock());
        }
        ajustar(hoja, 7);
    }

    private void hojaPedidos(Sheet hoja, CellStyle estilo) throws SQLException {
        encabezado(hoja, estilo, "Pedido", "Fecha", "Cliente", "Videojuego", "Cantidad", "Precio unitario", "Subtotal");
        List<Pedido> lista = pedidos.listar(0);
        int fila = 1;
        for (Pedido p : lista) {
            for (DetallePedido d : p.getDetalles()) {
                Row r = hoja.createRow(fila++);
                r.createCell(0).setCellValue(p.getId());
                r.createCell(1).setCellValue(p.getFecha().toString().replace('T', ' '));
                r.createCell(2).setCellValue(p.getNombreCliente());
                r.createCell(3).setCellValue(d.getNombreVideojuego());
                r.createCell(4).setCellValue(d.getCantidad());
                r.createCell(5).setCellValue(d.getPrecioUnitario().doubleValue());
                r.createCell(6).setCellValue(d.getSubtotal().doubleValue());
            }
        }
        ajustar(hoja, 7);
    }

    private void encabezado(Sheet hoja, CellStyle estilo, String... titulos) {
        Row fila = hoja.createRow(0);
        for (int i = 0; i < titulos.length; i++) {
            Cell celda = fila.createCell(i);
            celda.setCellValue(titulos[i]);
            celda.setCellStyle(estilo);
        }
    }

    private void ajustar(Sheet hoja, int columnas) {
        for (int i = 0; i < columnas; i++) {
            hoja.autoSizeColumn(i);
        }
    }
}
