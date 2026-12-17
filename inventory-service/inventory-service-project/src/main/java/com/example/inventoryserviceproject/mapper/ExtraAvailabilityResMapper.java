package com.example.inventoryserviceproject.mapper;

import com.example.inventoryserviceproject.dto.response.ExtraAvailabilityResponse;
import com.example.inventoryserviceproject.model.Extra;
import com.example.inventoryserviceproject.utils.PriceUtils;
import org.springframework.stereotype.Component;

/**
 * Converts a priced extra into an {@link ExtraAvailabilityResponse}.
 */
@Component
public class ExtraAvailabilityResMapper {

    /**
     * Builds the response for an extra priced for one person.
     *
     * @param extra  the extra
     * @param nights the number of nights the price is for
     * @param total  the price for one person for the nights
     * @return the response object
     */
    public ExtraAvailabilityResponse toResponse(Extra extra, int nights, int total){
        ExtraAvailabilityResponse.ExtraInfo extraInfo = new ExtraAvailabilityResponse.ExtraInfo(
                extra.getExtraId(), extra.getName(), extra.getPrice(), extra.getIsPriceFixed());
        return new ExtraAvailabilityResponse(PriceUtils.CURRENCY, extraInfo, nights, total);
    }
}
