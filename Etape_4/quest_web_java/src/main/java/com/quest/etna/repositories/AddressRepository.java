package main.java.com.quest.etna.repositories;

import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends CrudRepository<Address, Long> {
    
    List<Address> findByUser(User user);
    
    Optional<Address> findByIdAndUser(Long id, User user);
}
