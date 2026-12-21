package com.example.demo.service;

import com.example.demo.dto.mapper.CustomerMapper;
import com.example.demo.dto.request.CustomerRequest;
import com.example.demo.dto.response.CustomerResponse;
import com.example.demo.model.Customer;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.CustomerRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Example;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customers;
    private final BookingRepository bookings;
    private final CustomerMapper mapper;

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        checkPhone(request.phoneNumber());
        Customer customer = mapper.toEntity(request);
        return mapper.toResponse(customers.save(customer));
    }

    public List<CustomerResponse> getAllCustomers() {
        return customers.findAll().stream().map(mapper::toResponse).toList();
    }

    public CustomerResponse getCustomerById(Integer id) {
        return mapper.toResponse(requireCustomer(id));
    }

    public List<CustomerResponse> findByFullName(String firstName, String lastName, String patronymic) {
        if (firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Укажите имя и фамилию");
        }
        if (patronymic == null) {
            Customer example = new Customer();
            example.setFirstName(firstName);
            example.setLastName(lastName);
            return customers.findAll(Example.of(example)).stream()
                    .filter(customer -> customer.getPatronymic() == null)
                    .map(mapper::toResponse).toList();
        }
        return customers.findByFullName(firstName, lastName, patronymic)
                .stream().map(mapper::toResponse).toList();
    }

    public List<CustomerResponse> findCustomersByTrip(Integer tripId) {
        return customers.findCustomersByTrip(tripId).stream().map(mapper::toResponse).toList();
    }

    @Transactional
    public CustomerResponse updateCustomer(Integer id, CustomerRequest request) {
        Customer customer = requireCustomer(id);
        if (!customer.getPhoneNumber().equals(request.phoneNumber())) {
            checkPhone(request.phoneNumber());
        }
        mapper.updateEntity(customer, request);
        return mapper.toResponse(customer);
    }

    @Transactional
    public void deleteCustomer(Integer id) {
        Customer customer = requireCustomer(id);
        if (!bookings.findByCustomerId(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "У покупателя есть бронирования");
        }
        customers.delete(customer);
    }

    private Customer requireCustomer(Integer id) {
        return customers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Покупатель не найден, ID " + id));
    }

    private void checkPhone(String phone) {
        if (customers.existsByPhoneNumber(phone)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Номер телефона уже зарегистрирован");
        }
    }
}
