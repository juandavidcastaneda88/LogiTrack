package com.logitrack.util;

import com.logitrack.model.Bodega;
import com.logitrack.model.Producto;
import com.logitrack.model.Usuario;
import java.math.BigDecimal;

/** Convierte los campos relevantes a JSON sencillo para conservar la foto del cambio. */
public final class SnapshotUtil {
    private SnapshotUtil() { }
    private static String q(String value) {
        if (value == null) return "null";
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\"";
    }
    private static String n(Number value) { return value == null ? "null" : value.toString(); }
    public static String bodega(Bodega b) {
        if (b == null) return "null";
        return "{\"id\":" + n(b.getId()) + ",\"nombre\":" + q(b.getNombre()) + ",\"ubicacion\":" + q(b.getUbicacion()) + ",\"capacidad\":" + q(b.getCapacidad() == null ? null : b.getCapacidad().toPlainString()) + ",\"encargado\":" + q(b.getEncargado()) + "}";
    }
    public static String producto(Producto p) {
        if (p == null) return "null";
        return "{\"id\":" + n(p.getId()) + ",\"nombre\":" + q(p.getNombre()) + ",\"categoria\":" + q(p.getCategoria()) + ",\"stock\":" + n(p.getStock()) + ",\"precio\":" + q(p.getPrecio() == null ? null : p.getPrecio().toPlainString()) + "}";
    }
    public static String usuario(Usuario u) {
        if (u == null) return "null";
        return "{\"id\":" + n(u.getId()) + ",\"nombre\":" + q(u.getNombre()) + ",\"apellido\":" + q(u.getApellido()) + ",\"correo\":" + q(u.getCorreo()) + ",\"rol\":" + q(u.getRol() == null ? null : u.getRol().name()) + ",\"estado\":" + q(u.getEstado() == null ? null : u.getEstado().name()) + "}";
    }
    public static String movimiento(String tipo, Long origen, Long destino, String detalles) {
        return "{\"tipo\":" + q(tipo) + ",\"bodegaOrigenId\":" + n(origen) + ",\"bodegaDestinoId\":" + n(destino) + ",\"detalles\":" + detalles + "}";
    }
}
