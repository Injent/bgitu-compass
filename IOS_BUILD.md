# Сборка iOS в Xcode

## Подготовка

- Mac с Apple Silicon: проект поддерживает `iosSimulatorArm64` для симулятора и `iosArm64` для устройства. Intel-симулятор не настроен.
- Полная установка Xcode с iOS SDK и хотя бы одним iOS Simulator runtime. Минимальная версия ОС приложения — iOS 16. Откройте Xcode один раз, примите лицензию и установите запрошенные компоненты. В **Xcode → Settings → Locations → Command Line Tools** выберите установленный Xcode.
- JDK 17, доступный через `/usr/libexec/java_home -v 17`. Фаза сборки автоматически задаёт `JAVA_HOME`, если он ещё не задан.
- Android SDK для конфигурации Android-модулей Gradle. В корне проекта создайте локальный, не публикуемый `local.properties` со строкой `sdk.dir=/Users/ВАШ_ПОЛЬЗОВАТЕЛЬ/Library/Android/sdk` (или вашим фактическим путём). Установите через Android Studio SDK Manager платформу и Build Tools, указанные в Gradle проекта.
- Доступ к интернету для первой загрузки Gradle, Kotlin/Native и зависимостей.

## Запуск в симуляторе

1. Откройте `iosApp/Compass.xcodeproj` в Xcode.
2. Выберите схему **Compass** в верхней панели.
3. В списке устройств выберите установленный симулятор iPhone или iPad с iOS 16 или новее. Если симулятора нет, установите iOS runtime в настройках Xcode и создайте устройство через **Window → Devices and Simulators**.
4. Нажмите **Run (⌘R)**. Первая сборка может занять несколько минут: Xcode сам запускает `:shared:embedAndSignAppleFrameworkForXcode`, собирает Kotlin и затем Swift-обёртку. Отдельно собирать framework или устанавливать CocoaPods не требуется.
5. Для запуска на физическом устройстве выберите свою команду в **Compass → Signing & Capabilities → Team**. Для симулятора команда разработчика не нужна. При конфликте идентификатора подписи задайте свой Bundle Identifier; исходное значение — `ru.bgitu.app`.

SwiftUI-контейнер открывает `MainViewControllerKt.MainViewController()` из общего модуля `Shared`. Интерфейс приложения создаёт Compose Multiplatform.

## Проверка из терминала

Из корня репозитория:

```sh
xcodebuild -list -project iosApp/Compass.xcodeproj
xcodebuild -showdestinations -project iosApp/Compass.xcodeproj -scheme Compass
```

Скопируйте UUID подходящего симулятора из списка и выполните:

```sh
xcodebuild -project iosApp/Compass.xcodeproj -scheme Compass \
  -configuration Debug -destination 'platform=iOS Simulator,id=UUID_СИМУЛЯТОРА' \
  -derivedDataPath /tmp/compass-ios-build build
xcrun simctl boot UUID_СИМУЛЯТОРА
xcrun simctl bootstatus UUID_СИМУЛЯТОРА -b
xcrun simctl install UUID_СИМУЛЯТОРА /tmp/compass-ios-build/Build/Products/Debug-iphonesimulator/Compass.app
xcrun simctl launch UUID_СИМУЛЯТОРА ru.bgitu.app
```

Если симулятор уже запущен, пропустите `simctl boot`.

## Настройки интеграции

В обеих конфигурациях Xcode уже заданы:

- **Framework Search Paths**: `$(SRCROOT)/../shared/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)` с сохранением `$(inherited)`.
- **Other Linker Flags**: `$(inherited) -framework Shared`.
- **Runpath Search Paths**: `$(inherited) @executable_path/Frameworks`.
- **User Script Sandboxing**: `NO`, чтобы Gradle мог собрать Kotlin framework.
- Первая **Build Phase**, перед компиляцией Swift: `bash ./gradlew :shared:embedAndSignAppleFrameworkForXcode` из корня репозитория.

Если Xcode сообщает `No such module Shared`, проверьте ошибку в фазе **Build Shared Kotlin Framework**: обычно причина — недоступный JDK, Android SDK или не скачанные зависимости. Саму задачу `embedAndSignAppleFrameworkForXcode` следует запускать через Xcode, который передаёт ей SDK, архитектуру и каталоги сборки.

Если `xcodebuild` сообщает, что активна `/Library/Developer/CommandLineTools`, выберите полный Xcode в настройках **Command Line Tools**. Одних Apple Command Line Tools недостаточно для сборки и запуска iOS.
