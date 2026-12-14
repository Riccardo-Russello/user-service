package it.russello.contocorrente.delivery.config;

import it.russello.contocorrente.domain.port.out.AccountLookup;
import it.russello.contocorrente.domain.port.out.CurrentPerson;
import it.russello.contocorrente.domain.port.out.LoginSecurity;
import it.russello.contocorrente.domain.port.out.PasswordHasher;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.service.LoginUseCase;
import it.russello.contocorrente.domain.service.PersonService;
import it.russello.contocorrente.domain.service.SignupUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfiguration {
    @Bean
    PersonService personService(PersonStore store, CurrentPerson currentPerson, AccountLookup accounts) {
        return new PersonService(store, currentPerson, accounts);
    }

    @Bean
    SignupUseCase signupService(PersonStore store, PasswordHasher hasher) {
        return new SignupUseCase(store, hasher);
    }

    @Bean
    LoginUseCase authService(LoginSecurity security, PersonStore store) {
        return new LoginUseCase(security, store);
    }
}
