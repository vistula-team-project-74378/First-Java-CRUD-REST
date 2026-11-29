package pl.vistula.crud.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pl.vistula.crud.customer.Customer;
import pl.vistula.crud.customer.CustomerRepository;

@Component
public class SampleDataInitializer implements CommandLineRunner {

    private final CustomerRepository repository;

    public SampleDataInitializer(CustomerRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }
        repository.save(new Customer("John", "Kowalski", "john.kowalski@example.com"));
        repository.save(new Customer("Anna", "Nowak", "anna.nowak@example.com"));
        repository.save(new Customer("Piotr", "Zielinski", "piotr.zielinski@example.com"));
    }
}
