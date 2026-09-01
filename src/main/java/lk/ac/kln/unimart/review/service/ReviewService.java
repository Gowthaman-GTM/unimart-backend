package lk.ac.kln.unimart.review.service;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lk.ac.kln.unimart.common.exception.ConflictException;
import lk.ac.kln.unimart.common.exception.ForbiddenException;
import lk.ac.kln.unimart.common.exception.ResourceNotFoundException;
import lk.ac.kln.unimart.order.model.Order;
import lk.ac.kln.unimart.order.model.OrderStatus;
import lk.ac.kln.unimart.order.repository.OrderRepository;
import lk.ac.kln.unimart.review.dto.ReviewCreateRequest;
import lk.ac.kln.unimart.review.dto.ReviewResponse;
import lk.ac.kln.unimart.review.dto.ReviewUpdateRequest;
import lk.ac.kln.unimart.review.model.Review;
import lk.ac.kln.unimart.review.repository.ReviewRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviews;
    private final OrderRepository orders;

    public ReviewService(ReviewRepository reviews, OrderRepository orders) {
        this.reviews = reviews;
        this.orders = orders;
    }

    @Transactional
    public ReviewResponse create(ReviewCreateRequest request, String email) {
        Order order = orders.findById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.COMPLETED) {
            throw new ConflictException("Only completed orders can be reviewed");
        }

        if (!order.getBuyer().getUniversityEmail().equalsIgnoreCase(email)) {
            throw new ForbiddenException("Only the buyer can review this order");
        }

        if (reviews.existsByOrderId(order.getId())) {
            throw new ConflictException("This order already has a review");
        }

        Review review = new Review();
        review.setOrder(order);
        review.setReviewer(order.getBuyer());
        review.setReviewee(order.getSeller());
        review.setRating(request.rating());
        review.setComment(normalize(request.comment()));
        review.setCreatedAt(Instant.now());
        review.setUpdatedAt(Instant.now());

        return toResponse(reviews.save(review));
    }

    @Transactional
    public ReviewResponse update(Long id, ReviewUpdateRequest request, String email) {
        Review review = reviews.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if (!review.getReviewer().getUniversityEmail().equalsIgnoreCase(email)) {
            throw new ForbiddenException("You can only update your own review");
        }

        review.setRating(request.rating());
        review.setComment(normalize(request.comment()));
        review.setUpdatedAt(Instant.now());

        return toResponse(reviews.save(review));
    }

    @Transactional
    public void delete(Long id, String email) {
        Review review = reviews.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if (!review.getReviewer().getUniversityEmail().equalsIgnoreCase(email)) {
            throw new ForbiddenException("You can only delete your own review");
        }

        reviews.delete(review);
    }

    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsForListing(Long listingId, Pageable pageable) {
        int pageSize = Math.min(pageable.getPageSize(), 50);
        Pageable cappedPageable = PageRequest.of(pageable.getPageNumber(), pageSize, pageable.getSort());
        return reviews.findByOrderListingId(listingId, cappedPageable).map(this::toResponse);
    }

    private String normalize(String text) {
        return text != null ? text.trim() : null;
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getOrder().getId(),
                review.getReviewer().getId(),
                review.getReviewer().getFullName(),
                review.getReviewee().getId(),
                review.getReviewee().getFullName(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
