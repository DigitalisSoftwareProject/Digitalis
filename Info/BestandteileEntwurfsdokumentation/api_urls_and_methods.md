# Vorschläge für die URLs
| Methode | Pfad | Beschreibung | HTML |
|---------|------|--------------|------|
| GET | / | Homepage | about-us.html |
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
