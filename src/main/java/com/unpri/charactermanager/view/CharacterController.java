package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

public class CharacterController {

    private static final int MAX_NAME_LENGTH = 20;
    private static final String FILTER_ALL = "Semua";

    private static final String STYLE_CARD_NORMAL =
            "-fx-background-color: #dfe6e9; -fx-background-radius: 6; -fx-padding: 8 12; -fx-cursor: hand;";
    private static final String STYLE_CARD_HOVER =
            "-fx-background-color: #b2bec3; -fx-background-radius: 6; -fx-padding: 8 12; -fx-cursor: hand;";
    private static final String STYLE_CARD_SELECTED =
            "-fx-background-color: #74b9ff; -fx-background-radius: 6; -fx-padding: 8 12; -fx-border-color: #0984e3; -fx-border-width: 1.5; -fx-border-radius: 6; -fx-cursor: hand;";

    @FXML private ComboBox<String> filterCombo;
    @FXML private Button sortButton;
    @FXML private Label countLabel;
    @FXML private Label nameCounter;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private Button saveButton;
    @FXML private Button resetButton;
    @FXML private Button deleteButton;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;

    private CharacterManager manager;
    private Character selectedCharacter;
    private Label selectedCard;
    private boolean sortByAttackDesc = false;

    private final ChangeListener<String> nameTextListener = (obs, oldVal, newVal) -> {
        updateNameCounterAndButton(newVal);
        clearMessage();
    };

    @FXML
    private void initialize() {
        if (typeCombo != null) {
            typeCombo.getItems().setAll(CharacterType.values());
            typeCombo.getSelectionModel().selectFirst();
        }

        if (filterCombo != null) {
            filterCombo.getItems().clear();
            filterCombo.getItems().add(FILTER_ALL);
            for (CharacterType type : CharacterType.values()) {
                filterCombo.getItems().add(type.name());
            }
            filterCombo.getSelectionModel().select(FILTER_ALL);
        }

        if (levelSpinner != null) {
            levelSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 999, 1));
            levelSpinner.setEditable(true);
        }

        if (nameField != null) {
            nameField.textProperty().removeListener(nameTextListener);
            nameField.textProperty().addListener(nameTextListener);
            updateNameCounterAndButton(nameField.getText());
        } else {
            updateNameCounterAndButton("");
        }

        updateDeleteButtonState();
        clearMessage();
        refreshList();
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        selectedCharacter = null;
        selectedCard = null;
        updateDeleteButtonState();
        refreshList();
    }

    @FXML
    private void handleFilter() {
        if (filterCombo == null) {
            refreshList();
            return;
        }
        String selected = filterCombo.getValue();
        if (selected == null || selected.isBlank()) {
            filterCombo.getSelectionModel().select(FILTER_ALL);
        }
        refreshList();
    }

    @FXML
    private void handleSort() {
        sortByAttackDesc = !sortByAttackDesc;
        if (sortButton != null) {
            sortButton.setText(sortByAttackDesc ? "Urut: ATK ↓" : "Urut ATK");
        }
        refreshList();
        if (statusLabel != null && manager != null) {
            String mode = sortByAttackDesc ? "Urutan: ATK tertinggi" : "Urutan: bawaan Model";
            setSummaryText(getFilteredCharacters().size(), manager.getTotalCharacters(), mode);
        }
    }

    @FXML
    private void handleNameKey(KeyEvent event) {
        if (event != null && event.getCode() == KeyCode.ESCAPE) {
            resetForm();
            clearMessage();
            clearSelection();
            if (nameField != null) {
                nameField.requestFocus();
            }
            event.consume();
        }
    }

    @FXML
    private void handleSave() {
        clearMessage();

        String name = (nameField == null || nameField.getText() == null)
                ? ""
                : nameField.getText().trim();
        String nameProblem = validateName(name);
        if (nameProblem != null) {
            showError(nameProblem, nameField);
            if (nameField != null) {
                nameField.requestFocus();
            }
            return;
        }

        if (manager == null) {
            showError("Model belum terhubung", nameField);
            return;
        }

        int level;
        try {
            levelSpinner.commitValue();
            String rawLevel = (levelSpinner.isEditable() && levelSpinner.getEditor() != null)
                    ? levelSpinner.getEditor().getText().trim()
                    : String.valueOf(levelSpinner.getValue());
            level = Integer.parseInt(rawLevel);
        } catch (NumberFormatException ex) {
            showError("Level harus berupa angka", levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        CharacterType role = typeCombo.getValue();
        if (role == null) {
            showError("Role wajib dipilih", typeCombo);
            typeCombo.requestFocus();
            return;
        }

        try {
            Character created = new Character(name, role, level);
            manager.addCharacter(created);
        } catch (IllegalArgumentException ex) {
            String msg = (ex.getMessage() == null || ex.getMessage().isBlank())
                    ? "Data karakter tidak valid"
                    : ex.getMessage();
            showError(msg, levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        resetForm();
        showSuccess("Tersimpan: " + name);
        if (nameField != null) {
            nameField.requestFocus();
        }
        refreshList();
    }

    @FXML
    private void handleReset() {
        resetForm();
        clearMessage();
        clearSelection();
        if (nameField != null) {
            nameField.requestFocus();
        }
    }

    @FXML
    private void handleDelete() {
        if (manager == null || selectedCharacter == null) {
            updateDeleteButtonState();
            return;
        }

        String targetName = selectedCharacter.getName();
        boolean removed = manager.removeCharacter(targetName);
        clearSelection();

        if (removed) {
            showSuccess("Dihapus: " + targetName);
        } else {
            showError("Karakter tidak ditemukan di Model", null);
        }
        refreshList();
    }

    private void updateNameCounterAndButton(String rawText) {
        String text = rawText == null ? "" : rawText;
        int length = text.length();

        if (nameCounter != null) {
            nameCounter.setText(length + "/" + MAX_NAME_LENGTH);
            if (length > MAX_NAME_LENGTH) {
                nameCounter.setStyle("-fx-text-fill: #d63031; -fx-font-weight: bold;");
            } else {
                nameCounter.setStyle("-fx-text-fill: #636e72;");
            }
        }

        if (saveButton != null) {
            saveButton.setDisable(text.trim().isEmpty());
        }
    }

    private void updateDeleteButtonState() {
        if (deleteButton != null) {
            deleteButton.setDisable(selectedCharacter == null);
        }
    }

    private String validateName(String name) {
        if (name.isEmpty()) {
            return "Nama wajib diisi";
        }
        if (name.length() < 3 || name.length() > MAX_NAME_LENGTH) {
            return "Nama harus 3-20 karakter";
        }
        if (!name.matches("[A-Za-z ]+")) {
            return "Nama hanya huruf dan spasi";
        }
        if (manager != null && manager.isNameTaken(name)) {
            return "Nama sudah dipakai";
        }
        return null;
    }

    private void refreshList() {
        if (cardsBox == null) {
            return;
        }

        cardsBox.getChildren().clear();
        selectedCard = null;

        if (manager == null) {
            cardsBox.getChildren().add(createEmptyLabel("Belum ada karakter tersimpan"));
            updateDeleteButtonState();
            setSummaryText(0, 0, "Menunggu Model");
            return;
        }

        int total = manager.getTotalCharacters();
        List<Character> displayed = new ArrayList<>(getFilteredCharacters());

        if (sortByAttackDesc) {
            displayed.sort(Comparator.comparingInt(Character::getAttackPower).reversed());
        }

        if (selectedCharacter != null && manager.findByName(selectedCharacter.getName()) == null) {
            selectedCharacter = null;
        }
        updateDeleteButtonState();

        if (displayed.isEmpty()) {
            String filterValue = getSelectedFilterValue();
            String emptyText = FILTER_ALL.equals(filterValue)
                    ? "Belum ada karakter tersimpan"
                    : "Tidak ada karakter untuk role " + filterValue;
            cardsBox.getChildren().add(createEmptyLabel(emptyText));
        } else {
            for (Character c : displayed) {
                if (c != null) {
                    Label card = createCard(c);
                    if (isSameCharacter(c, selectedCharacter)) {
                        selectedCard = card;
                        selectedCharacter = c;
                        card.setStyle(STYLE_CARD_SELECTED);
                    }
                    cardsBox.getChildren().add(card);
                }
            }
        }

        updateDeleteButtonState();
        setSummaryText(displayed.size(), total, "Siap");
    }

    private List<Character> getFilteredCharacters() {
        if (manager == null) {
            return List.of();
        }
        String selected = getSelectedFilterValue();
        if (FILTER_ALL.equals(selected)) {
            return manager.getAllCharacters();
        }

        try {
            CharacterType type = CharacterType.valueOf(selected);
            ArrayList<Character> byType = manager.findByType(type);
            return byType == null ? List.of() : byType;
        } catch (IllegalArgumentException ex) {
            return manager.getAllCharacters();
        }
    }

    private String getSelectedFilterValue() {
        if (filterCombo == null || filterCombo.getValue() == null || filterCombo.getValue().isBlank()) {
            return FILTER_ALL;
        }
        return filterCombo.getValue();
    }

    private Label createEmptyLabel(String text) {
        Label empty = new Label(text);
        empty.setStyle("-fx-text-fill: #636e72; -fx-font-style: italic; -fx-padding: 12 4;");
        return empty;
    }

    private void setSummaryText(int shown, int total, String stateText) {
        double avgLevel = (manager != null) ? manager.getAverageLevel() : 0.0;
        String avgFormatted = String.format(Locale.US, "%.1f", avgLevel);

        if (countLabel != null) {
            countLabel.setText(shown + " dari " + total);
        }
        if (statusLabel != null) {
            statusLabel.setText("Total: " + total + " karakter  |  Rata-rata Lv: " + avgFormatted + "  |  " + stateText);
        }
    }

    private Label createCard(Character c) {
        String info = c.getName()
                + " | " + c.getType()
                + " | Lv." + c.getLevel()
                + " | HP:" + c.getHitPoints()
                + " | ATK:" + c.getAttackPower();

        Label card = new Label(info);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle(STYLE_CARD_NORMAL);

        card.setOnMouseEntered(event -> {
            if (card != selectedCard) {
                card.setStyle(STYLE_CARD_HOVER);
            }
        });

        card.setOnMouseExited(event -> {
            if (card != selectedCard) {
                card.setStyle(STYLE_CARD_NORMAL);
            }
        });

        card.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                selectCard(card, c);
                if (nameField != null) {
                    nameField.setText(c.getName());
                    nameField.positionCaret(c.getName().length());
                    nameField.requestFocus();
                }
                if (manager != null) {
                    setSummaryText(getFilteredCharacters().size(), manager.getTotalCharacters(),
                            "Disalin ke form: " + c.getName());
                }
                return;
            }

            if (card == selectedCard) {
                clearSelection();
                if (manager != null) {
                    setSummaryText(getFilteredCharacters().size(), manager.getTotalCharacters(), "Pilihan dibatalkan");
                }
            } else {
                selectCard(card, c);
                if (manager != null) {
                    setSummaryText(getFilteredCharacters().size(), manager.getTotalCharacters(), "Dipilih: " + c.getName());
                }
            }
        });

        return card;
    }

    private void selectCard(Label card, Character c) {
        clearSelection();
        selectedCard = card;
        selectedCharacter = c;
        if (card != null) {
            card.setStyle(STYLE_CARD_SELECTED);
        }
        updateDeleteButtonState();
    }

    private void clearSelection() {
        if (selectedCard != null) {
            selectedCard.setStyle(STYLE_CARD_NORMAL);
            selectedCard = null;
        }
        selectedCharacter = null;
        updateDeleteButtonState();
    }

    private boolean isSameCharacter(Character a, Character b) {
        if (a == null || b == null) {
            return false;
        }
        if (a == b) {
            return true;
        }
        return a.getName() != null && a.getName().equalsIgnoreCase(b.getName());
    }

    private void resetForm() {
        if (nameField != null) {
            nameField.clear();
        }
        if (typeCombo != null) {
            typeCombo.getSelectionModel().selectFirst();
        }
        if (levelSpinner != null) {
            if (levelSpinner.getValueFactory() != null) {
                levelSpinner.getValueFactory().setValue(1);
            }
            if (levelSpinner.getEditor() != null) {
                levelSpinner.getEditor().setText("1");
            }
        }
        updateNameCounterAndButton("");
    }

    private void showError(String text, Control source) {
        if (messageLabel != null) {
            messageLabel.setText(text);
            messageLabel.setStyle("-fx-text-fill: #d63031;");
        }
        if (source != null) {
            source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");
        }
    }

    private void showSuccess(String text) {
        if (messageLabel != null) {
            messageLabel.setText(text);
            messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
        }
    }

    private void clearMessage() {
        if (messageLabel != null) {
            messageLabel.setText(" ");
            messageLabel.setStyle("");
        }
        if (nameField != null) {
            nameField.setStyle("");
        }
        if (typeCombo != null) {
            typeCombo.setStyle("");
        }
        if (levelSpinner != null) {
            levelSpinner.setStyle("");
        }
    }
}