# Morse Code Translator (JavaFX + Maven)

A clean, beginner-friendly two-way **Morse Code Translator** desktop application built with **Java 17**, **JavaFX 21**, and **Maven**, designed with a Warm Editorial / Vintage Modern interface.

---

## Features

- **English to Morse Code**
  - Converts letters `A–Z` (automatically uppercases lowercase input), digits `0–9`, and standard International Morse punctuation (`. , ? ' ! / ( ) & : ; = + - _ " $ @`).
  - Separates individual letters with a single space (` `) and separates words with ` / `.
  - Trims leading and trailing whitespace and preserves word boundaries.
  - Reports unsupported characters clearly instead of silently dropping them.

- **Morse Code to English**
  - Decodes dot-and-dash sequences (`.`, `-`) separated by spaces and `/` word separators.
  - Validates input and reports unrecognized sequences or invalid symbols without crashing.

- **Workspace Controls**
  - **Translate to Morse**: Converts English input into International Morse Code.
  - **Decode to English**: Converts Morse code input into English text.
  - **Swap**: Exchanges the current input and output across panels and switches translation direction.
  - **Copy**: Copies the active translated output to the system clipboard.
  - **Clear**: Clears all input and output fields.
  - **Reset**: Restores the application to its initial state.
  - **Reference Chart**: Opens a dedicated JavaFX window showing all `A–Z`, `0–9`, and supported punctuation mappings.

---

## Project Structure

```text
├── pom.xml
├── README.md
└── src
    ├── main
    │   ├── java
    │   │   ├── module-info.java
    │   │   └── com/morsecode/translator
    │   │       ├── Main.java
    │   │       ├── MainController.java
    │   │       └── MorseCodeTranslator.java
    │   └── resources
    │       └── com/morsecode/translator
    │           ├── main-view.fxml
    │           └── styles.css
    └── test
        └── java/com/morsecode/translator
            └── MorseCodeTranslatorTest.java
```

### Main Classes

1. **`Main.java`**: The JavaFX `Application` entry point. Loads `main-view.fxml`, attaches `styles.css`, configures the primary `Stage`, and launches the desktop window.
2. **`MorseCodeTranslator.java`**: Encapsulates the translation engine. Uses a single `HashMap<Character, String>` (`MORSE_CODE_MAP`) for English-to-Morse mapping, a reverse lookup helper (`findCharacterForMorse`) for decoding, a custom checked exception (`MorseTranslationException`) for input validation, and structured reference entries for the Reference Chart.
3. **`MainController.java`**: Handles FXML GUI events (`Translate`, `Decode`, `Swap`, `Copy`, `Clear`, `Reset`, and opening the separate `Reference Chart` JavaFX window) and updates inline validation/status feedback.

---

## Prerequisites

- **Java Development Kit (JDK) 17 or higher** (OpenJDK 17 or 21 recommended)
- **Apache Maven 3.8+**

---

## Running with Maven (Terminal)

1. Compile the project:
   ```bash
   mvn clean compile
   ```

2. Run the JavaFX application:
   ```bash
   mvn javafx:run
   ```

---

## Importing into IntelliJ IDEA

1. Open IntelliJ IDEA and choose **File → Open...**
2. Select the project root folder containing `pom.xml`.
3. Click **Open as Project** and allow IntelliJ to import the Maven dependencies (`javafx-controls`, `javafx-fxml`).
4. Open the **Maven** tool window (right sidebar), expand **Plugins → javafx**, and double-click **`javafx:run`** (or run `mvn javafx:run` in IntelliJ's terminal).

---

## Importing into Eclipse

1. Open Eclipse and choose **File → Import... → Maven → Existing Maven Projects**.
2. Browse to the project root folder containing `pom.xml` and click **Finish**.
3. Wait for Maven dependency resolution to complete.
4. Right-click the project → **Run As → Maven build...**, set **Goals** to `clean javafx:run`, and click **Run**.

---

## Running the Unit Tests

`src/test/java/com/morsecode/translator/MorseCodeTranslatorTest.java` is a zero-dependency Java test runner covering:
- English-to-Morse translation (letters, mixed case, whitespace)
- Numbers `0–9` and punctuation marks
- Morse-to-English decoding
- Empty input, unsupported characters, invalid symbols, malformed `/`, and unrecognized Morse sequence error handling

Run it from your IDE by executing `MorseCodeTranslatorTest.main`, or via terminal after compiling:
```bash
javac -d out src/main/java/com/morsecode/translator/MorseCodeTranslator.java src/test/java/com/morsecode/translator/MorseCodeTranslatorTest.java
java -cp out com.morsecode.translator.MorseCodeTranslatorTest
```
