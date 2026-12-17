РГР «Большой термометр» — окончательный вариант

Требования: JDK 8 или новее. Внешние библиотеки не нужны.

Запуск в IntelliJ IDEA:
1. Распакуй ZIP.
2. В IntelliJ IDEA выбери File → Open и укажи файл settings.gradle (или папку RGR-final).
3. Дождись импорта Gradle и установи JDK 17 в настройках проекта.
4. Открой src/Main.java и нажми Run рядом с методом main.

Запуск из командной строки из папки проекта:
  javac -encoding UTF-8 -d out src/Main.java src/controller/ThermometerController.java src/model/TemperatureSensor.java src/observer/Observable.java src/observer/Observer.java src/view/BigThermometerView.java
  java -cp out Main

Возможности:
- графический термометр со шкалой от -30 до +50 °C;
- ручное измерение;
- автоматическое измерение раз в секунду (включается/выключается кнопкой);
- сброс к 20 °C;
- журнал всех попыток измерения;
- порог: обновление при |ΔT| >= 0,5 °C;
- модель уведомляет представление через Observer;
- MVC: model, view, controller — раздельные пакеты.

Архитектура:
Model — TemperatureSensor хранит температуру, генерирует измерения и управляет подписчиками.
View — BigThermometerView отображает шкалу, показание, статус и журнал.
Controller — ThermometerController связывает модель и представление, обрабатывает кнопки и таймер.
Observer — интерфейсы Observable и Observer обеспечивают уведомление представления.

Примечание: при измерении ниже порога текущая температура не меняется, но запись об этой попытке появляется в журнале. Значение ровно 0,5 °C проходит порог.
