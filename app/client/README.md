# FuelFlow — client Swing

Deocamdată există doar fereastra de login, în clasa `LoginFrame`:

- sigla FuelFlow și iconița unei pompe, desenată direct în Java;
- câmpuri pentru utilizator și parolă, cu opțiunea de afișare a parolei;
- buton Login, activat și prin Enter;
- mesaje pentru câmpurile necompletate.

Autentificarea HTTP, `ApiClient`, `Sesiune` și `MainFrame` nu sunt încă implementate.
Completarea câmpurilor nu autentifică utilizatorul și nu deschide altă fereastră.
Clientul poate fi pornit fără server și fără baza de date.

## Pornire

Este necesar Java 21 sau mai nou. În IntelliJ, importă `app/client/pom.xml` ca proiect
Maven și rulează metoda `main` din `ro.fuelflow.client.LoginFrame`.

Din terminal, în rădăcina proiectului, poți porni direct fișierul sursă:

```powershell
java app/client/src/main/java/ro/fuelflow/client/LoginFrame.java
```

Pentru un JAR executabil, cu Maven instalat:

```powershell
mvn -f app/client/pom.xml package
java -jar app/client/target/client-0.0.1-SNAPSHOT.jar
```

La conectarea ulterioară la server, conturile vor folosi coloanele existente
`ANGAJAT.utilizator`, `ANGAJAT.parola_hash` și `ANGAJAT.functie`.
