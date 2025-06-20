package com.quest.etna.dto;

import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AddressDtoTest {
    @Test
    void testGettersSettersEqualsHashCodeToString() {
        AddressDto dto1 = new AddressDto();
        dto1.setId(1);
        dto1.setStreet("rue de la paix");
        dto1.setPostalCode("75000");
        dto1.setCity("Paris");
        dto1.setCountry("France");
        dto1.setUserId(42);

        AddressDto dto2 = new AddressDto();
        dto2.setId(1);
        dto2.setStreet("rue de la paix");
        dto2.setPostalCode("75000");
        dto2.setCity("Paris");
        dto2.setCountry("France");
        dto2.setUserId(42);

        assertEquals(dto1, dto2);
        assertEquals(dto1.hashCode(), dto2.hashCode());
        assertEquals("Paris", dto1.getCity());
        assertTrue(dto1.toString().contains("Paris"));
    }

    @Test
    void testConstructorFromAddress() {
        User user = new User();
        user.setId(42);
        Address address = new Address();
        address.setId(1);
        address.setStreet("rue de la paix");
        address.setPostalCode("75000");
        address.setCity("Paris");
        address.setCountry("France");
        address.setUser(user);

        AddressDto dto = new AddressDto(address);
        assertEquals(address.getId(), dto.getId());
        assertEquals(address.getStreet(), dto.getStreet());
        assertEquals(address.getPostalCode(), dto.getPostalCode());
        assertEquals(address.getCity(), dto.getCity());
        assertEquals(address.getCountry(), dto.getCountry());
        assertEquals(user.getId(), dto.getUserId());
    }
} 