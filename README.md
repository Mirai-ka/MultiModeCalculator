# MultiModeCalculator
Многорежимный калькулятор с динамической сменой интерфейса.

## Основные функции
- Три режима: Обычный, Инженерный, Программистский
- Динамическая смена layout через FrameLayout и меню
- Обычный режим: базовые арифметические операции
- Инженерный: sin/cos/tan, √, ^, π, скобки (на базе библиотеки exp4j)
- Программистский: побитовые операции (AND/OR/XOR/NOT), HEX-числа
- Красивый дизайн с отступами (margin=4dp вместо Space), тёмная тема
- История вычислений (ScrollView)

## Технологии
- Java
- FrameLayout для смены режимов
- exp4j для инженерных вычислений
- Menu и OptionsMenu
- Material Design

## Скриншоты
![Обычный режим](screenshots/simple_mode.png)
![Инженерный режим](screenshots/engineer_mode.png)
![Программистский режим](screenshots/programmer_mode.png)
![Меню](screenshots/menu.png)
![Вычисление](screenshots/calculation.png)

## Как запустить
1. Откройте проект в Android Studio
2. Запустите на эмуляторе или устройстве

Лабораторная работа №2.