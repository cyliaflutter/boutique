package org.microservices.review_service.dto;
//Représente les informations du manga reçues de product-service via Feign.
public record ProductDto(Long id, String title) {}