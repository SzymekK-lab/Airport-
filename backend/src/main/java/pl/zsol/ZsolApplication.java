package pl.zsol;

import java.time.Clock;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Pełne nazwy beanów pozwalają dwóm modułom mieć klasę o tej samej nazwie (np. TaskController).
 */
@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableJpaRepositories(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableScheduling
public class ZsolApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZsolApplication.class, args);
    }

    /** Czas pobieraj z tego zegara, żeby testy mogły go podmienić. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
