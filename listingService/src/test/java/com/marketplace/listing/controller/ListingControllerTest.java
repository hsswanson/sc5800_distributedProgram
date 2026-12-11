package com.marketplace.listing.controller;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import com.marketplace.listing.service.ListingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class ListingControllerTest {

    @Mock
    private ListingService listingService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ListingController controller =
                new ListingController(listingService);

        mockMvc = standaloneSetup(controller).build();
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
}