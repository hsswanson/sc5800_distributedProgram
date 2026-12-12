package com.marketplace.shipping.controller;

import com.marketplace.shipping.domain.ShippingRate;
import com.marketplace.shipping.dto.RequestShippingRatesRequest;
import com.marketplace.shipping.dto.ShippingRateResponse;
import com.marketplace.shipping.service.ShippingRateProvider;
import com.marketplace.shipping.service.ShippingRateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shipping")
public class ShippingRateController {

    private final ShippingRateService shippingRateService;

    public ShippingRateController(
            ShippingRateService shippingRateService
    ) {
        this.shippingRateService = shippingRateService;
    }

    @PostMapping("/rates")
    public ResponseEntity<List<ShippingRateResponse>> requestRates(
            @Valid
            @RequestBody
            RequestShippingRatesRequest request
    ) {
        ShippingRateProvider.ShippingRateQuery query =
                toQuery(request);

        List<ShippingRate> rates =
                shippingRateService.requestRates(query);

        List<ShippingRateResponse> response =
                rates.stream()
                        .map(ShippingRateResponse::from)
                        .toList();

        return ResponseEntity.ok(response);
    }

    private ShippingRateProvider.ShippingRateQuery toQuery(
            RequestShippingRatesRequest request
    ) {
        return new ShippingRateProvider.ShippingRateQuery(
                request.listingId(),
                toProviderAddress(request.origin()),
                toProviderAddress(request.destination()),
                request.weightOz(),
                request.lengthIn(),
                request.widthIn(),
                request.heightIn()
        );
    }

    private ShippingRateProvider.Address toProviderAddress(
            RequestShippingRatesRequest.Address address
    ) {
        return new ShippingRateProvider.Address(
                address.name(),
                address.city(),
                address.state(),
                address.zipCode()
        );
    }
}