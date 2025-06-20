package com.quest.etna.mapper;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressMapperTest {
    private final AddressMapper mapper = AddressMapper.INSTANCE;

    @Test
    void testToAddressDto() {
        User user = new User();
        user.setId(42);
        Address address = new Address();
        address.setId(1);
        address.setStreet("rue de la paix");
        address.setPostalCode("75000");
        address.setCity("Paris");
        address.setCountry("France");
        address.setUser(user);

        AddressDto dto = mapper.toAddressDto(address);
        assertNotNull(dto);
        assertEquals(address.getId(), dto.getId());
        assertEquals(address.getStreet(), dto.getStreet());
        assertEquals(address.getPostalCode(), dto.getPostalCode());
        assertEquals(address.getCity(), dto.getCity());
        assertEquals(address.getCountry(), dto.getCountry());
        assertEquals(user.getId(), dto.getUserId());
    }

    @Test
    void testToAddress() {
        AddressDto dto = new AddressDto();
        dto.setStreet("rue de la paix");
        dto.setPostalCode("75000");
        dto.setCity("Paris");
        dto.setCountry("France");
        dto.setUserId(42);

        Address address = mapper.toAddress(dto);
        assertNotNull(address);
        assertEquals(dto.getStreet(), address.getStreet());
        assertEquals(dto.getPostalCode(), address.getPostalCode());
        assertEquals(dto.getCity(), address.getCity());
        assertEquals(dto.getCountry(), address.getCountry());
        // id et user sont ignorés par le mapping
        assertNull(address.getId());
        assertNull(address.getUser());
    }
} 