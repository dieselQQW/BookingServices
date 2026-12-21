package com.example.demo.repository;

import com.example.demo.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    boolean existsByPhoneNumber(String phoneNum);
    @Query("SELECT c " +
            "FROM Customer c " +
            "WHERE c.first_name = :firstName " +
            "AND c.last_name = :secondName " +
            "AND c.patronymic = :patronymic ")
    List<Customer> findByFullName(@Param("firstName") String firstName,
                                  @Param("secondName") String secondName,
                                  @Param("patronymic") String patronymic);
    @Query("SELECT DISTINCT c " +
            "FROM Booking b " +
            "JOIN b.customer c " +
            "JOIN b.trip t " +
            "WHERE t.id = :tripId ")
    List<Customer> findCustomersByTrip(@Param("tripId") Integer tripId);
}
