# Feedback Entwurfsdokumentation LMS8-16

Siehe auch Kommentare im PDF im Rückgabeordner für genaueres Feedback.

## Legende

(+) Positiv

(o) Neutral

(-) Negativ

## Einleitung

(+) Ok
(o) Wenn ihr nur einen Unterpunkt habt, lasst es mit den Unterpunkten. Eine neue Schicht sollte erst bei ≥2 Unterpunkten eröffnet werden. Also in eurem Fall wäre es schöner gewesen die "Entwicklungsumgebung" nicht als einzelnen Unterpunkt zu machen sondern direkt in die Einleitung zu schreiben, wie ihr es auch in der Team-Aufteilung gemacht habt.

## Team-Aufteilung

(+) Ok

## Komponentendiagramme

(+): Übersichtlich und strukturiert
(-): Frontend: Grafisch ist der Unterschied zwischen Reporter und Admin nicht ganz ersichtlich (Es sieht so aus, als könnte der Reporter auch auf Komponenten, die eigentlich nur dem Admin zugänglich sein sollte, zugreifen: "Admin erbt von Reporter")
(-): (Vor allem) Backend: Um die Abhängigkeit vom Authentication Service in den anderen Komponenten ersichtlicher zu machen, hätte jede dieser Komponente auf diesen Authentication Service zugreifen können

## Verteilungsdiagramm

(+): Technisch korrekt
(-): Statt << device >> mit ,,App Client" lieber << artifact >> mit ,,XYZ.apk"
(o): Eure App.jar als artifact hätte gereicht anstatt alle Komponenten hier aufzulisten. Dafür habt ihr schließlich das Komponentendiagramm. Dadurch vermeidet ihr auch mögliche Fehler durch vergessene Komponenten: Z.B. werden aktuell die "Provider"-Komponenten nicht aufgelistet.

## Klassendiagramme

(+): Schöne strukturierte und detaillierte Modellierung
(+): Detaillierte Klassenbeschreibungen
(o): UserRepository/AdminRepository/ReporterRepository hätte man auch zu einem Repository zusammenfassen können, da hier vermutlich auf die gleiche Tabelle zugegriffen wird
(o): AdminController: Beinhaltet configureForm auch die Creation?
(o): UserRestController: Wozu loginMask() und registerMask()? Was wird dort für die Android App zurückgegeben?
(o): MessageController: Ist dieser Controller wirklich isoliert (abgesehen vom Framework)?
(o): "Ein Datenbank-Repository für X" klingt natürlicher als "Für X ein Datenbank-Repository".
(o): Nutzt am besten das für solche Dokumente einheitliche Tabellen-Typen.
(-): Funktionen der Repositories fehlen (vor allem jene, die im Sequenzdiagramm benutzt werden)
(-): Assoziationen zu den Service Klassen fehlen
(-): ObjectAttribute: Values fehlen
(-): Klassendiagramm Android App LoginResponse fehlende Linie zwischen JWT und getJWT
(-): Die ViewModels für die Android App sind noch sehr grob modelliert (wie sehen die uiStates aus?)

## API-Beschreibung

(+) Sehr detailliert, vor allem die Beschreibung samt Tabelle.
(o) GET /admin/meldeformulare/struktur/{name} ist der Name wirklich immer eindeutig? Ansonsten ID benutzen
(-) GET /admin/formular-export/name und /admin/objekt/status-ändern/objektID ,,{}" vergessen.
(o) Fehlt nicht bei ,,Liste eigener Objekte" eine User ID als zusätzlicher Parameter in der Route?
(o) /admin/objektfreigabe/objekte sollte hier nicht noch die Formular ID auftauchen in der Route? Ihr wollt doch, dass man sich vorher ein Meldeformular aussuchen soll, um nur die erzeugten Objekte aus jenem Meldeformular aufzulisten
(-) in /api Endpunkten statt ,,user" die {userID} und statt objektID {objektID} gemeint?

## Sequenzdiagramme

(+) Die wichtigsten Interaktionen wurden abgebildet
(o) In ,,Objekte freigeben" fehlt da nicht erst eine Detailansicht für die Verifizierung eines Objektes, bevor man es freigibt? Oder wird das in overview.html bereits gemacht (womit die Liste der Objekte extrem lang werden kann)
(o) siehe PDF File für weitere Anmerkungen
(o) Ein beschreibender Text für die einzelnen Sequenzdiagramme hätte zum Verständnis beigetragen.
(-) Objekt melden: Anstatt spezifisch "Hunderegister" zu verwenden wäre hier ein generischer Fall besser gewesen. So stellt sich die Frage, ob anderen Objekt-Typen sich von dem gezeigten Flow unterscheiden.

## Glossar

(+) OK

## Bewertung und Note

Sonstige Anmerkung: (+) API Beschreibung schön umgesetzt. Sonst nur einige kleine Makel.

Wir bewerten eure Entwurfsdokumentation mit 1,3.
