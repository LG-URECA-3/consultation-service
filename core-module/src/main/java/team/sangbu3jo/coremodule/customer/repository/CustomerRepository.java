package team.sangbu3jo.coremodule.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.customer.domain.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByName(String name);
    List<Customer> findAllByNameAndPhoneHash(String name, String phoneHash);
}
