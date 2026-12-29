package com.library.bootstrap;

import com.library.mapper.BookMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class DemoBookBootstrapRunnerTest {
    private final BookMapper books = mock(BookMapper.class);
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withBean(BookMapper.class, () -> books)
            .withUserConfiguration(DemoBookBootstrapRunner.class);

    @Test
    void requiresBothOptIns() {
        context.run(app -> assertThat(app).doesNotHaveBean(DemoBookBootstrapRunner.class));
        context.withPropertyValues("demo.enabled=true")
                .run(app -> assertThat(app).doesNotHaveBean(DemoBookBootstrapRunner.class));
        context.withPropertyValues("demo.enabled=false", "demo.seed-book=true")
                .run(app -> assertThat(app).doesNotHaveBean(DemoBookBootstrapRunner.class));
        context.withPropertyValues("demo.enabled=true", "demo.seed-book=true")
                .run(app -> assertThat(app).hasSingleBean(DemoBookBootstrapRunner.class));
    }

    @Test
    void leavesExistingCatalogAlone() {
        when(books.countTotalBooks()).thenReturn(1);
        new DemoBookBootstrapRunner(books).run(null);
        verify(books).countTotalBooks();
        verifyNoMoreInteractions(books);
    }
}
