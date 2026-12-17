package com.morsecode.translator;

import com.morsecode.translator.MorseCodeTranslator.MorseTranslationException;
import com.morsecode.translator.MorseCodeTranslator.ReferenceEntry;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Objects;

/**
 * Controller for the main translation workspace.
 * Handles GUI events, delegates translation logic to MorseCodeTranslator,
 * and manages validation feedback and the Reference Chart dialog.
 */
public class MainController {

    private enum Direction {
        ENGLISH_TO_MORSE,
        MORSE_TO_ENGLISH
    }

    @FXML
    private VBox englishCard;

    @FXML
    private VBox morseCard;

    @FXML
    private Label directionBadgeLabel;

    @FXML
    private TextArea englishInputArea;

    @FXML
    private TextArea morseOutputArea;

    @FXML
    private TextArea morseInputArea;

    @FXML
    private TextArea englishOutputArea;

    @FXML
    private Button translateButton;

    @FXML
    private Button decodeButton;

    @FXML
    private Button swapButton;

    @FXML
    private Button copyButton;

    @FXML
    private Button clearButton;

    @FXML
    private Button resetButton;

    @FXML
    private HBox feedbackBanner;

    @FXML
    private Label feedbackTitleLabel;

    @FXML
    private Label feedbackMessageLabel;

    private final MorseCodeTranslator translator = new MorseCodeTranslator();
    private Direction activeDirection = Direction.ENGLISH_TO_MORSE;
    private Stage referenceStage;

    /**
     * Initializes UI listeners and default workspace state after FXML injection.
     */
    @FXML
    public void initialize() {
        // Automatically update active direction and clear stale error banners when typing.
        englishInputArea.textProperty().addListener((obs, oldVal, newVal) -> {
            setActiveDirection(Direction.ENGLISH_TO_MORSE);
            hideErrorIfVisible();
        });

        morseInputArea.textProperty().addListener((obs, oldVal, newVal) -> {
            setActiveDirection(Direction.MORSE_TO_ENGLISH);
            hideErrorIfVisible();
        });

        updateDirectionVisuals();
        showInfo("Ready. Enter English text on the left or Morse code on the right.");
    }

    /**
     * Translates English text from the English input box into International Morse Code.
     */
    @FXML
    private void handleTranslate() {
        setActiveDirection(Direction.ENGLISH_TO_MORSE);
        try {
            String input = englishInputArea.getText();
            String morseResult = translator.englishToMorse(input);
            morseOutputArea.setText(morseResult);
            showInfo("Translated English text to International Morse Code.");
        } catch (MorseTranslationException ex) {
            morseOutputArea.clear();
            showError(ex.getMessage());
        }
    }

    /**
     * Decodes International Morse Code from the Morse input box into English text.
     */
    @FXML
    private void handleDecode() {
        setActiveDirection(Direction.MORSE_TO_ENGLISH);
        try {
            String input = morseInputArea.getText();
            String englishResult = translator.morseToEnglish(input);
            englishOutputArea.setText(englishResult);
            showInfo("Decoded Morse code into English text.");
        } catch (MorseTranslationException ex) {
            englishOutputArea.clear();
            showError(ex.getMessage());
        }
    }

    /**
     * Exchanges the current input and output across panels and switches translation direction.
     */
    @FXML
    private void handleSwap() {
        if (activeDirection == Direction.ENGLISH_TO_MORSE) {
            String currentEnglish = englishInputArea.getText();
            String currentMorse = morseOutputArea.getText();

            if ((currentEnglish == null || currentEnglish.trim().isEmpty())
                && (currentMorse == null || currentMorse.trim().isEmpty())) {
                setActiveDirection(Direction.MORSE_TO_ENGLISH);
                morseInputArea.requestFocus();
                showInfo("Switched active direction to Morse to English.");
                return;
            }

            morseInputArea.setText(currentMorse);
            englishOutputArea.setText(currentEnglish.trim().toUpperCase());
            setActiveDirection(Direction.MORSE_TO_ENGLISH);
            morseInputArea.requestFocus();
            showInfo("Swapped output into Morse input and switched direction to Morse to English.");
        } else {
            String currentMorse = morseInputArea.getText();
            String currentEnglish = englishOutputArea.getText();

            if ((currentMorse == null || currentMorse.trim().isEmpty())
                && (currentEnglish == null || currentEnglish.trim().isEmpty())) {
                setActiveDirection(Direction.ENGLISH_TO_MORSE);
                englishInputArea.requestFocus();
                showInfo("Switched active direction to English to Morse.");
                return;
            }

            englishInputArea.setText(currentEnglish);
            morseOutputArea.setText(currentMorse.trim());
            setActiveDirection(Direction.ENGLISH_TO_MORSE);
            englishInputArea.requestFocus();
            showInfo("Swapped output into English input and switched direction to English to Morse.");
        }
    }

    /**
     * Copies the current output text from the active translation direction to the system clipboard.
     */
    @FXML
    private void handleCopy() {
        String textToCopy = (activeDirection == Direction.ENGLISH_TO_MORSE)
            ? morseOutputArea.getText()
            : englishOutputArea.getText();

        // Fallback to the other output panel if the active panel's output is blank.
        if (textToCopy == null || textToCopy.trim().isEmpty()) {
            textToCopy = (activeDirection == Direction.ENGLISH_TO_MORSE)
                ? englishOutputArea.getText()
                : morseOutputArea.getText();
        }

        if (textToCopy == null || textToCopy.trim().isEmpty()) {
            showError("Nothing to copy yet. Translate or decode text first.");
            return;
        }

        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(textToCopy);
        clipboard.setContent(content);

        showInfo("Copied translated output to your clipboard.");
    }

    /**
     * Clears both input and output text areas in the workspace.
     */
    @FXML
    private void handleClear() {
        englishInputArea.clear();
        morseOutputArea.clear();
        morseInputArea.clear();
        englishOutputArea.clear();
        showInfo("Cleared all input and output fields.");
    }

    /**
     * Restores the entire application to its initial state.
     */
    @FXML
    private void handleReset() {
        englishInputArea.clear();
        morseOutputArea.clear();
        morseInputArea.clear();
        englishOutputArea.clear();
        setActiveDirection(Direction.ENGLISH_TO_MORSE);
        englishInputArea.requestFocus();
        showInfo("Application reset to its initial state.");
    }

    /**
     * Opens the International Morse Code Reference Chart in a separate JavaFX window.
     */
    @FXML
    private void handleOpenReference() {
        if (referenceStage != null && referenceStage.isShowing()) {
            referenceStage.toFront();
            return;
        }

        referenceStage = buildReferenceStage();
        referenceStage.show();
    }

    private Stage buildReferenceStage() {
        Stage stage = new Stage();
        stage.setTitle("International Morse Code Reference");
        stage.initModality(Modality.NONE);
        if (englishInputArea.getScene() != null) {
            stage.initOwner(englishInputArea.getScene().getWindow());
        }

        VBox container = new VBox(16);
        container.getStyleClass().add("reference-root");
        container.setPadding(new Insets(24));

        Label heading = new Label("International Morse Code Chart");
        heading.getStyleClass().add("reference-title");

        Label subtitle = new Label(
            "Standard ITU-R M.1677 mapping. Separate letters with a single space and separate words with '/'."
        );
        subtitle.getStyleClass().add("reference-subtitle");
        subtitle.setWrapText(true);

        VBox sectionsBox = new VBox(20);
        List<ReferenceEntry> entries = translator.getReferenceEntries();

        sectionsBox.getChildren().add(createReferenceSection("Letters (A-Z)", entries));
        sectionsBox.getChildren().add(createReferenceSection("Numbers (0-9)", entries));
        sectionsBox.getChildren().add(createReferenceSection("Punctuation", entries));

        ScrollPane scrollPane = new ScrollPane(sectionsBox);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("reference-scroll");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_RIGHT);
        Button closeButton = new Button("Close Reference");
        closeButton.getStyleClass().add("secondary-button");
        closeButton.setOnAction(e -> stage.close());
        footer.getChildren().add(closeButton);

        container.getChildren().addAll(heading, subtitle, scrollPane, footer);

        Scene scene = new Scene(container, 700, 580);
        scene.getStylesheets().add(
            Objects.requireNonNull(
                getClass().getResource("/com/morsecode/translator/styles.css")
            ).toExternalForm()
        );

        stage.setScene(scene);
        stage.setMinWidth(560);
        stage.setMinHeight(460);
        return stage;
    }

    private VBox createReferenceSection(String category, List<ReferenceEntry> allEntries) {
        VBox section = new VBox(10);

        Label sectionTitle = new Label(category);
        sectionTitle.getStyleClass().add("section-heading");

        FlowPane grid = new FlowPane();
        grid.setHgap(10);
        grid.setVgap(10);

        for (ReferenceEntry entry : allEntries) {
            if (entry.getCategory().equals(category)) {
                VBox cell = new VBox(4);
                cell.getStyleClass().add("reference-cell");
                cell.setPrefWidth(category.equals("Punctuation") ? 148 : 96);

                Label charLabel = new Label(entry.getLabel());
                charLabel.getStyleClass().add("reference-char");

                Label codeLabel = new Label(entry.getMorseCode());
                codeLabel.getStyleClass().add("reference-morse");

                cell.getChildren().addAll(charLabel, codeLabel);
                grid.getChildren().add(cell);
            }
        }

        section.getChildren().addAll(sectionTitle, grid);
        return section;
    }

    private void setActiveDirection(Direction direction) {
        this.activeDirection = direction;
        updateDirectionVisuals();
    }

    private void updateDirectionVisuals() {
        englishCard.getStyleClass().remove("workspace-card-active");
        morseCard.getStyleClass().remove("workspace-card-active");

        if (activeDirection == Direction.ENGLISH_TO_MORSE) {
            englishCard.getStyleClass().add("workspace-card-active");
            directionBadgeLabel.setText("Active Direction: English to Morse");
        } else {
            morseCard.getStyleClass().add("workspace-card-active");
            directionBadgeLabel.setText("Active Direction: Morse to English");
        }
    }

    private void showError(String message) {
        feedbackBanner.getStyleClass().removeAll("feedback-info", "feedback-error");
        feedbackBanner.getStyleClass().add("feedback-error");
        feedbackTitleLabel.setText("Input Notice");
        feedbackMessageLabel.setText(message);
    }

    private void showInfo(String message) {
        feedbackBanner.getStyleClass().removeAll("feedback-info", "feedback-error");
        feedbackBanner.getStyleClass().add("feedback-info");
        feedbackTitleLabel.setText("Status");
        feedbackMessageLabel.setText(message);
    }

    private void hideErrorIfVisible() {
        if (feedbackBanner.getStyleClass().contains("feedback-error")) {
            showInfo("Input updated. Click Translate or Decode when ready.");
        }
    }
}
