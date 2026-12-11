package com.marketplace.listing.repository;

import com.marketplace.listing.domain.Category;
import com.marketplace.listing.domain.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ListingRepository
        extends JpaRepository<Listing, UUID> {

    @Query("""
            SELECT listing
            FROM Listing listing
            WHERE listing.status =
                  com.marketplace.listing.domain.ListingStatus.AVAILABLE
              AND (
                  :category IS NULL
                  OR listing.category = :category
              )
              AND (
                  :name IS NULL
                  OR LOWER(listing.name)
                     LIKE LOWER(CONCAT('%', :name, '%'))
              )
              AND (
                  :keyword IS NULL
                  OR LOWER(listing.description)
                     LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            """)
    List<Listing> searchAvailableListings(
            @Param("category") Category category,
            @Param("name") String name,
            @Param("keyword") String keyword
    );
}