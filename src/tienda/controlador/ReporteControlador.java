package tienda.controlador;

import com.sun.net.httpserver.HttpExchange;

import tienda.config.Constantes;
import tienda.servicio.ExcelServicio;
import tienda.util.Http;

/**
 * GET /api/admin/excel  (solo ADMIN) descarga el reporte .xlsx
 */
public class ReporteControlador extends ControladorBase {

    private final ExcelServicio servicio = new ExcelServicio();

    @Override
    protected void manejar(HttpExchange x) throws Exception {
        exigirMetodo(x, "GET");
        Http.exigirRol(x, Constantes.ROL_ADMIN);
        byte[] archivo = servicio.generarReporte();
        x.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"reporte_tienda.xlsx\"");
        Http.enviar(x, 200, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", archivo);
    }
}
