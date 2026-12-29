package com.library.bootstrap;

import com.library.entity.Book;
import com.library.mapper.BookMapper;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** A one-copy exercise for an explicitly opted-in, empty local catalog. */
@Component
@Order(110)
@ConditionalOnProperty(prefix = "demo", name = {"enabled", "seed-book"}, havingValue = "true")
public class DemoBookBootstrapRunner implements ApplicationRunner {

    private final BookMapper books;

    public DemoBookBootstrapRunner(BookMapper books) {
        this.books = books;
    }

    @Override
    public void run(ApplicationArguments args) {
        // Count all titles, including off-shelf books. Never reset a loan on restart.
        if (books.countTotalBooks() != 0) {
            return;
        }

        Book sample = new Book();
        sample.setIsbn("DEMO-001");
        sample.setTitle("微型城市交通实验 / Micro City");
        sample.setAuthor("Demo Studio");
        sample.setCategory("计算机");
        sample.setLocation("A-01");
        sample.setDescription("合成演示图书，仅供借还练习。Synthetic circulation sample.");
        sample.setPrice(BigDecimal.ZERO);
        sample.setTotalCount(1);
        sample.setAvailableCount(1);
        sample.setStatus(1);
        books.insert(sample);
    }
}
