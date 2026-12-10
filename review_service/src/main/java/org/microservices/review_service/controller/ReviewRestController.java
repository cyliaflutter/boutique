package org.microservices.review_service.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.microservices.review_service.dto.CreateReviewRequest;
import org.microservices.review_service.entities.Review;
import org.microservices.review_service.services.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews") //définit le path commun
@RequiredArgsConstructor
public class ReviewRestController {


    private final ReviewService reviewService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Review create(@Valid @RequestBody CreateReviewRequest request) {
        return reviewService.create(request);
    }

    @GetMapping
    public List<Review> findAll() {
        return reviewService.findAll();
    }

    @GetMapping("/product/{productId}")
    public List<Review> findByProduct(@PathVariable Long productId) {
        return reviewService.findByProduct(productId);
    }

    @GetMapping("/product/{productId}/average")
    public Map<String, Object> average(@PathVariable Long productId) {
        return Map.of("productId", productId,
                "averageRating", reviewService.averageForProduct(productId));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        reviewService.delete(id);
    }
}