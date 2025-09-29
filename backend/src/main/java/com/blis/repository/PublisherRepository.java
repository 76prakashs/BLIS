package com.blis.repository;

import com.blis.model.Publisher;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PublisherRepository extends JpaRepository<Publisher, Long> {
    List<Publisher> findByActiveTrue();
}
