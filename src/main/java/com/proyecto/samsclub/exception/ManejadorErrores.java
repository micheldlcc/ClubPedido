package com.proyecto.samsclub.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.transaction.CannotCreateTransactionException;
import java.util.Map;

@RestControllerAdvice
public class ManejadorErrores {
    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);
    private ResponseEntity<?> respuesta(int estado, String error, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", error, "mensaje", mensaje));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ResponseEntity<?> negocio(ReglaNegocioException ex) {
        return respuesta(ex.getEstado(), ex.getError(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> validacion(MethodArgumentNotValidException ex) {
        String mensaje = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return respuesta(400, "DATOS_INVALIDOS", mensaje == null ? "Revisa los datos del pedido" : mensaje);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<?> formato() {
        return respuesta(400, "FORMATO_INVALIDO", "Revisa el JSON: usa identificadores y cantidades enteras, sin precios ni campos adicionales");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<?> ruta() {
        return respuesta(404, "NO_ENCONTRADO", "La ruta solicitada no existe");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    ResponseEntity<?> metodo() {
        return respuesta(405, "METODO_NO_PERMITIDO", "Método HTTP no permitido para esta ruta");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    ResponseEntity<?> contenido() {
        return respuesta(415, "CONTENIDO_NO_SOPORTADO", "Utiliza Content-Type: application/json");
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    ResponseEntity<?> concurrencia() {
        return respuesta(409, "OPERACION_EN_CURSO", "Otra operación está actualizando las existencias; inténtalo de nuevo");
    }

    @ExceptionHandler(CannotCreateTransactionException.class)
    ResponseEntity<?> sinConexion(CannotCreateTransactionException ex) {
        log.error("No se pudo iniciar la transacción", ex);
        return respuesta(503, "BASE_NO_DISPONIBLE", "No se pudo conectar a la base de datos");
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> inesperado(Exception ex) {
        log.error("Error inesperado al procesar una solicitud", ex);
        return respuesta(500, "ERROR_INTERNO", "No se pudo completar la operación; inténtalo de nuevo");
    }
}
