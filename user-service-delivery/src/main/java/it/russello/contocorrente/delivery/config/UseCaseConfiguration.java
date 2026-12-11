package it.russello.contocorrente.delivery.config;

import it.russello.contocorrente.domain.application.port.out.AccountLookup;
import it.russello.contocorrente.domain.application.port.out.CurrentPerson;
import it.russello.contocorrente.domain.application.port.out.LoginSecurity;
import it.russello.contocorrente.domain.application.port.out.PasswordHasher;
import it.russello.contocorrente.domain.application.port.out.PersonStore;
import it.russello.contocorrente.domain.service.AuthService;
import it.russello.contocorrente.domain.service.PersonService;
import it.russello.contocorrente.domain.service.SignupService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfiguration {
    @Bean
    PersonService personService(PersonStore store, CurrentPerson currentPerson, AccountLookup accounts) {
        return new PersonService(store, currentPerson, accounts);
    }

    @Bean
    SignupService signupService(PersonStore store, PasswordHasher hasher) {
        return new SignupService(store, hasher);
    }

    @Bean
    AuthService authService(LoginSecurity security, PersonStore store) {
        return new AuthService(security, store);
    }
}
