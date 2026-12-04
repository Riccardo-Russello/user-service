# Microservizi Conto Corrente

Il progetto avvia tre servizi Spring Boot, un database MySQL condiviso e Kafka con Docker Compose. Usa IntelliJ IDEA per
aprire i sorgenti e
il terminale PowerShell di IntelliJ, oppure una finestra PowerShell, per eseguire i comandi. Usa Postman o PowerShell
per provare le API.

## 1. CLONARE IL REPOSITORY

Installa Git e Docker Desktop per Windows. Avvia Docker Desktop in modalità container Linux e verifica da PowerShell che
Docker risponda.

```powershell
> docker info
> docker compose version
```

Apri PowerShell nella cartella in cui vuoi creare `Micro-Servizi` ed esegui questi comandi una volta. Se hai già i tre
repository,
verifica che siano affiancati e passa al punto successivo.

```powershell
directory_microservizi> git clone https://github.com/Riccardo-Russello/user-service.git
directory_microservizi> git clone https://github.com/Riccardo-Russello/account-service.git
directory_microservizi> git clone https://github.com/Riccardo-Russello/transaction-service.git
```

Apri `Micro-Servizi` in IntelliJ. Puoi importare i tre `pom.xml` come progetti Maven se vuoi lavorare sui sorgenti. Per
l’avvio con Compose,
Docker esegue la compilazione con Maven e Java 25 dentro le immagini.
Da qui in poi esegui i comandi Compose nel terminale PowerShell aperto in `Micro-Servizi/user-service`. Se il terminale
è nella cartella `Micro-Servizi`,
entra in `user-service`.

```powershell
directory_microservizi/Microservizi> cd user-service
```

## 2. CREARE I FILE LOCALI PER I SECRET

Esegui questi comandi al primo avvio, partendo da `user-service`. Copiano i modelli versionati nei percorsi letti da
Compose.

```powershell
Copy-Item .env.example .env
Copy-Item .secrets/db_password.example .secrets/db_password
Copy-Item .secrets/db_root_password.example .secrets/db_root_password
Copy-Item .secrets/jwt_secrets.example .secrets/jwt_secret
Copy-Item .secrets/kafka-admin.properties.example .secrets/kafka-admin.properties
Copy-Item .secrets/kafka-consumer.properties.example .secrets/kafka-consumer.properties
Copy-Item .secrets/kafka-producer-jaas.example .secrets/kafka-producer-jaas
Copy-Item .secrets/kafka-consumer-jaas.example .secrets/kafka-consumer-jaas
```

Apri in IntelliJ "le copie appena create", con i percorsi indicati nella tabella. Salvale in UTF-8 senza BOM. Usa
password distinte e
generate casualmente. Per Kafka, una password lunga composta da lettere e numeri evita problemi di interpretazione tra
`.env` e JAAS.

| File in `user-service`               | Riga | Cosa inserire                                                                                        |
|--------------------------------------|-----:|------------------------------------------------------------------------------------------------------|
| `.env`                               |  1–3 | Mantieni `MYSQL_DATABASE=contocorrente`, `MYSQL_USER=contocorrente` e `CC_JWT_ISSUER=contocorrente`. |
| `.env`                               |    4 | Sostituisci `SOSTITUISCI_ADMIN` con la password di `kafka-admin`.                                    |
| `.env`                               |    5 | Sostituisci `SOSTITUISCI_PRODUCER` con la password Kafka di `transaction-service`.                   |
| `.env`                               |    6 | Sostituisci `SOSTITUISCI_CONSUMER` con la password Kafka di `account-service`.                       |
| `.secrets/db_password`               |    1 | Scrivi solo la password MySQL dell’utente `contocorrente`, senza virgolette o spazi aggiunti.        |
| `.secrets/db_root_password`          |    1 | Scrivi solo la password MySQL di `root`, distinta da quella dell’utente applicativo.                 |
| `.secrets/jwt_secret`                |    1 | Incolla solo la chiave Base64 generata con il comando qui sotto, senza virgolette o spazi aggiunti.  |
| `.secrets/kafka-admin.properties`    |    3 | Sostituisci `SOSTITUISCI_ADMIN` con la password della riga 4 di `.env`.                              |
| `.secrets/kafka-producer-jaas`       |    1 | Sostituisci `SOSTITUISCI_PRODUCER` con la password della riga 5 di `.env`.                           |
| `.secrets/kafka-consumer-jaas`       |    1 | Sostituisci `SOSTITUISCI_CONSUMER` con la password della riga 6 di `.env`.                           |
| `.secrets/kafka-consumer.properties` |    3 | Usa la stessa password consumer della riga 6 di `.env`.                                              |

Nei file Kafka sostituisci solo il segnaposto dentro `password="..."`. Mantieni le virgolette, il punto e virgola finale
e i nomi utente del modello.
Per generare la chiave JWT, esegui in PowerShell e incolla il valore generato nella riga 1 di `.secrets/jwt_secret`.

```powershell
> $jwtBytes = New-Object byte[] 32
> $jwtRandom = [System.Security.Cryptography.RandomNumberGenerator]::Create()
> $jwtRandom.GetBytes($jwtBytes)
> $jwtRandom.Dispose()
> [Convert]::ToBase64String($jwtBytes)
```

Il nome finale è `jwt_secret` al singolare, come richiesto da `compose.yaml` alla riga 186. I tre servizi condividono la
chiave perché `user-service`
firma il token e gli altri servizi devono verificarlo. Le password Kafka compaiono in più file perché il broker legge i
valori da `.env` e i client
usano le copie locali per autenticarsi.

Le righe 35–37 di `.gitignore` escludono `.env` e i secret locali. Nel repository si versionano i modelli `.example`.
Compose passa ai container le
impostazioni e i secret, quindi puoi lasciare i sorgenti Java, gli `application.properties`, gli script SQL e
`compose.yaml` come sono.

## 3. AVVIARE IL PROGETTO

Dal terminale PowerShell in `user-service`, con Docker Desktop in esecuzione:

```powershell
user-service> docker compose config --quiet
user-service> docker compose up -d --build
user-service> docker compose ps -a
```

`config --quiet` controlla la configurazione senza stampare i valori interpolati. Al primo avvio, MySQL crea il database
e applica i tre script SQL
sul volume vuoto nell’ordine `01-person.sql`, `02-account.sql`, `03-accounttransaction.sql`. Compose attende il
controllo di MySQL. `kafka-init`
prepara il topic `account-balance-changed` e i permessi Kafka prima dell’avvio dei servizi che lo usano.

In `docker compose ps -a`, controlla che MySQL e Kafka risultino `healthy`, che `kafka-init` sia terminato con
`Exited (0)` e che i tre servizi Java
siano `Up`. Se un servizio non parte, consulta i log dal medesimo terminale.

```powershell
> docker compose logs --tail=80 mysql kafka kafka-init
> docker compose logs --tail=80 user-service account-service transaction-service
```

| Servizio              | Indirizzo dalla macchina locale |
|-----------------------|---------------------------------|
| `user-service`        | `http://127.0.0.1:8081`         |
| `account-service`     | `http://127.0.0.1:8082`         |
| `transaction-service` | `http://127.0.0.1:8083`         |
| MySQL                 | `127.0.0.1:3307`                |

## 4. PROVARE LE API CON POSTMAN

Per le richieste `POST`, scegli **Body → raw → JSON**. Per registrazione e login usa **Authorization → No Auth**. Dopo
il login, scegli **Authorization → Bearer Token**
nelle richieste protette e incolla il valore del campo `token` della risposta.

1. **Registrazione** · `POST http://127.0.0.1:8081/api/auth/signup` · Atteso `201 Created`.

   ```json
   {
     "firstName": "Mario",
     "lastName": "Rossi",
     "dateOfBirth": "1995-05-20",
     "username": "mario.demo",
     "password": "DemoLocale123"
   }
   ```

2. **Login** · `POST http://127.0.0.1:8081/api/auth/login` · Atteso `200 OK` con il campo `token`. La password qui è
   quella dell’utente appena registrato.

   ```json
   {
     "username": "mario.demo",
     "password": "DemoLocale123"
   }
   ```

3. **Apertura conto** · `POST http://127.0.0.1:8082/api/account` con il token · Atteso `201 Created`. Copia l’`id` del
   conto restituito. Il servizio usa come
   intestatario l’utente del token quando ometti `personId`.

   ```json
   {
     "accountNumber": "DEMO-001"
   }
   ```

4. **Versamento** · `POST http://127.0.0.1:8083/api/account/ID_CONTO/transaction` con il token · Atteso `201 Created`.
   Sostituisci `ID_CONTO` con l’`id` del punto precedente.

   ```json
   {
     "amount": 25.00,
     "type": "DEPOSIT"
   }
   ```

5. **Saldo** · `GET http://127.0.0.1:8082/api/account/ID_CONTO/balance` con il token · Atteso `200 OK` con saldo `25.00`
   su un conto appena creato.
   Kafka aggiorna il saldo in modo asincrono. Se leggi ancora `0.00`, riprova dopo qualche secondo.

Se ripeti la prova, puoi riutilizzare l’utente esistente passando direttamente al login. Per creare un nuovo conto usa
un `accountNumber` diverso.

### Verifica rapida con PowerShell

Per controllare avvio e autenticazione senza Postman, esegui questi comandi dopo aver registrato `mario.demo`.

```powershell
$login = Invoke-RestMethod -Method Post `
    -Uri 'http://127.0.0.1:8081/api/auth/login' `
    -ContentType 'application/json' `
    -Body '{"username":"mario.demo","password":"DemoLocale123"}'

Invoke-RestMethod -Uri 'http://127.0.0.1:8081/api/person/my_profile' `
    -Headers @{ Authorization = "Bearer $($login.token)" }
```

La seconda richiesta deve restituire il profilo di Mario Rossi.

## 5. FERMARE E RIAVVIARE

Da PowerShell in `user-service`:

```powershell
user-service> docker compose down
```

I volumi di MySQL e Kafka conservano i dati. Per riavviare lo stack esegui `docker compose up -d`. Se hai cambiato i
sorgenti, usa `docker compose up -d --build`.

Le password iniziali e gli script SQL vengono applicati da MySQL quando il volume è vuoto. Se il volume esiste già,
modificare soltanto i file
`db_password` e `db_root_password` lascia in uso le password già registrate in MySQL. Mantieni i valori originali oppure
aggiorna le credenziali anche nel database.