package com.ejemplo.facturacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.ejemplo.facturacion.services.FacturaService;
import com.ejemplo.facturacion.valueobjects.Articulo;
import com.ejemplo.facturacion.valueobjects.Factura;
import com.ejemplo.facturacion.valueobjects.Orden;

class FacturaServiceTest {

    private FacturaService facturaService;

    private static final BigDecimal SUBTOTAL_ESPERADO = new BigDecimal("32.74");
    private static final BigDecimal IVA_ESPERADO = new BigDecimal("5.24");
    private static final BigDecimal TOTAL_ESPERADO = new BigDecimal("37.98");

    @BeforeEach
    void setUp() {
        facturaService = new FacturaService();
        ReflectionTestUtils.setField(facturaService, "autoReferencia", facturaService);
    }

    private Orden crearOrdenDePrueba() {
        Articulo pantalon = new Articulo("PANTALON", 2, new BigDecimal("4.55"));
        Articulo camisa = new Articulo("CAMISA", 3, new BigDecimal("7.88"));
        Orden orden = new Orden();
        orden.setArticulos(List.of(pantalon, camisa));
        return orden;
    }

    @Test
    @DisplayName("generarFactura (V1) calcula subtotal, IVA y total correctamente")
    void testGenerarFactura() throws InterruptedException {
        Orden orden = crearOrdenDePrueba();

        Factura factura = facturaService.generarFactura(orden);

        assertNotNull(factura, "La factura no debe ser nula");
        assertNotNull(factura.getId(), "La factura debe tener id");
        assertEquals(0, SUBTOTAL_ESPERADO.compareTo(factura.getSubtotal()), "Subtotal incorrecto");
        assertEquals(0, IVA_ESPERADO.compareTo(factura.getIva()), "IVA incorrecto");
        assertEquals(0, TOTAL_ESPERADO.compareTo(factura.getTotal()), "Total incorrecto");
        assertTrue(facturaService.getFacturas().containsKey(factura.getId()),
                "La factura debe quedar registrada en el mapa");
    }

    @Test
    @DisplayName("iniciarFacturaAsincrona devuelve un id y registra la factura")
    void testIniciarFacturaAsincrona() throws InterruptedException {
        Orden orden = crearOrdenDePrueba();

        String idFactura = facturaService.iniciarFacturaAsincrona(orden);

        assertNotNull(idFactura, "Debe devolver un id de factura");
        assertTrue(facturaService.getFacturas().containsKey(idFactura),
                "El id debe quedar registrado en el mapa de facturas");
    }

    @Test
    @DisplayName("crearFacturaAsincrona construye y almacena la factura con los cálculos correctos")
    void testCrearFacturaAsincrona() throws InterruptedException {
        Orden orden = crearOrdenDePrueba();
        String idFactura = "factura-async-001";

        facturaService.crearFacturaAsincrona(idFactura, orden);

        Optional<Factura> resultado = facturaService.obtenerFacturaAsincrona(idFactura);
        assertTrue(resultado.isPresent(), "La factura debe existir tras generarse");
        Factura factura = resultado.get();
        assertEquals(idFactura, factura.getId(), "El id debe conservarse");
        assertEquals(0, SUBTOTAL_ESPERADO.compareTo(factura.getSubtotal()), "Subtotal incorrecto");
        assertEquals(0, IVA_ESPERADO.compareTo(factura.getIva()), "IVA incorrecto");
        assertEquals(0, TOTAL_ESPERADO.compareTo(factura.getTotal()), "Total incorrecto");
    }

    @Test
    @DisplayName("obtenerFacturaAsincrona distingue: no existe, en proceso y lista")
    void testObtenerFacturaAsincrona() {
        // Caso 1: la factura NO existe 
        Optional<Factura> inexistente = facturaService.obtenerFacturaAsincrona("no-existe");
        assertTrue(inexistente.isEmpty(), "Un id inexistente debe devolver Optional vacío");
        assertFalse(facturaService.getFacturas().containsKey("no-existe"),
                "La clave inexistente no debe estar en el mapa");

        // Caso 2: la factura existe pero está EN PROCESO
        String idEnProceso = "en-proceso-001";
        facturaService.getFacturas().put(idEnProceso, Optional.empty());
        Optional<Factura> enProceso = facturaService.obtenerFacturaAsincrona(idEnProceso);
        assertTrue(enProceso.isEmpty(), "Una factura en proceso debe devolver Optional vacío");
        assertTrue(facturaService.getFacturas().containsKey(idEnProceso),
                "La clave en proceso debe estar en el mapa");

        // Caso 3: la factura ya está LISTA
        String idLista = "lista-001";
        Factura factura = new Factura();
        factura.setId(idLista);
        factura.setTotal(TOTAL_ESPERADO);
        facturaService.getFacturas().put(idLista, Optional.of(factura));
        Optional<Factura> lista = facturaService.obtenerFacturaAsincrona(idLista);
        assertTrue(lista.isPresent(), "Una factura lista debe devolver Optional presente");
        assertEquals(idLista, lista.get().getId(), "Debe devolver la factura correcta");
    }
}
