package org.microservices.orderservice.controller;

//ajoute automatiquement un logger "log" à la classe pour écrire les erreurs dans la console
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
// Classe globale : intercepte les exceptions de tous les contrôleurs et renvoie une réponse JSON claire
@RestControllerAdvice
public class ApiExceptionHandler {

    //Construit la structure de la réponse JSON qui sera la meme, quelle que soit l'erreur
    private ResponseEntity<Map<String, Object>> body(int status, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "status", status,
                "message", message,
                "timestamp", LocalDateTime.now().toString()));
    }

    // Erreurs métier lancées par OrderService (client absent, stock insuffisant, commande non annulable...)
    // On récupère le code HTTP et le message déjà écrits dans le service
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handle(ResponseStatusException e) {
        return body(e.getStatusCode().value(), e.getReason() == null ? "" : e.getReason());
    }

    // JSON mal formé ou type de champ incorrect (ex: une quantité en texte)
    // Le message décrit le format attendu, pour que le client sache quoi corriger
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> badJson(HttpMessageNotReadableException e) {
        return body(400, "Request body is missing or invalid: it must be valid JSON where "
                + "customerId and productId are numbers and quantity is a whole number");
    }

    // Identifiant non numérique dans l'URL, exemple: /orders/abc
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> badId(MethodArgumentTypeMismatchException e) {
        return body(400, "Invalid " + e.getName() + ": '" + e.getValue() + "' is not a valid number");
    }

    // Mauvaise méthode HTTP sur une route
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> badMethod(HttpRequestMethodNotSupportedException e) {
        return body(405, "Method " + e.getMethod() + " is not allowed on this endpoint");
    }

    // Content-Type différent de application/json
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> badContentType(HttpMediaTypeNotSupportedException e) {
        return body(415, "Unsupported Content-Type, send the request as application/json");
    }

    // Le client demande un format autre que JSON dans l'en-tête Accept
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<Map<String, Object>> badAccept(HttpMediaTypeNotAcceptableException e) {
        return body(406, "This API only returns application/json");
    }

    // Route inexistante
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> noRoute(NoResourceFoundException e) {
        return body(404, "Endpoint not found: /" + e.getResourcePath());
    }

    // Problème de base de données, par exemple MySQL arrêté : on journalise la trace complète
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> db(DataAccessException e) {
        log.error("database error", e);
        return body(503, "Database is unavailable, please try again later");
    }

    // Toute autre erreur imprévue : on écrit la trace dans les logs ( le client ne le voit pas)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> other(Exception e) {
        log.error("unexpected error", e);
        return body(500, "Unexpected internal error, please contact support");
    }
}