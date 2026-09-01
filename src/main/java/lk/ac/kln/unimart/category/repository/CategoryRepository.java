package lk.ac.kln.unimart.category.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.ac.kln.unimart.category.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByIdAndActiveTrue(Long id);
}
