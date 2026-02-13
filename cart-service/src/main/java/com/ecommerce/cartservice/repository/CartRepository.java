package com.ecommerce.cartservice.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.ecommerce.cartservice.model.Cart;

@Repository
public interface CartRepository extends CrudRepository<Cart, String> {
    // Standard CRUD operations are provided by CrudRepository
    // Custom query methods can be added here if needed
}
