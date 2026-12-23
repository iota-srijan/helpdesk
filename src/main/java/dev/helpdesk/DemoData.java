package dev.helpdesk;

import dev.helpdesk.ticket.Customer;
import dev.helpdesk.ticket.CustomerRepository;
import dev.helpdesk.ticket.Ticket;
import dev.helpdesk.ticket.TicketRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Fills the database at startup. No randomness, so the numbers are the same in every demo. */
@Component
public class DemoData implements ApplicationRunner {

    private static final int CUSTOMERS = 120;
    private static final String[] FIRST = {"Aarav", "Diya", "Kabir", "Meera", "Rohan", "Isha", "Vivaan", "Anika",
            "Arjun", "Sara", "Dev", "Nisha"};
    private static final String[] LAST = {"Sharma", "Iyer", "Khan", "Das", "Patel", "Reddy", "Bose", "Gill",
            "Nair", "Joshi"};
    private static final String[] SUBJECTS = {"Payment went through twice", "Cannot reset my password",
            "Order shows delivered but I never got it", "App closes when I upload a photo",
            "Need a GST invoice", "Coupon is not applied at checkout", "Please change my delivery address"};
    private static final String[] REPLIES = {"Thanks for writing in. We are looking into this.",
            "Could you share a screenshot?", "Sent it just now, please check.",
            "This is fixed on our side. Does it work for you?"};

    private final CustomerRepository customers;
    private final TicketRepository tickets;
    private final int ticketCount;

    public DemoData(CustomerRepository customers, TicketRepository tickets,
                    @Value("${helpdesk.demo-tickets}") int ticketCount) {
        this.customers = customers;
        this.tickets = tickets;
        this.ticketCount = ticketCount;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Customer> people = new ArrayList<>();
        for (int i = 0; i < CUSTOMERS; i++) {
            people.add(new Customer(FIRST[i % FIRST.length] + " " + LAST[i / FIRST.length]));
        }
        customers.saveAll(people);

        LocalDateTime start = LocalDateTime.of(2026, 12, 1, 9, 0);
        for (int i = 0; i < ticketCount; i++) {
            Ticket ticket = new Ticket(SUBJECTS[i % SUBJECTS.length], people.get(i % CUSTOMERS));
            // 0 to 4 replies, so some tickets have none
            for (int r = 0; r < i % 5; r++) {
                ticket.reply(REPLIES[r], start.plusMinutes(i * 30L + r * 7L));
            }
            if (i % 4 == 0) {
                ticket.close();
            }
            tickets.save(ticket);
        }
    }
}
