package com.marketplace.listing.controller;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.dto.CreateListingRequest;
import com.marketplace.listing.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import com.marketplace.listing.exception.ListingOwnershipException;

import java.util.UUID;

import static org.mockito.Mockito.doReturn;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.dto.CreateListingRequest;
import org.springframework.http.MediaType;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ListingControllerTest {

    @Mock
    private ListingService listingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ListingController controller =
                new ListingController(listingService);

        LocalValidatorFactoryBean validator =
                new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setValidator(validator)
                .build();
    }

    @Test
    void searchesByCategoryNameAndKeyword() throws Exception {
        when(listingService.searchListings(
                Category.FURNITURE,
                "table",
                "oak"
        )).thenReturn(java.util.List.of());

        mockMvc.perform(
                        get("/api/listings")
                                .param("category", "furniture")
                                .param("name", "table")
                                .param("keyword", "oak")
                )
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(listingService).searchListings(
                eq(Category.FURNITURE),
                eq("table"),
                eq("oak")
        );
    }

    @Test
    void searchesWithoutCriteria() throws Exception {
        when(listingService.searchListings(
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(java.util.List.of());

        mockMvc.perform(
                        get("/api/listings")
                )
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(listingService).searchListings(
                isNull(),
                isNull(),
                isNull()
        );
    }

    @Test
    void rejectsInvalidCategory() throws Exception {
        mockMvc.perform(
                        get("/api/listings")
                                .param("category", "notARealCategory")
                )
                .andExpect(status().isBadRequest());
    }

    @Test
    void getListingReturns200WhenListingExists()
            throws Exception {

        UUID listingId = UUID.randomUUID();
        Listing listing = new Listing(
                UUID.randomUUID(),
                "Wooden Table",
                "Solid oak dining table",
                Category.FURNITURE,
                "Boston",
                "MA",
                "02115",
                new java.math.BigDecimal("45.00"),
                new java.math.BigDecimal("32.00"),
                new java.math.BigDecimal("10.00"),
                new java.math.BigDecimal("8.00"),
                new java.math.BigDecimal("4.00")
        );

        when(listingService.findListing(listingId))
                .thenReturn(Optional.of(listing));

        mockMvc.perform(
                        get("/api/listings/{listingId}", listingId)
                )
                .andExpect(status().isOk());

        verify(listingService).findListing(listingId);
    }

    @Test
    void getListingReturns404WhenListingDoesNotExist()
            throws Exception {

        UUID listingId = UUID.randomUUID();

        when(listingService.findListing(listingId))
                .thenReturn(Optional.empty());

        mockMvc.perform(
                        get("/api/listings/{listingId}", listingId)
                )
                .andExpect(status().isNotFound());

        verify(listingService).findListing(listingId);
    }

    @Test
    void createListingReturns201ForValidRequest()
            throws Exception {

        UUID listingId = UUID.randomUUID();

        Listing savedListing = new Listing(
                UUID.randomUUID(),
                "Wooden Table",
                "Solid oak dining table",
                Category.FURNITURE,
                "Boston",
                "MA",
                "02115",
                new BigDecimal("45.00"),
                new BigDecimal("32.00"),
                new BigDecimal("10.00"),
                new BigDecimal("8.00"),
                new BigDecimal("4.00")
        );

        when(listingService.createListing(
                any(CreateListingRequest.class)
        )).thenReturn(savedListing);

        String requestBody = """
            {
                "sellerId": "%s",
                "name": "Wooden Table",
                "description": "Solid oak dining table",
                "category": "FURNITURE",
                "city": "Boston",
                "state": "MA",
                "zipCode": "02115",
                "price": 45.00,
                "weightOz": 32.00,
                "lengthIn": 10.00,
                "widthIn": 8.00,
                "heightIn": 4.00
            }
            """.formatted(listingId);

        mockMvc.perform(
                post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        ).andExpect(status().isCreated());
    }

    @Test
    void createListingReturns400WhenRequiredFieldIsMissing()
            throws Exception {

        String requestBody = """
            {
                "sellerId": "%s",
                "description": "Solid oak dining table",
                "category": "FURNITURE",
                "city": "Boston",
                "state": "MA",
                "zipCode": "02115",
                "price": 45.00,
                "weightOz": 32.00,
                "lengthIn": 10.00,
                "widthIn": 8.00,
                "heightIn": 4.00
            }
            """.formatted(UUID.randomUUID());

        mockMvc.perform(
                post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        ).andExpect(status().isBadRequest());
    }

    @Test
    void removeListingReturns204ForSuccessfulRemoval()
            throws Exception {

        UUID listingId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        when(listingService.removeListing(
                listingId,
                sellerId
        )).thenReturn(null);

        mockMvc.perform(
                        delete("/api/listings/{listingId}", listingId)
                                .header("X-User-Id", sellerId.toString())
                )
                .andExpect(status().isNoContent());

        verify(listingService).removeListing(
                listingId,
                sellerId
        );
    }

    @Test
    void removeListingReturns403ForNonOwner()
            throws Exception {

        UUID listingId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(listingService.removeListing(
                listingId,
                userId
        )).thenThrow(
                new ListingOwnershipException(listingId)
        );

        mockMvc.perform(
                        delete("/api/listings/{listingId}", listingId)
                                .header("X-User-Id", userId.toString())
                )
                .andExpect(status().isForbidden());
    }

    @Test
    void removeListingReturns400WhenUserHeaderIsMissing()
            throws Exception {

        UUID listingId = UUID.randomUUID();

        mockMvc.perform(
                        delete("/api/listings/{listingId}", listingId)
                )
                .andExpect(status().isBadRequest());
    }

}