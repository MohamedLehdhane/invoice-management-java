package com.example.demoApp.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class ClientEntrepriseTest {

    @Test
    void testCalculRemiseEntreprise() {
        ClientEntreprise client =
                new ClientEntreprise("E001", "Tech SARL", 5000, 5);

        double remise = client.calculerRemise(5000);

        assertEquals(500, remise); // 10%
    }
}
