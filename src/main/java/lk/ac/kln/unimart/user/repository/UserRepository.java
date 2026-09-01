package lk.ac.kln.unimart.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import lk.ac.kln.unimart.user.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUniversityEmail(String universityEmail);
    boolean existsByUniversityEmail(String universityEmail);
}
