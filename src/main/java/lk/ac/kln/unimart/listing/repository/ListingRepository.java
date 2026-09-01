package lk.ac.kln.unimart.listing.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import lk.ac.kln.unimart.listing.model.Listing;
import lk.ac.kln.unimart.listing.model.ListingStatus;

public interface ListingRepository extends JpaRepository<Listing, Long>, JpaSpecificationExecutor<Listing> {
    Optional<Listing> findByIdAndStatusNot(Long id, ListingStatus status);
}
