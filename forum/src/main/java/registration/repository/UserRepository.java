package registration.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import registration.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

    
    List<User> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

}

