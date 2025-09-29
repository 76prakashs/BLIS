package com.blis.service;

import com.blis.dto.UpdatePublisherRequestDTO;
import com.blis.model.Publisher;
import java.util.List;
import java.util.Optional;

public interface PublisherService {
    List<Publisher> getAllPublishers();
    List<Publisher> getActivePublishers();
    Optional<Publisher> getPublisherById(Long id);
    Publisher createPublisher(Publisher publisher);
    Publisher updatePublisher(Long id, UpdatePublisherRequestDTO updateRequest);
    void deactivatePublisher(Long id);
}
