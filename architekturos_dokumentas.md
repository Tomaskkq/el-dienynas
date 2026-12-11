# Architektūros dokumentas

**Projektas** [Sistema skirta mokyklų bendruomenėms: mokiniai ir mokytojai gali naudotis dienyno funkcijomis, mokytojas gali įrašyti pažymius mokiniams, kurių klasei yra priskirtas, gali sukurti mokiniams namų darbus ir atsiskaitymus, mokinys gali peržiūrėti mokymosi informaciją pateikti klausimus DI asistentui. Sistema palaiko kelias organizacijas (mokyklas), naudotojų roles ir kiekvienos organizacijos nustatymus.]

## Projektavimas galutinėje sistemoje

**Naudotojo veiksmas**

[Mokinys prisijungia prie sistemos ir pateikia DI asistentui klausimą apie savo dienyno informaciją, pavyzdžiui: „Kada artimiausias matematikos atsiskaitymas?“. API autentifikuoja užklausą pagal JWT, nustato naudotojo organizaciją, o pagrindinis DI modulis pagal organizacijos nustatymą patikrina, ar leidžiama naudoti personalizaciją. Kai personalizacija įjungta, modulis gali įtraukti mokinio aktualias dienyno užduotis į kontekstą. Kai ji išjungta, dienyno duomenimis pagrįstas personalizuotas atsakymas neturi būti pateikiamas. DI atsakymas papildomai tikrinamas `AIResponseValidator`.]

### Sistemos schema

```mermaid
flowchart LR
    U["Mokinys"] --> UI["Žiniatinklio sąsaja"]
    UI -->|HTTP užklausa + JWT| API["Spring Boot API"]
    API --> SEC["JWT autentifikavimas ir autorizacija"]
    SEC --> AI["DI modulis"]
    AI --> CFG["Organizacijos nustatymai"]
    AI -->|kai leidžiama personalizacija| DATA["Mokinio dienyno duomenys"]
    AI --> VAL["AIResponseValidator"]
    VAL --> API
    API --> DB[("PostgreSQL")]
    CFG --> DB
    DATA --> DB
```

| Komponentas schemoje                 | Atsakomybė šiame scenarijuje                                                         | Vieta galutiniame kode                                                  |
| ------------------------------------ | ------------------------------------------------------------------------------------ | ----------------------------------------------------------------------- |
| Mokinys                              | Peržiūri savo namų darbus, atsiskaitymus, pažymius ir bendrauja su DI.               | Naršyklės sąsaja, mokinio puslapiai                                     |
| Mokytojas                            | Įrašo mokiniams namų darbus, atsiskaitymus ir pažymius.                              | Mokytojo puslapiai, TeacherController                                   |
| Žiniatinklio sąsaja                  | Pateikia naudotojui informaciją ir siunčia HTTP užklausas į API.                     | src/main/resources/templates/, static/                                  |
| Spring Boot API                      | Priima užklausas ir perduoda jas atitinkamiems valdikliams bei paslaugoms.           | controller paketas                                                      |
| JWT autentifikavimas ir autorizacija | Patikrina JWT žetoną, nustato naudotoją, organizaciją ir jo teises.                  | security paketas                                                        |
| Mokinio funkcijos                    | Gauna prisijungusio mokinio namų darbus, atsiskaitymus ir pažymius.                  | DiaryController, AIController                                           |
| Mokytojo funkcijos                   | Leidžia mokytojui įrašyti ir valdyti mokinių dienyno duomenis.                       | TeacherController, TeacherPageController                                |
| DI modulis                           | Apdoroja mokinio klausimą, paruošia kontekstą ir kreipiasi į DI modelį.              | ai paketas                                                              |
| Organizacijos nustatymai             | Nustato, ar konkrečiai mokyklai leidžiama DI personalizacija.                        | OrganizationSettings                                                    |
| Mokinio dienyno duomenys             | Pateikia DI moduliui mokinio duomenis, kai personalizacija leidžiama.                | ExamRepository, HomeworkRepository ir kiti duomenų saugyklų komponentai |
| AIResponseValidator                  | Patikrina DI atsakymą ir ar jame nurodyti darbai atitinka mokinio dienyno duomenis.  | AIResponseValidator                                                     |
| PostgreSQL                           | Saugo organizacijas, naudotojus, nustatymus, namų darbus, atsiskaitymus ir pažymius. | Duomenų bazė, JPA esybės entity pakete ir repository paketo klasės      |

**Pasirinkimas ir jo pagrindimas**

[Pasirinktas organizacijos nustatymų atskyrimas į atskirą `OrganizationSettings` esybę, susietą su `Organization` per `@OneToOne` ryšį. Taip kiekviena mokykla turi savo `aiPersonalizationEnabled` reikšmę, o nustatymas nėra bendras visai sistemai. Naujos organizacijos nustatymą galima keisti nekeičiant kitų organizacijų konfigūracijos.]

**Nedidelis pakeitimas ir testas**

[Siūlomas pakeitimas: pakeisčiau organizacijos nustatymų logiką, kad būtų papildomas nustatymas `aiHomeworkSuggestionsDisabled`, kodą keisčiau `OrganizationSettings` esybėje ir `OllamaService ` logikoje, kad tokio mokinio AI asistentui nebūtų perduodami homework mokinio duomenys ir kad AI atsakymo validatoriui būtų perduodamas šis nustatymas. Pakeisčiau `AIResponseValidator` klasės metode `validateAIAnswer` patikrinimą, jeigu šis nustatymas įjungtas, tai consideredTasks masyve neturi būti įrašų su tipu homework.]

[Testo įvestis: mokinys iš organizacijos A, kurioje `aiHomeworkSuggestionsDisabled` yra true paprašo savo namų darbų darbotvarkės, AI gražina darbotvarkę su consideredTasks masyvu, kuriame yra mokinio namų darbai]

[Testas turi paleisti `validateAIAnswer` ir jo atsakymas turi būti klaidos pranešimas, apie tai, kad AI asistento atsakyme buvo nurodyti namų darbai, nors šis nustatymas išjungtas]

[Testų rezultatai iš 2 etapo žemiau, skyriuje `Testų rezultatai`]

## Pagrindinis kokybės atributas

**Atributas ir įgyvendintas sprendimas**
[Kokybės atributas aprašytas README.md faile skyriuje `4. Kokybės atributas`. Naudojamumą užtikrina aiški ir nuosekli vartotojo sąsaja, pagrindinių funkcijų navigacija bei suprantami sistemos pranešimai. Mokinys gali lengvai pasiekti namų darbus, atsiskaitymus, pažymius ir DI asistentą. DI asistentas prisistato kaip mokymosi pagalbininkas ir paaiškina, kokiais klausimais galima kreiptis.]

**Pakartojamas bandymas**
[

- Aplinka: paleista sistema per naršyklę.
- Pradiniai duomenys: sukurtas mokinio naudotojas, kuriam priskirti namų darbai, atsiskaitymai ir pažymiai.
- Testuotojai žino prisijungimo duomenis
- Veiksmai: prisijungti prie sistemos, rasti artėjantį atsiskaitymą, peržiūrėti namų darbus ir pateikti klausimą DI asistentui.
- Tikrinimas: stebima, ar naudotojas gali atlikti šiuos veiksmus be papildomo paaiškinimo.]

| Sėkmės kriterijus                                                               | Faktinis rezultatas                                                                                                                                                                                                                                                                                                                                                                                                             | Išvada ir įrodymas                                                                                                                                                                                                                                                                                                                                                     |
| ------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| [Bent 3 iš 4 testuotojų turi savarankiškai atlikti visas pagrindines užduotis.] | [Stebėjau 4 žmonių nežinojusių apie sistema, tačiau turinčių užduotis veiksmų eigą ir užduočių atlikimą. 4 iš 4 tinkamai atliko prisijungimo užduotį, 4 iš 4 rado artėjantį atsiskaitymą ir 3 iš 4 žmonių tinkamai atliko visas likusias užduotis be pagalbos, vienas testuotojas ne iš karto pamatė paspaudžiamą tekstą „Grįžti į dienyną“, todėl nežinojo kaip grįžti į pagrindinį meniu, jam buvo suteikta nedidelė pagalba] | [Tikslas buvo pasiektas dauguma testuotojų (3 iš 4) tinkamai atliko visas užduotis be pagalbos, likęs testuotojas atliko užduotis su nedidele pagalba, dėl navigacijos problemos. Ateityje galima būtų pakeisti grįžimo į dienyną paspaudžiamą tekstą, kuris nukreipia naudotoją į pagrindinį meniu, paryškintu mygtuku. Žemiau prisegtos puslapių ekrano nuotraukos.] |

### Mokinio pagrindinis langas

![Mokinio pagrindinis langas](screenshots/student_dashboard.png)

### Namų darbų peržiūra

![Namų darbų langas](screenshots/student_homework.png)

### Atsiskaitymų peržiūra

![Atsiskaitymų langas](screenshots/student_exams.png)

### DI mokymosi asistentas

![DI asistento langas](screenshots/ai_assistant.png)

## SaaS veikimas ir paleidimas

**Prisijungimas ir klientų izoliacija**

[Naudotojo autentifikavimo duomenys perduodami JWT žetone. Serverio pusėje `JwtAuthenticationFilter` apdoroja žetoną, o `CustomUserDetailsService` įkelia naudotojo duomenis. Organizacijos izoliacija tikrinama pagal naudotojo organizacijos ID ir prašomo įrašo organizacijos ID. Jei mokyklos A naudotojas prašo mokyklos B mokinio duomenų, užklausa turi būti atmesta. Integracinis įrodymas – `OrganizationApiIsolationIntegrationTest`, žemiau testo rezultatai, skyriuje `Testų rezultatai`]

**Rolės**

[Sistema naudoja naudotojų roles `TEACHER` ir `STUDENT`. Rolė tikrinama Spring Security autorizavimo taisyklėse ir serverio logikoje. Pavyzdžiui prisijungęs naudotojas kaip `STUDENT` negali pasiekti mokytojo funkcijų pvz.: įrašyti pažymį mokiniui, sukurti namų darbus]

**Kliento konfigūracija**

[Organizacijos nustatymas `aiPersonalizationEnabled` saugomas `organization_settings` lentelėje. Pavyzdžiui, organizacijai, kurios ID yra 2, nustatymas gali būti išjungtas SQL komanda:

```sql
INSERT INTO organization_settings (organization_id, ai_personalization_enabled)
VALUES (2, false);
```

Atskiros galimybes kurti organizacijas (mokyklas) ir jų nustatymus nėra, nes jos buvo atsisakyta 1 etape (atsisakyta administratoriaus rolės), todėl organizacijos kuriamos duomenų bazės įrašų kūrimo klase `DataSeeder` arba sql komandomis.

Pakeitimo palyginimas: nustačius ai_personalization_enabled false, mokiniai priklausantys tai organizacijai (mokyklai), užklausiantys savo darbotvarkės gauna atsakymą: „Išjungus personalizaciją DI negali atsakyti į dienyno klausimus, susijusius su mokymosi darbotvarke.“, tai įgyvendinama `AIResponseValidator` klasės metodu `validateAIAnswer`, jeigu tą patį veiksmą pabando atlikti mokinys iš kitos organizacijos(mokyklos), o tos mokyklos ai_personalization_enabled nustatymas yra true, mokinys gauna atsakymą su savo darbotvarke.]

**API užklausa**

[Pavyzdžiui, mokiniui paprašius savo namų darbų sąrašo, API gauna HTTP užklausą su JWT autentifikacijos žetonu. Iš jo nustatomas prisijungęs naudotojas ir jo organizacija. Tuomet sistema kreipiasi į PostgreSQL duomenų bazę ir pagal mokinio bei organizacijos identifikatorius atrenka jam priklausančius namų darbus. Gauti duomenys grąžinami naršyklei.

Sistema veikia stateless principu – serverio procesas nelaiko ankstesnių užklausų būsenos savo atmintyje. Reikalinga informacija kiekvienai užklausai gaunama iš JWT žetono ir duomenų bazės. Todėl užklausą gali aptarnauti bet kuris serverio procesas, neturintis ankstesnių užklausų istorijos savo atmintyje.]

**Vietinis paleidimas**

[docker compose up --build -d]
[Projektas paleidžiamas iš šakninio katalogo, kuriame yra `Dockerfile`, `compose.yaml`, `.env` ir `pom.xml`. Prieš paleidimą turi veikti Docker Desktop, o Windows kompiuteryje – Ollama su pasirinktu ir atsisiųstu modeliu. Plačiau apie konfiguraciją README.md faile skyriuje `8. Projekto paleidimas`]

## Architektūros dokumentas ir AI

### Kas pasikeitė nuo I etapo ir kodėl

**Pradinis projektas**

[Nuoroda į I etapo dokumentą: failas README.md]

| I etapo planas                                                        | Galutinis sprendimas                                                                                              | Pakeitimo priežastis ir pasekmė                                                                                                                                             |
| --------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Sistema skirta mokyklos dienyno funkcijoms.                           | Sistema papildyta kelių organizacijų (mokyklų) palaikymu ir organizacijų nustatymais.                             | Reikėjo pridėti klientų nustatymus, dėl to išsiplėtė funkcionalumas ir AI atsakymo tikrinimas                                                                               |
| DI asistentas atsako į mokinio klausimus.                             | DI užklausos kontekstas sudaromas pagal personalizacijos nustatymą, o atsakymas tikrinamas `AIResponseValidator`. | Reikėjo riboti netinkamą ar su dienyno duomenimis nesuderinamą DI atsakymą.                                                                                                 |
| Pokalbio istorija nebuvo suplanuota.                                  | Pokalbio istorija saugoma PostgreSQL per `ConversationMessage`.                                                   | Duomenų bazės saugojimas leidžia išlaikyti istoriją po aplikacijos perkrovimo ir dalintis ja tarp kelių aplikacijos procesų, laikantis organizacijos ir mokinio filtravimo. |
| Sistema atsakinėja tik į klausimus, susijusius su mokinio darbotvarke | Sistema papildyta galimybe mokiniui užduoti bendro mokomojo tipo klausimą AI                                      | Pagrindinis modulis turėjo tik vieną funkciją ir atrodė beprasmis, po pakeitimo modulio funkcionalumas pasidarė platesnis ir naudingesnis                                   |

**Jei esminių pakeitimų nebuvo**

[Pradinis projekto tikslas – elektroninis dienynas su DI pagalba – išliko. Pagrindiniai pakeitimai susiję su SaaS pobūdžiu: organizacijų izoliacija, atskiri organizacijų nustatymai ir duomenų bazėje saugoma pokalbių istorija.]

### AI panaudojimas

[Kuriant projektą naudotas ChatGPT kaip pagalbinis įrankis architektūriniams sprendimams aptarti, Java / Spring kodui rengti, testų scenarijams formuluoti. Pasiūlymai buvo pritaikomi prie projekto klasių ir tikrinami peržiūrint kodą bei rengiant testus. Taip pat buvo panaudotas šio dokumento rengimui.]

| Įrankis ir užduotis                                 | Kas sugeneruota ir panaudota                                                                                           | Ką atmetėte ar perrašėte ir kodėl                                                                                                                            | Kaip patikrinote                                                                                                                                                                                 |
| --------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| ChatGPT – pokalbio istorijos saugojimo architektūra | Aptartas `ConversationMessage` esybės, repository ir `ConversationHistory` serviso variantas.                          | Sprendimą būtina sutikrinti su realiais esybių laukais, ryšiais ir repository metodų pavadinimais; pavyzdžiai nebuvo laikomi automatiškai teisingais.        | Kodo peržiūra ir integracinis testas (testai nurodyti žemiau, skyriuje `AI pagrįsta pagrindinė funkcija`).                                                                                       |
| ChatGPT – organizacijų izoliacijos testai           | Suformuluoti scenarijai su dviem organizacijomis ir skirtingų organizacijų naudotojais.                                | Testo išimtis dėl `UsernameNotFoundException` parodė, kad JWT filtras turi tvarkingai paversti netinkamą tapatybės / organizacijos kontekstą į 401 atsakymą. | `OrganizationApiIsolationIntegrationTest` (testai nurodyti žemiau, skyriuje `AI pagrįsta pagrindinė funkcija`)                                                                                   |
| ChatGPT – Docker konfigūracija ir dokumentacija     | Parengti `Dockerfile`, `compose.yaml` ir aplinkos kintamųjų pavyzdžiai.                                                | Ollama aplinkos kintamieji perkelti iš `db` į `app` servisą, nes juos naudoja Spring Boot aplikacija.                                                        | `docker compose ps` parodė veikiančią aplikaciją ir sveiką PostgreSQL konteinerį; Ollama integraciją aplikacijos lygiu dar reikia galutinai patikrinti. [Įrašykite galutinio bandymo rezultatą.] |
| ChatGPT – architektūros dokumento rengimas          | Parengti pradiniai architektūros dokumento aprašymai, komponentų paaiškinimai ir diagramos aprašymo pasiūlymai.        | Dalis informacijos buvo netiksli arba neatitiko realios projekto architektūros, todėl tekstas perrašytas pagal įgyvendintą sistemą.                          | Dokumento turinys sutikrintas su projekto kodu, paketais, klasėmis ir realiais sistemos funkcionalumais.                                                                                         |
| ChatGPT – autentifikacijos kūrimas                  | Pateikti JWT autentifikacijos, JwtAuthenticationFilter, SecurityConfig ir naudotojų vaidmenų valdymo kodo pavyzdžiai.  | Kodas koreguotas pagal esamą projekto struktūrą, prisijungimo logiką ir organizacijų izoliacijos reikalavimus.                                               | Kodo peržiūra, prisijungimo bandymai ir integraciniai autentifikacijos bei prieigos teisių testai.                                                                                               |
| ChatGPT – vartotojo sąsajos dizainas                | Sugeneruotos idėjos mokinio ir mokytojo langų išdėstymui, navigacijai, pažymių, namų darbų ir atsiskaitymų pateikimui. | Dizaino pasiūlymai koreguoti pagal projekto poreikius, esamus HTML ir CSS failus bei norimą vizualinį stilių.                                                | Rankiniu būdu peržiūrėti puslapiai ir patikrintas jų funkcionalumas naršyklėje.                                                                                                                  |

**AI kaip sistemos funkcija**

[DI asistentas yra viena iš sistemos funkcijų: jis gauna naudotojo klausimą ir, kai organizacijos nustatymai leidžia, aktualų mokinio dienyno kontekstą. `PromptBuilder` paruošia DI modeliui perduodamą kontekstą. `AIResponseValidator` tikrina grąžinto atsakymo struktūrą ir tai, ar atsakyme pateiktos dienyno užduotys atitinka perduotus duomenis bei taikomas taisykles. Jei atsakymas neatitinka validavimo taisyklių, jis neturi būti pateikiamas kaip patvirtintas teisingas atsakymas. Detaliau apie AI taisykles README.md faile skyriuje `3. Pagrindinis modulis`]

## Papildomų balų įrodymai

**AI pagrįsta pagrindinė funkcija**

[DI asistentas atsako į mokinio klausimus apie dienyną ir bendro pobūdžio temas. Kokybės patikrai naudojamas `AIResponseValidator` ir jo testai `AIResponseValidatorTest` (taisyklės aprašytos README.md faile, skyriuje `3. Pagrindinis modulis`, testų rezultatai šiame dokumente skyriuje `Testų rezultatai`).]

## Testų rezultatai

[[INFO]
[INFO] -------------------------------------------------------
[INFO] T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.el_dienynas.el_dienynas.AIResponseValidatorTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.194 s -- in com.el_dienynas.el_dienynas.AIResponseValidatorTest
[INFO] Running com.el_dienynas.el_dienynas.OrganizationApiIsolationIntegrationTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 5.256 s -- in com.el_dienynas.el_dienynas.OrganizationApiIsolationIntegrationTest
[INFO]
[INFO] Results:
[INFO]
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time: 8.696 s
[INFO] Finished at: 2026-12-11T00:34:38+02:00
[INFO] ------------------------------------------------------------------------]
