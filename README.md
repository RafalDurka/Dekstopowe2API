# Roadmap API

Prosty projekt Spring Boot do zarządzania planem nauki i rozwoju. Aplikacja pozwala tworzyć kategorie oraz elementy roadmapy, aktualizować je, przenosić między kategoriami i przeglądać tylko niewykonane pozycje.

## Uruchomienie

```bash
./mvnw.cmd spring-boot:run
```

Aplikacja działa też z `mvn spring-boot:run`, jeśli masz zainstalowanego Maven.

Swagger UI: `http://localhost:8080/swagger-ui.html`
Panel WWW: `http://localhost:8080/`
Jeśli otwierasz plik `index.html` z dysku, panel i tak będzie łączył się z `http://localhost:8080`.

## Endpointy

| Metoda | URL | Opis |
| --- | --- | --- |
| GET | `/api/roadmap-items` | Lista wszystkich elementów roadmapy |
| GET | `/api/roadmap-items/{id}` | Pobranie jednego elementu |
| POST | `/api/roadmap-items` | Utworzenie nowego elementu |
| PUT | `/api/roadmap-items/{id}` | Aktualizacja elementu |
| DELETE | `/api/roadmap-items/{id}` | Usunięcie elementu |
| GET | `/api/roadmap-items/incomplete` | Lista elementów nieukończonych |
| PATCH | `/api/roadmap-items/{id}/move` | Przeniesienie elementu do innej kategorii |
| GET | `/api/categories` | Lista kategorii |
| POST | `/api/categories` | Utworzenie własnej kategorii |

## Przykładowe dane

Po starcie aplikacji baza H2 dostaje kilka przykładowych kategorii i elementów roadmapy.
