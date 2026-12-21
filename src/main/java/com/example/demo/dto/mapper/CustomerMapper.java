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
        customer.setFirst_name(request.firstName());
        customer.setLast_name(request.lastName());
        customer.setPatronymic(request.patronymic());
        customer.setBirth_date(request.birthDate());
        customer.setEmail(request.email());
        customer.getPhone_num(request.phoneNumber());
    }

    public CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirst_name(),
                customer.getLast_name(),
                customer.getPatronymic(),
                customer.getBirth_date(),
                customer.getEmail(),
                customer.getPhone_num()
        );
    }
}
