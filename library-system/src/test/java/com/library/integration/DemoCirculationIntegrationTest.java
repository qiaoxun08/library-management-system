package com.library.integration;

import com.library.bootstrap.DemoBookBootstrapRunner;
import com.library.entity.Book;
import com.library.entity.Borrowing;
import com.library.entity.Reader;
import com.library.exception.OptimisticLockException;
import com.library.mapper.BookMapper;
import com.library.mapper.ReaderMapper;
import com.library.service.BorrowingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("演示馆藏借还")
class DemoCirculationIntegrationTest {

    @Autowired
    private BorrowingService borrowingService;

    @Autowired
    private ReaderMapper readerMapper;

    @Autowired
    private BookMapper bookMapper;

    @Test
    void lastCopySurvivesRestartAndDuplicateReturn() {
        DemoBookBootstrapRunner setup = new DemoBookBootstrapRunner(bookMapper);
        setup.run(null);
        Book book = bookMapper.findByIsbn("DEMO-001");
        assertEquals(1, book.getTotalCount());
        assertEquals(1, book.getAvailableCount());
        createReader("DEMO-A");
        createReader("DEMO-B");

        Borrowing loan = borrowingService.borrowBook("DEMO-A", book.getId());
        assertNotNull(loan.getDueDate());
        assertEquals(0, bookMapper.findById(book.getId()).getAvailableCount());
        setup.run(null);
        assertEquals(1, bookMapper.countTotalBooks());
        assertEquals(0, bookMapper.findById(book.getId()).getAvailableCount());
        assertThrows(OptimisticLockException.class, () -> borrowingService.borrowBook("DEMO-B", book.getId()));
        assertEquals(0, readerMapper.findByReaderId("DEMO-B").getCurrentBorrowCount());

        borrowingService.returnBook(loan.getId());
        borrowingService.returnBook(loan.getId());
        assertEquals(1, bookMapper.findById(book.getId()).getAvailableCount());
        assertEquals(0, readerMapper.findByReaderId("DEMO-A").getCurrentBorrowCount());
    }

    private void createReader(String id) {
        Reader reader = new Reader();
        reader.setReaderId(id);
        reader.setPassword(java.util.UUID.randomUUID().toString());
        reader.setRealName(id);
        reader.setMaxBorrowCount(5);
        reader.setCurrentBorrowCount(0);
        reader.setFineAmount(java.math.BigDecimal.ZERO);
        reader.setStatus(1);
        readerMapper.insert(reader);
    }
}
