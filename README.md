# Titlu proiect
### Student(i)
Vlad Martis

## Descriere
**DiabetEase** este o aplicatie desktop Java care permite utilizatorilor sa monitorizeze si sa analizeze valorile glicemiilor lor. Utilizatorii pot gestiona conturi, inregistra citiri, vizualizare istoric si generare de grafice.

## Obiective
Obiectivele principale ale acestei aplicatii sunt:

* Gestionarea glicemiilor pentru utilizatori (pacienti) sau pentru cabinete medicale (medici cu acces la mai multe profile)
* Stocarea unui jurnal intr-o baza de date online usor accesibila
* Ajutor in mentinearea unor nivele de glicemii in valorile normale

## Arhitectura
### 1. Diagrama claselor:

```
┌─────────────┐         ┌──────────────────┐
│    User     │         │ GlucoseReading   │
├─────────────┤         ├──────────────────┤
│ - id        │         │ - id             │
│ - username  │    1  * │ - userId         │
│ - password  ├────────>│ - glucoseValue   │
│ - fullName  │         │ - readingDate    │
│ - email     │         │ - notes          │
└─────────────┘         └──────────────────┘
       ▲                         ▲
       │                         │
       │ foloseste               │ foloseste
       │                         │
┌──────────────┐         ┌─────────────────┐
│ UserService  │         │ GlucoseService  │
├──────────────┤         ├─────────────────┤
│ + register() │         │ + addReading()  │
│ + login()    │         │ + getAllRead()  │
│ + update()   │         │ + getAverage()  │
└──────────────┘         │ + delete()      │
       ▲                 └─────────────────┘
       │                         ▲
       │ foloseste               │ foloseste
       │                         │
┌────────────┐           ┌─────────────┐
│  UserDAO   │           │ GlucoseDAO  │
├────────────┤           ├─────────────┤
│ - conn     │           │ - conn      │
│ + create() │           │ + add()     │
│ + find()   │           │ + getAll()  │
│ + delete() │           │ + delete()  │
└────────────┘           └─────────────┘
       │                         │
       └─────────┬───────────────┘
                 ▼
        ┌────────────────────┐
        │ DatabaseConnection │
        ├────────────────────┤
        │ - instance         │
        │ - connection       │
        │ + getInstance()    │
        └────────────────────┘
```
### 2. Structura Tabelelor
- Tabelul `users`
```sql
sqlCREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```
- Tabelul `glucose_readings`
```sql
sqlCREATE TABLE glucose_readings (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    glucose_value DOUBLE NOT NULL,
    reading_date DATETIME NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
```
- Relatii intre tabele
  * 1:N intre users si glucose_readings
  * Un user poate avea multiple citiri
  * Stergerea unui user sterge automat toate citirile sale (CASCADE)

## Functionalitati/Exemple utilizare
### 1. Inregistrare utilizator nou
1. utilizatorul deschide ecranul de inregistrare prin apasarea butonului dedicat
2. completeaza username, parola, confirmarea parolei, numele complet si email (optional)
3. aplicatia valideaza datele
4. daca sunt valide -> contul e creat si utilizatorul e redirectionat la Log in
5. daca sunt invalide -> se returneaza mesaj de eroare

### 2. Utilizator inregistrat
1. se introduc username si parola
2. dupa apasarea butonului de log in, aplicatia verifica datele
3. daca sunt valide -> acces la ecranul principal 
4. daca nu sunt valide -> mesaj de eroare

### 3. Adaugare glicemie
1. se introduce valoarea glicemiei in campul dedicat
2. se adauga eventuale notite (optional)
3. se apasa butonul "Adauga"
4. aplicatia valideaza valoarea (intre 20 si 600 mg/dL)
5. daca valoarea e valida -> se salveaza cu timestamp curent si se afiseaza analiza (valoare normala, scazuta, ridicata)
6. se actualizeaza tabelul
7. daca valoarea nu e valida -> mesaj eroare

### 4. Stergere valoare
1. se selecteaza o citire din tabel
2. click pe "Sterge Selectat"
3. se confirma actiunea
4. aplicatia sterge citirea selectata
5. se actualizeaza tabelul

### 5. Generare grafic
1. se selecteaza numarul de zile (ultimele X zile)
2. click pe "Genereaza Grafic"
3. se deschide o fereastra noua care contine graficul cu:
   * evolutie in timp
   * limite de valori normale
   * statistici: total citiri, medie a valorilor, valoare minima si maxima
