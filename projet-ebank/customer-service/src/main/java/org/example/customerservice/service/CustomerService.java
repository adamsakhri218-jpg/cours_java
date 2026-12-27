package org.example.customerservice.service;

import jakarta.persistence.Id;
import org.example.customerservice.entities.Customer;
import org.example.customerservice.repository.CustomerRepository;
import org.springaicommunity.mcp.annotation.McpTool;
import org.springaicommunity.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class CustomerService {
    private CustomerRepository customerRepository ;
    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository ;
    }
    @McpTool(description = "Get all customers (id, name, email)")
    public List<Customer> getAllCustomers(){
        return customerRepository.findAll();
    }

    @McpTool(description = "Find a customer by its id")
    public Customer findCustomerById(@McpToolParam(description = "The customer id") Long id){
        return customerRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Customer Not found"));
    }
    @McpTool(description = "Save a new customer")
    public Customer saveCustomer(@McpToolParam(description = "The customer to save, with its name and its email (the id is generated)") Customer customer){
        // l'id est genere par la base : on ignore celui que le LLM pourrait inventer
        customer.setId(null);
        return customerRepository.save(customer);
    }
}
