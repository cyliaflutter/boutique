package org.microservices.review_service.dto;

// Représente les informations du client reçues de customer-service via Feign.
public record CustomerDto(Long id, String firstName, String lastName) {}