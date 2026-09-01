package lk.ac.kln.unimart.review.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import lk.ac.kln.unimart.review.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    boolean existsByOrderId(Long orderId);
    Page<Review> findByOrderListingId(Long listingId, Pageable pageable);
    Page<Review> findByRevieweeId(Long revieweeId, Pageable pageable);
}
