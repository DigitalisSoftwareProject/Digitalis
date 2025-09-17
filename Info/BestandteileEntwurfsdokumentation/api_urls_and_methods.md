# Vorschläge für die URLs
| Methode | Pfad | Beschreibung | HTML |
|---------|------|--------------|------|
| GET | / | evtl. Homepage | about-us.html |
| GET | /login | Login Seite | login.html |
| POST | /login | Anmelden | - |
| GET | /registrieren | Neuen Account für User erstellen | register.html |
| POST | /registrieren | Account beim Server erstellen | - |
| - | - | - | - |
| GET | /admin/home | Admin Homepage | homepage.html
| GET | /admin/meldeformulare/konfigurieren | Meldefolumar konfigurieren | create-form.html
| POST | /admin/meldeformulare/new | Neues Meldeformular | -
| GET | /admin/postfach | Postfach des Admins | inbox.html
| GET | /admin/meldeformulare/import | Neues Meldeformular importieren | import-form.html
| POST | /admin/meldeformulare/import | Neues Meldeformular importieren | -
| GET | /admin/meldeformulare/struktur/{name} | Zeigt die Attribute und Eigenschaften | overview.html
| - | - | - | - |
| GET | /reporter/meldeformulare/ | Liste aller Meldeformulare | list.html
| GET | /reporter/meldeformulare/objekt-liste/{name} | Liste aller Objekte (nicht öffentliche, nichte eigene) | overview.html
| - | - | - | - |
| GET | /user/home | Hompage User | homepage.html
| GET | /user/meldeformulare | Liste der ausfüllbaren Meldeformulare | list.html
| GET | /user/meldeformulare/{name} | Das Meldeformular ausfüllen | user-form.html
| POST | /user/meldeformulare/{name} | Das ausgefüllte Meldeformular abschicken | - 
| GET | /user/postfach | Postfach des Users | inbox.html
| GET | /user/meldeformular/{name}/objekte/eigene | Die Liste der Objekte für das Formular | overview.html
| GET | /user/meldeformular/{name}/objekte/öffentlich | Die Liste der Objekte für das Formular | overview.html
| GET | /user/objekt/{objektID}/revision | Der User legt eine Revision an, das Meldeformular ist dafür schon ausgefüllt | user-form.html
| PUT | /user/objekt/revision/{objektID} | Die Revision des Objekts wird abgeschickt | -
| GET | /user/settings | Ansicht der eigenen Informationen und Änderung der Server URL (localstorage) | settings.html


# Text für das API-Diagramm
Das API-Diagramm besteht aus 2 Bereichen, die durch rosa Kästen gekennzeichnet werden. 
Der obere Bereich sind die `POST` und `PUT` Anfragen, der rechte Bereich bildet die `GET` Anfragen ab. 
Die `GET` Anfragen werden hauptsächlich von der App gestellt.
Die Anfragen des Frontends, die mit HTML Dateien beantwortet werden, wurden nicht abgebildet.


Die HTTPS Responses werden zur Übersichtlichkeit nicht abgebildet.
Jede Anfrage kann folgende Antworten bekommen:
- `200 OK`
- `201 Created` Wenn eine `POST` oder `PUT` Anfrage erfolgreich umgesetzt wurde
- `401 Unauthorized` Wenn der Nutzer nicht angemeldet ist (kann nicht bei Login und Registrieren auftreten)
- `403 Forbidden` z.B. wenn ein User versucht auf eine Admin Seite zuzugreifen
- `404 Not Found`


In diesem Diagramm gibt es zwei "Arten" von Meldediagrammen. 
Die Klasse `Meldeformular` stellt die Struktur eines Meldeformulars da und enthält keine Objekte. 
Das `ausgefüllte Meldeformular` hingegen stellt nur die eingetragenen Werte pro Attribut da, also die Objekte der User.









Die `POST` und `PUT` Anfragen können statt der `200 OK` Antwort, `201 Created` bekommen