package com.krishisheba.config;

import com.krishisheba.model.Equipment;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.model.User;
import com.krishisheba.model.UserRole;
import com.krishisheba.repository.EquipmentRepository;
import com.krishisheba.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@Profile("dev")
public class DevelopmentDataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final PasswordEncoder passwordEncoder;

    public DevelopmentDataLoader(UserRepository userRepository, EquipmentRepository equipmentRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            System.out.println("Loading development data...");
            loadUsers();
            loadEquipment();
            System.out.println("Development data loaded successfully.");
        }
    }

    private void loadUsers() {
        // Create Admin
        User admin = new User("admin", "admin@krishisheba.com", passwordEncoder.encode("admin123"), UserRole.ADMIN);
        admin.setFullName("System Admin");
        userRepository.save(admin);

        // Create Retailer
        User retailer = new User("retailer1", "retailer1@krishisheba.com", passwordEncoder.encode("retailer123"), UserRole.RETAILER);
        retailer.setFullName("John's Equipments");
        userRepository.save(retailer);

        // Create Farmers
        User farmer1 = new User("farmer1", "farmer1@krishisheba.com", passwordEncoder.encode("farmer123"), UserRole.FARMER);
        farmer1.setFullName("Ali Hossain");
        userRepository.save(farmer1);

        User farmer2 = new User("farmer2", "farmer2@krishisheba.com", passwordEncoder.encode("farmer123"), UserRole.FARMER);
        farmer2.setFullName("Rahim Uddin");
        userRepository.save(farmer2);
    }

    private void loadEquipment() {
        User retailer = userRepository.findByUsernameIgnoreCase("retailer1").orElseThrow();

        Equipment e1 = new Equipment("John Deere 5050D", "Powerful 50HP tractor suitable for heavy plowing", EquipmentType.TRACTOR, new BigDecimal("1500.00"), 2, retailer);
        e1.setAvailable(true);
        equipmentRepository.save(e1);

        Equipment e2 = new Equipment("Kubota DC-70G", "Combine harvester for rice and wheat", EquipmentType.HARVESTER, new BigDecimal("3500.00"), 1, retailer);
        e2.setAvailable(true);
        equipmentRepository.save(e2);

        Equipment e3 = new Equipment("Honda WB30X", "High-pressure water pump for irrigation", EquipmentType.IRRIGATION, new BigDecimal("500.00"), 5, retailer);
        e3.setAvailable(true);
        equipmentRepository.save(e3);

        Equipment e4 = new Equipment("Dongfeng 12HP", "Walk-behind power tiller for small farms", EquipmentType.TILLER, new BigDecimal("800.00"), 3, retailer);
        e4.setAvailable(true);
        equipmentRepository.save(e4);

        Equipment e5 = new Equipment("Disc Plow 3-Bottom", "Heavy-duty disc plow attachment", EquipmentType.PLOW, new BigDecimal("300.00"), 4, retailer);
        e5.setAvailable(true);
        equipmentRepository.save(e5);
    }
}
