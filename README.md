# Ninshu Tailed Addon 0.3.1

Minecraft 1.20.1 • Forge 47.4.0 • Java 17 • Ninshu Origins 0.4.2.7.1-1.20.1

## Виправлення запуску 0.3.1

У MantleHook замінено групову підміну аргументів на зміну одного параметра вибору моделі. Це прибирає потребу в синтетичному класі Args$1 для цього виклику. Форми, атаки, текстури та прогрес не змінено. Перед запуском прибери попередній JAR аддону з mods.

## Збірка та встановлення

Розпакуй ZIP у корінь репозиторію tailed-addon із заміною файлів. Поруч із build.gradle мають бути settings.gradle, src, checks та .github. Якщо вже маєш власний робочий build.yml, його можна залишити. Після коміту відкрий Actions → остання збірка → Artifacts → ninshu-tailed-addon. Для локальної збірки з Gradle 8.8 виконай gradle build.

Розпакуй артефакт. Заміни старий JAR аддону на ninshu-tailed-addon-0.3.1.jar на клієнті та сервері. Залиш Ninshu Origins і його залежності. Файли net/saberart потрібні лише для компіляції й виключені з JAR.

## Форми Ґюкі

Обирай форму через штатне колесо Ninshu. Увімкни ручні форми в налаштуваннях Ninshu, якщо вони вимкнені. Майстерність та печатка залишаються під контролем основного моду.

| Форма | Типовий JinMastery | Вигляд і бій |
| --- | --- | --- |
| 1 | 90 | Покров з рухомими язиками чакри, без хвостів |
| 2 | 170 | Два хвости чакри реагують на кроки, спринт, стрибок і приземлення |
| 3 | 240 | Три фізичні щупальця Ґюкі з присосками. Бокові б’ють по черзі |
| 4 | 320 | Оригінальна модель Ґюкі з вісьмома фізичними щупальцями й анімацією Ninshu |

Форми 3 та 4 мають окремі профілі. Значення form3RequiredMastery та form4RequiredMastery в секції gyuki конфігурації Ninshu задають пороги майстерності. Значення 320 та характеристики нової форми експериментальні. Четвертий режим використовує модель gyuki_second лише для відображення. Активна стадія лишається четвертою.

У третій формі в режимі тайдзюцу атаки через JinCombat.tryAttack замінюються ударом хвоста. Базова шкода 8 HP до модифікаторів. Один удар по одній цілі кожні 10 тіків, перевірка контакту на тіках 3–5. Центральний хвіст рухається за персонажем. Окремої анімації від першої особи немає. У четвертій формі аддон не замінює атаки тайдзюцу.

## Перевірка в грі

У F5 оглянь покров спереду, збоку та ззаду. У другій формі пройдися, розбіжися, підстрибни й зупинися. У третій перевір два послідовні удари по мобу, а також удар за стіною. На 320 майстерності перевір у колесі окрему четверту форму й порахуй щупальця. Перемкнися назад у другу форму після відновлення. Повтори з іншим клієнтом.

Тести checks/Test.java перевіряють рух та траєкторії. Повну збірку Forge і відображення в Minecraft треба перевірити окремо.

## 0.3.2 — intermediate animation update
- Stage 3: traveling whip sweep, 14-tick cycle, collision checked on ticks 4–9; damage unchanged.
- Stage 4: eight textured tentacles curl around the player using Ninshu's synchronized isBlocking flag. Native guard mechanics unchanged. Normal stage-four rendering resumes on release.
- Chakra wisps: adjusted motion amplitude and speed.
- Native technique category is not implemented in this intermediate update.
- Standalone Java curve/gait tests passed; full Forge build and in-game rendering not verified.

## 0.3.3
- Native chakra-color hook for Gyuki hair/compatible armor masks, stages 1–3.
- Sprint tail pose blends toward straight trailing paths.
- Strike path uses polar interpolation and torso clearance, shared with server hit detection.
- Guard uses staggered diagonal wraps and retains native head appendages by suppressing only the original body root during guard rendering.
- Standalone Curve/Gait assertions passed; Forge build and in-game rendering not verified.

## 0.3.4
Stage three renders physical tails only; hair cloak limited to stages one and two. Stage four uses eight continuous procedural tails at rest and during guard, with native horns retained. Both physical forms share the same tail mesh and scale family. Added tapered animated wisps and rising chakra motes. Pure Java curve tests passed; Forge build and in-game visuals not verified.

## 0.3.5
Stage four uses alternating physical tail strikes in fighting mode, with the same damage and cooldown as stage three. Blocking suppresses strikes. Network protocol 5.

## 0.3.6
Stage 4 active guard reduces eligible incoming damage by 75% at LivingHurtEvent, before vanilla armor. Bypass-armor and bypass-invulnerability sources are excluded. No persistent armor modifier.

### 0.3.10 — partial update
Restores the curved, vertically layered fourth-form idle paths from 0.3.7 (with the closer root and running blend from 0.3.9). Both client and server now select upper tentacles 6/7 for attacks. Fifth form and ability category are not implemented in this archive. Existing clearance assertion in checks/Test.java fails; Forge compilation and in-game rendering remain unverified.
