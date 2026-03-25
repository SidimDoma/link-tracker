package backend.academy.linktracker.scrapper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableScheduling
public class ScrapperApplication {
    //    @Bean
    //    public SpringLiquibase liquibase(DataSource dataSource) {
    //        SpringLiquibase liquibase = new SpringLiquibase();
    //        liquibase.setDataSource(dataSource);
    //        liquibase.setChangeLog("classpath:migrations/master.xml"); // проверь путь к мастер-файлу
    //        liquibase.setDropFirst(true); // <--- ВОТ ОНО. Сначала всё удалит, потом накатит.
    //        return liquibase;
    //    }

    public static void main(String[] args) {
        SpringApplication.run(ScrapperApplication.class, args);
    }
}
