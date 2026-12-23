package it.russello.contocorrente.delivery.config;

import it.russello.contocorrente.domain.checker.PersonAccountChecker;
import it.russello.contocorrente.domain.port.in.PersonPort;
import it.russello.contocorrente.domain.port.out.AccountQueryPort;
import it.russello.contocorrente.domain.port.out.CurrentPerson;
import it.russello.contocorrente.domain.port.out.LoginSecurity;
import it.russello.contocorrente.domain.port.out.PasswordHasher;
import it.russello.contocorrente.domain.port.out.PersonStore;
import it.russello.contocorrente.domain.usecase.LoginUseCase;
import it.russello.contocorrente.domain.service.PersonService;
import it.russello.contocorrente.domain.usecase.SignupUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfiguration {
    @Bean
    public PersonPort personService(PersonStore personStore, CurrentPerson currentPerson, PersonAccountChecker personAccountChecker) {
        return new PersonService(personStore, currentPerson, personAccountChecker);
    }

    @Bean
    public SignupUseCase signupService(PersonStore store, PasswordHasher hasher) {
        return new SignupUseCase(store, hasher);
    }

    @Bean
    public LoginUseCase authService(LoginSecurity security, PersonStore store) {
        return new LoginUseCase(security, store);
    }

    @Bean
    public PersonAccountChecker personAccountChecker(AccountQueryPort accountQueryPort) {
        return new PersonAccountChecker(accountQueryPort);
    }
}
