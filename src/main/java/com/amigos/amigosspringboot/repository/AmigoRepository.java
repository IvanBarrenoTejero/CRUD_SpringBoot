package com.amigos.amigosspringboot.repository;

import com.amigos.amigosspringboot.model.Amigo;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AmigoRepository extends MongoRepository<Amigo, String> {
}