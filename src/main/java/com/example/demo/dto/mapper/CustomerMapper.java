package com.example.demo.dto.mapper;

import com.example.demo.dto.request.CustomerRequest;
import com.example.demo.dto.response.CustomerResponse;
import com.example.demo.model.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public Customer toEntity(CustomerRequest request) {
        Customer customer = new Customer();
        updateEntity(customer, request);
        return customer;
    }

    public void updateEntity(Customer customer, CustomerRequest request) {
        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setPatronymic(request.patronymic());
        customer.setBirthDate(request.birthDate());
        customer.setEmail(request.email());
        customer.setPhoneNumber(request.phoneNumber());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getPatronymic(),
                customer.getBirthDate(),
                customer.getEmail(),
                customer.getPhoneNumber()
        );
    }
}
