package com.krishisheba.config;

import com.krishisheba.model.Equipment;
import com.krishisheba.model.EquipmentType;
import com.krishisheba.model.User;
import com.krishisheba.model.UserRole;
import com.krishisheba.repository.EquipmentRepository;
import com.krishisheba.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            User retailer = new User();
            retailer.setUsername("retailer");
            retailer.setEmail("retailer@krishisheba.com");
            retailer.setPasswordHash(passwordEncoder.encode("password"));
            retailer.setFullName("Default Retailer");
            retailer.setRole(UserRole.RETAILER);
            userRepository.save(retailer);

            Equipment equipment1 = new Equipment();
            equipment1.setName("John Deere 5050D Tractor");
            equipment1.setDescription("Powerful 50HP tractor perfect for plowing, tilling, and general farm operations. Fuel efficient and reliable for medium-sized farms.");
            equipment1.setType(EquipmentType.TRACTOR);
            equipment1.setBrand("John Deere");
            equipment1.setModel("5050D");
            equipment1.setManufactureYear("2020");
            equipment1.setPricePerDay(new BigDecimal("5000"));
            equipment1.setRetailer(retailer);
            equipment1.setApproved(true);
            equipment1.setAvailable(true);
            equipment1.setQuantity(5);
            equipment1.setAvailableQuantity(5);
            equipment1.setCity("Dhaka");
            equipment1.setDistrict("Dhaka");
            equipment1.setAddress("Savar, Dhaka");
            equipment1.setContactNumber("+8801712345678");
            equipment1.setSpecifications("50HP, 4WD, Power Steering, 12F+3R Transmission");
            equipment1.setRequiresOperator(false);
            equipment1.setRequiresDeposit(true);
            equipment1.setDepositAmount(new BigDecimal("10000"));
            equipment1.setMinimumRentalDays(1);
            equipment1.setMaximumRentalDays(30);
            equipmentRepository.save(equipment1);

            Equipment equipment2 = new Equipment();
            equipment2.setName("Mahindra Arjun 605 DI Harvester");
            equipment2.setDescription("High-efficiency combine harvester suitable for rice, wheat, and corn. Advanced threshing system with minimal grain loss.");
            equipment2.setType(EquipmentType.HARVESTER);
            equipment2.setBrand("Mahindra");
            equipment2.setModel("Arjun 605 DI");
            equipment2.setManufactureYear("2021");
            equipment2.setPricePerDay(new BigDecimal("10000"));
            equipment2.setRetailer(retailer);
            equipment2.setApproved(true);
            equipment2.setAvailable(true);
            equipment2.setQuantity(3);
            equipment2.setAvailableQuantity(3);
            equipment2.setCity("Chittagong");
            equipment2.setDistrict("Chittagong");
            equipment2.setAddress("Agrabad, Chittagong");
            equipment2.setContactNumber("+8801812345679");
            equipment2.setSpecifications("60HP, 4-cylinder engine, 14ft cutting width, grain tank capacity 1200kg");
            equipment2.setRequiresOperator(true);
            equipment2.setOperatorCostPerDay(new BigDecimal("1500"));
            equipment2.setRequiresDeposit(true);
            equipment2.setDepositAmount(new BigDecimal("25000"));
            equipment2.setMinimumRentalDays(1);
            equipment2.setMaximumRentalDays(15);
            equipmentRepository.save(equipment2);

            // Add more equipment to reach 10-12 items
            Equipment equipment3 = new Equipment();
            equipment3.setName("Heavy Duty Moldboard Plow");
            equipment3.setDescription("Professional moldboard plow for deep soil preparation. Ideal for breaking hard soil and preparing fields for planting.");
            equipment3.setType(EquipmentType.PLOW);
            equipment3.setBrand("Lemken");
            equipment3.setModel("Juwel 7");
            equipment3.setManufactureYear("2019");
            equipment3.setPricePerDay(new BigDecimal("3000"));
            equipment3.setRetailer(retailer);
            equipment3.setApproved(true);
            equipment3.setAvailable(true);
            equipment3.setQuantity(8);
            equipment3.setAvailableQuantity(8);
            equipment3.setCity("Sylhet");
            equipment3.setDistrict("Sylhet");
            equipment3.setAddress("Zindabazar, Sylhet");
            equipment3.setContactNumber("+8801912345680");
            equipment3.setSpecifications("7-furrow, reversible, hydraulic adjustment, working width 2.45m");
            equipment3.setRequiresOperator(false);
            equipment3.setRequiresDeposit(true);
            equipment3.setDepositAmount(new BigDecimal("5000"));
            equipmentRepository.save(equipment3);

            Equipment equipment4 = new Equipment();
            equipment4.setName("Precision Seed Drill");
            equipment4.setDescription("High-precision seeder for accurate seed placement. Suitable for wheat, rice, and vegetable seeds with adjustable spacing.");
            equipment4.setType(EquipmentType.SEEDER);
            equipment4.setBrand("Kuhn");
            equipment4.setModel("Maxima 2");
            equipment4.setManufactureYear("2020");
            equipment4.setPricePerDay(new BigDecimal("2500"));
            equipment4.setRetailer(retailer);
            equipment4.setApproved(true);
            equipment4.setAvailable(true);
            equipment4.setQuantity(6);
            equipment4.setAvailableQuantity(6);
            equipment4.setCity("Rajshahi");
            equipment4.setDistrict("Rajshahi");
            equipment4.setAddress("Boalia, Rajshahi");
            equipment4.setContactNumber("+8801812345681");
            equipment4.setSpecifications("12-row, pneumatic distribution, seed rate 2-400kg/ha, working width 3m");
            equipment4.setRequiresOperator(false);
            equipment4.setRequiresDeposit(true);
            equipment4.setDepositAmount(new BigDecimal("4000"));
            equipmentRepository.save(equipment4);

            Equipment equipment5 = new Equipment();
            equipment5.setName("Field Cultivator");
            equipment5.setDescription("Versatile field cultivator for secondary tillage operations. Perfect for seedbed preparation and weed control.");
            equipment5.setType(EquipmentType.CULTIVATOR);
            equipment5.setBrand("Case IH");
            equipment5.setModel("Tiger-Mate 200");
            equipment5.setManufactureYear("2021");
            equipment5.setPricePerDay(new BigDecimal("2000"));
            equipment5.setRetailer(retailer);
            equipment5.setApproved(true);
            equipment5.setAvailable(true);
            equipment5.setQuantity(4);
            equipment5.setAvailableQuantity(4);
            equipment5.setCity("Khulna");
            equipment5.setDistrict("Khulna");
            equipment5.setAddress("Daulatpur, Khulna");
            equipment5.setContactNumber("+8801712345682");
            equipment5.setSpecifications("15ft working width, spring-loaded shanks, depth control wheels");
            equipment5.setRequiresOperator(false);
            equipment5.setRequiresDeposit(true);
            equipment5.setDepositAmount(new BigDecimal("3000"));
            equipmentRepository.save(equipment5);

            Equipment equipment6 = new Equipment();
            equipment6.setName("Rice Thresher Machine");
            equipment6.setDescription("Efficient rice threshing machine for separating grain from stalks. High capacity with minimal grain damage.");
            equipment6.setType(EquipmentType.THRESHER);
            equipment6.setBrand("Yanmar");
            equipment6.setModel("ST-50");
            equipment6.setManufactureYear("2020");
            equipment6.setPricePerDay(new BigDecimal("4000"));
            equipment6.setRetailer(retailer);
            equipment6.setApproved(true);
            equipment6.setAvailable(true);
            equipment6.setQuantity(2);
            equipment6.setAvailableQuantity(2);
            equipment6.setCity("Barisal");
            equipment6.setDistrict("Barisal");
            equipment6.setAddress("Sadar Road, Barisal");
            equipment6.setContactNumber("+8801912345683");
            equipment6.setSpecifications("50HP engine, 1500kg/hr capacity, grain cleaning system, low breakage rate");
            equipment6.setRequiresOperator(true);
            equipment6.setOperatorCostPerDay(new BigDecimal("800"));
            equipment6.setRequiresDeposit(true);
            equipment6.setDepositAmount(new BigDecimal("8000"));
            equipmentRepository.save(equipment6);

            Equipment equipment7 = new Equipment();
            equipment7.setName("Boom Sprayer");
            equipment7.setDescription("Professional boom sprayer for pesticide and fertilizer application. Uniform coverage with adjustable nozzles.");
            equipment7.setType(EquipmentType.SPRAYER);
            equipment7.setBrand("Hardi");
            equipment7.setModel("Commander 4200");
            equipment7.setManufactureYear("2021");
            equipment7.setPricePerDay(new BigDecimal("1500"));
            equipment7.setRetailer(retailer);
            equipment7.setApproved(true);
            equipment7.setAvailable(true);
            equipment7.setQuantity(10);
            equipment7.setAvailableQuantity(10);
            equipment7.setCity("Rangpur");
            equipment7.setDistrict("Rangpur");
            equipment7.setAddress("Modern Mor, Rangpur");
            equipment7.setContactNumber("+8801812345684");
            equipment7.setSpecifications("4200L tank, 24m boom width, GPS guidance, variable rate application");
            equipment7.setRequiresOperator(false);
            equipment7.setRequiresDeposit(true);
            equipment7.setDepositAmount(new BigDecimal("2500"));
            equipmentRepository.save(equipment7);

            Equipment equipment8 = new Equipment();
            equipment8.setName("Rotary Mower");
            equipment8.setDescription("Heavy-duty rotary mower for cutting grass, weeds, and light brush. Ideal for field maintenance and pasture management.");
            equipment8.setType(EquipmentType.MOWER);
            equipment8.setBrand("Bush Hog");
            equipment8.setModel("SQ720");
            equipment8.setManufactureYear("2020");
            equipment8.setPricePerDay(new BigDecimal("1800"));
            equipment8.setRetailer(retailer);
            equipment8.setApproved(true);
            equipment8.setAvailable(true);
            equipment8.setQuantity(5);
            equipment8.setAvailableQuantity(5);
            equipment8.setCity("Comilla");
            equipment8.setDistrict("Comilla");
            equipment8.setAddress("Kandirpar, Comilla");
            equipment8.setContactNumber("+8801712345685");
            equipment8.setSpecifications("7ft cutting width, 3-blade system, slip clutch protection, rear discharge");
            equipment8.setRequiresOperator(false);
            equipment8.setRequiresDeposit(true);
            equipment8.setDepositAmount(new BigDecimal("2000"));
            equipmentRepository.save(equipment8);

            Equipment equipment9 = new Equipment();
            equipment9.setName("Power Tiller Rotavator");
            equipment9.setDescription("Compact rotavator for small to medium farms. Excellent for soil preparation and mixing organic matter into soil.");
            equipment9.setType(EquipmentType.TILLER);
            equipment9.setBrand("Kubota");
            equipment9.setModel("RT125");
            equipment9.setManufactureYear("2021");
            equipment9.setPricePerDay(new BigDecimal("3500"));
            equipment9.setRetailer(retailer);
            equipment9.setApproved(true);
            equipment9.setAvailable(true);
            equipment9.setQuantity(3);
            equipment9.setAvailableQuantity(3);
            equipment9.setCity("Mymensingh");
            equipment9.setDistrict("Mymensingh");
            equipment9.setAddress("Charpara, Mymensingh");
            equipment9.setContactNumber("+8801912345686");
            equipment9.setSpecifications("12.5HP engine, 125cm working width, adjustable depth, reverse rotation");
            equipment9.setRequiresOperator(false);
            equipment9.setRequiresDeposit(true);
            equipment9.setDepositAmount(new BigDecimal("5000"));
            equipmentRepository.save(equipment9);

            Equipment equipment10 = new Equipment();
            equipment10.setName("Offset Disc Harrow");
            equipment10.setDescription("Heavy-duty offset disc harrow for primary tillage. Breaks up compacted soil and incorporates crop residue effectively.");
            equipment10.setType(EquipmentType.CULTIVATOR);
            equipment10.setBrand("John Deere");
            equipment10.setModel("630");
            equipment10.setManufactureYear("2019");
            equipment10.setPricePerDay(new BigDecimal("2800"));
            equipment10.setRetailer(retailer);
            equipment10.setApproved(true);
            equipment10.setAvailable(true);
            equipment10.setQuantity(4);
            equipment10.setAvailableQuantity(4);
            equipment10.setCity("Jessore");
            equipment10.setDistrict("Jessore");
            equipment10.setAddress("Kotwali, Jessore");
            equipment10.setContactNumber("+8801812345687");
            equipment10.setSpecifications("30-disc configuration, 22-inch discs, hydraulic depth control, 12ft working width");
            equipment10.setRequiresOperator(false);
            equipment10.setRequiresDeposit(true);
            equipment10.setDepositAmount(new BigDecimal("4000"));
            equipmentRepository.save(equipment10);
        }
    }
}
