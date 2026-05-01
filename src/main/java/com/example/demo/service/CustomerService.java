package com.example.demo.service;

import com.example.demo.entity.Customer;
import com.example.demo.entity.Address;
import com.example.demo.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository repo;

    public CustomerService(CustomerRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public Customer createCustomer(Customer c) {
        return repo.save(c);
    }

    public List<Customer> getAll() {
        return (List<Customer>) repo.findAll();
    }

    public Customer getById(Long id) {
        return repo.findById(id).orElseThrow();
    }

    @Transactional
    public Customer addAddress(Long customerId, Address address) {
        Customer c = repo.findById(customerId).orElseThrow();
        c.getAddresses().add(address);
        return repo.save(c);
    }
}
