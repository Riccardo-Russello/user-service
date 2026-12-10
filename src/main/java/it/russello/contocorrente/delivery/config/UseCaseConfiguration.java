package it.russello.contocorrente.config;

import it.russello.contocorrente.application.port.out.AccountLookup;
import it.russello.contocorrente.application.port.out.CurrentPerson;
import it.russello.contocorrente.application.port.out.LoginSecurity;
import it.russello.contocorrente.application.port.out.PasswordHasher;
import it.russello.contocorrente.application.port.out.PersonStore;
import it.russello.contocorrente.service.AuthService;
import it.russello.contocorrente.service.PersonService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfiguration {
    @Bean
    PersonService personService(PersonStore store, PasswordHasher hasher,
                                CurrentPerson currentPerson, AccountLookup accounts) {
        return new PersonService(store, hasher, currentPerson, accounts);
    }

    @Bean
    AuthService authService(LoginSecurity security, PersonStore store) {
        return new AuthService(security, store);
    }
}
