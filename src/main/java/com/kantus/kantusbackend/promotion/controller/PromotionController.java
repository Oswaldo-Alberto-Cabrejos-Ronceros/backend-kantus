package com.kantus.kantusbackend.promotion.controller;

import com.kantus.kantusbackend.promotion.dto.PromotionRequest;
import com.kantus.kantusbackend.promotion.dto.PromotionResponse;
import com.kantus.kantusbackend.promotion.service.IPromotionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final IPromotionService promotionService;

    @Autowired
    public PromotionController(IPromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PromotionResponse createPromotion(@Valid @RequestBody PromotionRequest request) {
        return promotionService.createPromotion(request);
    }

    @DeleteMapping("/product/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removePromotionByProduct(@PathVariable Integer productId) {
        promotionService.removePromotionByProductId(productId);
    }
}
