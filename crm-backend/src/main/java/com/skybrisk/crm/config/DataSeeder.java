package com.skybrisk.crm.config;

import com.skybrisk.crm.model.*;
import com.skybrisk.crm.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@ConditionalOnProperty(name = "crm.seed.enabled", havingValue = "true", matchIfMissing = false)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final LeadRepository leadRepository;
    private final TaskRepository taskRepository;
    private final SaleRepository saleRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            UserRepository userRepository,
            CustomerRepository customerRepository,
            LeadRepository leadRepository,
            TaskRepository taskRepository,
            SaleRepository saleRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.leadRepository = leadRepository;
        this.taskRepository = taskRepository;
        this.saleRepository = saleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = userRepository.save(new User(
                "Aarav Sharma",
                "admin@crm.com",
                passwordEncoder.encode("admin123"),
                Role.ADMIN
        ));
        User salesRep1 = userRepository.save(new User(
                "Priya Verma",
                "sales@crm.com",
                passwordEncoder.encode("sales123"),
                Role.SALES
        ));
        User salesRep2 = userRepository.save(new User(
                "Rohan Mehta",
                "rohan@crm.com",
                passwordEncoder.encode("sales123"),
                Role.SALES
        ));

        Customer c1 = new Customer();
        c1.setName("Ananya Patel");
        c1.setEmail("ananya@techvision.in");
        c1.setPhone("+91-9876543210");
        c1.setCompany("TechVision Pvt Ltd");
        c1.setAddress("Bengaluru, Karnataka");
        c1.setAssignedSalesRep(salesRep1);
        c1.setNotes("Enterprise CRM evaluation completed; prefers quarterly billing.");
        c1 = customerRepository.save(c1);

        Customer c2 = new Customer();
        c2.setName("Vikram Singh");
        c2.setEmail("vikram@apexlogistics.in");
        c2.setPhone("+91-9811122233");
        c2.setCompany("Apex Logistics");
        c2.setAddress("Mumbai, Maharashtra");
        c2.setAssignedSalesRep(salesRep2);
        c2.setNotes("Looking to onboard 25 regional sales executives.");
        c2 = customerRepository.save(c2);

        Customer c3 = new Customer();
        c3.setName("Neha Kapoor");
        c3.setEmail("neha@brightretail.in");
        c3.setPhone("+91-9900112233");
        c3.setCompany("Bright Retail Co.");
        c3.setAddress("Delhi NCR");
        c3.setAssignedSalesRep(salesRep1);
        c3.setNotes("Follow up for annual renewal discount.");
        c3 = customerRepository.save(c3);

        // Sample Leads
        Lead l1 = new Lead();
        l1.setName("Siddharth Rao");
        l1.setContactInfo("siddharth@finedge.in | +91-9700112200");
        l1.setSource(LeadSource.WEB);
        l1.setStatus(LeadStatus.NEW);
        l1.setAssignedSalesRep(salesRep1);
        leadRepository.save(l1);

        Lead l2 = new Lead();
        l2.setName("Kavita Joshi");
        l2.setContactInfo("kavita@cloudspark.in | +91-9655443322");
        l2.setSource(LeadSource.REFERRAL);
        l2.setStatus(LeadStatus.CONTACTED);
        l2.setAssignedSalesRep(salesRep1);
        leadRepository.save(l2);

        Lead l3 = new Lead();
        l3.setName("Arjun Nair");
        l3.setContactInfo("arjun@greenwave.in | +91-9844556677");
        l3.setSource(LeadSource.ADS);
        l3.setStatus(LeadStatus.CONVERTED);
        l3.setAssignedSalesRep(salesRep2);
        leadRepository.save(l3);

        Lead l4 = new Lead();
        l4.setName("Meera Iyer");
        l4.setContactInfo("meera@urbanfit.in | +91-9512345678");
        l4.setSource(LeadSource.WEB);
        l4.setStatus(LeadStatus.LOST);
        l4.setAssignedSalesRep(salesRep2);
        leadRepository.save(l4);

        // Sample Tasks
        Task t1 = new Task();
        t1.setTitle("Send revised proposal to TechVision");
        t1.setDescription("Include multi-branch support pricing and onboarding SLA.");
        t1.setDueDate(LocalDate.now().plusDays(1));
        t1.setPriority(TaskPriority.HIGH);
        t1.setStatus(TaskStatus.OPEN);
        t1.setAssignedTo(salesRep1);
        taskRepository.save(t1);

        Task t2 = new Task();
        t2.setTitle("Schedule demo call with Kavita Joshi");
        t2.setDescription("Walk through lead pipeline and role permissions.");
        t2.setDueDate(LocalDate.now().plusDays(3));
        t2.setPriority(TaskPriority.MEDIUM);
        t2.setStatus(TaskStatus.IN_PROGRESS);
        t2.setAssignedTo(salesRep1);
        taskRepository.save(t2);

        Task t3 = new Task();
        t3.setTitle("Review Q4 sales forecast");
        t3.setDescription("Audit Closed-Won vs Negotiation deals across team.");
        t3.setDueDate(LocalDate.now().minusDays(1));
        t3.setPriority(TaskPriority.HIGH);
        t3.setStatus(TaskStatus.OPEN);
        t3.setAssignedTo(admin);
        taskRepository.save(t3);

        Task t4 = new Task();
        t4.setTitle("Share contract draft with Apex Logistics");
        t4.setDescription("Send NDA and annual subscription agreement.");
        t4.setDueDate(LocalDate.now().plusDays(2));
        t4.setPriority(TaskPriority.MEDIUM);
        t4.setStatus(TaskStatus.COMPLETED);
        t4.setAssignedTo(salesRep2);
        taskRepository.save(t4);

        // Sample Sales
        Sale s1 = new Sale();
        s1.setCustomer(c1);
        s1.setAmount(new BigDecimal("185000.00"));
        s1.setStatus(SaleStatus.NEGOTIATION);
        s1.setDate(LocalDate.now().minusDays(4));
        s1.setAssignedSalesRep(salesRep1);
        saleRepository.save(s1);

        Sale s2 = new Sale();
        s2.setCustomer(c2);
        s2.setAmount(new BigDecimal("320000.00"));
        s2.setStatus(SaleStatus.CLOSED_WON);
        s2.setDate(LocalDate.now().minusDays(10));
        s2.setAssignedSalesRep(salesRep2);
        saleRepository.save(s2);

        Sale s3 = new Sale();
        s3.setCustomer(c3);
        s3.setAmount(new BigDecimal("95000.00"));
        s3.setStatus(SaleStatus.PROPOSAL);
        s3.setDate(LocalDate.now().minusDays(2));
        s3.setAssignedSalesRep(salesRep1);
        saleRepository.save(s3);

        Sale s4 = new Sale();
        s4.setCustomer(c1);
        s4.setAmount(new BigDecimal("72000.00"));
        s4.setStatus(SaleStatus.CLOSED_LOST);
        s4.setDate(LocalDate.now().minusDays(18));
        s4.setAssignedSalesRep(salesRep1);
        saleRepository.save(s4);

        log.info("Seeded sample CRM data. Demo accounts: admin@crm.com / admin123, sales@crm.com / sales123");
    }
}
