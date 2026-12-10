package org.microservices.review_service.services;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.microservices.review_service.clients.CustomerClient;
import org.microservices.review_service.clients.ProductClient;
import org.microservices.review_service.dto.CreateReviewRequest;
import org.microservices.review_service.entities.Review;
import org.microservices.review_service.repositories.ReviewRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
//la couche métier

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;

    public Review create(CreateReviewRequest req) {
        // 1. Vérifier que le client existe
        try {
            customerClient.getById(req.customerId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Client introuvable : " + req.customerId());
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "customer-service indisponible");
        }

        // 2. Vérifier que le produit existe
        try {
            productClient.getById(req.productId());
        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Produit introuvable : " + req.productId());
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "product-service indisponible");
        }

        // 3. Un seul avis par client et par produit
        if (reviewRepository.existsByCustomerIdAndProductId(req.customerId(), req.productId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce client a déjà noté ce produit");
        }

        // 4. Enregistrer (rien n'est sauvegardé si une vérification échoue)
        Review review = new Review();
        review.setCustomerId(req.customerId());
        review.setProductId(req.productId());
        review.setRating(req.rating());
        review.setComment(req.comment());
        return reviewRepository.save(review);
    }

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    public List<Review> findByProduct(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
    }

    public Double averageForProduct(Long productId) {
        Double avg = reviewRepository.averageRatingByProductId(productId);
        return avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0;
    }

    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Avis introuvable : " + id);
        }
        reviewRepository.deleteById(id);
    }
}