package com.logitrack.dto;
import java.util.List;
public record ReporteResumenResponse(Long totalBodegas, Long totalProductos, Long stockTotal, Long movimientosHoy, Long movimientosRegistrados, List<StockBodegaResponse> stockPorBodega, List<ProductoMovidoResponse> productosMasMovidos, List<ProductoResponse> productosStockBajo) { }
