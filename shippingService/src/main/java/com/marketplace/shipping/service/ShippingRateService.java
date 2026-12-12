package com.marketplace.shipping.service;

import com.marketplace.shipping.domain.ShippingRate;
import com.marketplace.shipping.domain.ShippingRateRequest;
import com.marketplace.shipping.repository.ShippingRateRepository;
import com.marketplace.shipping.repository.ShippingRateRequestRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShippingRateService {

    private final ShippingRateProvider shippingRateProvider;
    private final ShippingRateRequestRepository requestRepository;
    private final ShippingRateRepository rateRepository;

    public ShippingRateService(
            ShippingRateProvider shippingRateProvider,
            ShippingRateRequestRepository requestRepository,
            ShippingRateRepository rateRepository
    ) {
        this.shippingRateProvider = shippingRateProvider;
        this.requestRepository = requestRepository;
        this.rateRepository = rateRepository;
    }

    @Transactional
    public List<ShippingRate> requestRates(
            ShippingRateProvider.ShippingRateQuery query
    ) {
        ShippingRateRequest savedRequest =
                requestRepository.save(
                        createRequestEntity(query)
                );

        List<ShippingRateProvider.ShippingRateQuote> quotes =
                shippingRateProvider.getRates(query);

        List<ShippingRate> rates = quotes.stream()
                .map(quote -> createRateEntity(
                        savedRequest,
                        quote
                ))
                .toList();

        return rateRepository.saveAll(rates);
    }

    private ShippingRateRequest createRequestEntity(
            ShippingRateProvider.ShippingRateQuery query
    ) {
        ShippingRateProvider.Address destination =
                query.destination();

        return new ShippingRateRequest(
                query.listingId(),
                destination.name(),
                destination.city(),
                destination.state(),
                destination.zipCode()
        );
    }

    private ShippingRate createRateEntity(
            ShippingRateRequest request,
            ShippingRateProvider.ShippingRateQuote quote
    ) {
        return new ShippingRate(
                request.getId(),
                quote.externalRateId(),
                quote.carrier(),
                quote.serviceName(),
                quote.price(),
                quote.estimatedDeliveryDays()
        );
    }
}