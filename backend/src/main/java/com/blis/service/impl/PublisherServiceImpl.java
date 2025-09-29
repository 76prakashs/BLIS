package com.blis.service.impl;

import com.blis.dto.UpdatePublisherRequestDTO;
import com.blis.mapper.PublisherMapper;
import com.blis.model.Publisher;
import com.blis.repository.PublisherRepository;
import com.blis.service.PublisherService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityNotFoundException;

import java.util.List;
import java.util.Optional;

@Service
public class PublisherServiceImpl implements PublisherService {
    
    private final PublisherRepository publisherRepository;
    private final PublisherMapper publisherMapper;

    public PublisherServiceImpl(PublisherRepository publisherRepository, PublisherMapper publisherMapper) {
        this.publisherRepository = publisherRepository;
        this.publisherMapper = publisherMapper;
    }

    @Override
    public List<Publisher> getAllPublishers() {
        return publisherRepository.findAll();
    }

    @Override
    public Optional<Publisher> getPublisherById(Long id) {
        return publisherRepository.findById(id);
    }

    @Override
    public List<Publisher> getActivePublishers() {
        return publisherRepository.findByActiveTrue();
    }

    @Override
    @Transactional
    public Publisher createPublisher(Publisher publisher) {
        publisher.setActive(true);
        return publisherRepository.save(publisher);
    }

    @Override
    @Transactional
    public Publisher updatePublisher(Long id, UpdatePublisherRequestDTO updateRequest) {
        Publisher publisher = publisherRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Publisher not found with id: " + id));

        publisherMapper.updateEntityFromDTO(publisher, updateRequest);
        return publisherRepository.save(publisher);
    }

    @Override
    @Transactional
    public void deactivatePublisher(Long id) {
        Publisher publisher = publisherRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Publisher not found with id: " + id));
            
        publisher.setActive(false);
        publisherRepository.save(publisher);
    }
}
