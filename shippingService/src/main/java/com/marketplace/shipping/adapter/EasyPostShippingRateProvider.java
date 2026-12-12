package com.marketplace.shipping.adapter;

import com.easypost.model.Rate;
import com.easypost.model.Shipment;
import com.easypost.service.EasyPostClient;
import com.easypost.service.ShipmentService;
import com.marketplace.shipping.service.ShippingRateProvider;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class EasyPostShippingRateProvider
        implements ShippingRateProvider {

    private final ShipmentService shipmentService;

    public EasyPostShippingRateProvider(
            EasyPostClient easyPostClient
    ) {
        this(easyPostClient.shipment);
    }

    EasyPostShippingRateProvider(
            ShipmentService shipmentService
    ) {
        this.shipmentService = shipmentService;
    }

    @Override
    public List<ShippingRateQuote> getRates(
            ShippingRateQuery query
    ) {
        try {
            Map<String, Object> shipmentParameters =
                    new HashMap<>();

            shipmentParameters.put(
                    "from_address",
                    createAddressMap(query.origin())
            );

            shipmentParameters.put(
                    "to_address",
                    createAddressMap(query.destination())
            );

            shipmentParameters.put(
                    "parcel",
                    createParcelMap(query)
            );

            Shipment shipment =
                    shipmentService.create(shipmentParameters);

            return shipment.getRates()
                    .stream()
                    .map(this::convertRate)
                    .toList();

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to retrieve shipping rates",
                    exception
            );
        }
    }

    private Map<String, Object> createAddressMap(
            Address address
    ) {
        Map<String, Object> addressMap =
                new HashMap<>();

        addressMap.put("name", address.name());
        addressMap.put("city", address.city());
        addressMap.put("state", address.state());
        addressMap.put("zip", address.zipCode());
        addressMap.put("country", "US");

        return addressMap;
    }

    private Map<String, Object> createParcelMap(
            ShippingRateQuery query
    ) {
        Map<String, Object> parcelMap =
                new HashMap<>();

        parcelMap.put("weight", query.weightOz());
        parcelMap.put("length", query.lengthIn());
        parcelMap.put("width", query.widthIn());
        parcelMap.put("height", query.heightIn());

        return parcelMap;
    }

    private ShippingRateQuote convertRate(
            Rate rate
    ) {
        return new ShippingRateQuote(
                rate.getId(),
                rate.getCarrier(),
                rate.getService(),
                new BigDecimal(rate.getRate().toString()),
                estimatedDeliveryDays(rate)
        );
    }

    private Integer estimatedDeliveryDays(Rate rate) {
        Number days = rate.getEstDeliveryDays();

        return days == null
                ? null
                : days.intValue();
    }
}