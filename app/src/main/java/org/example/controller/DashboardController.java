package org.example.controller;

import org.example.dao.StudentDAO;
import org.example.model.Student;
import org.example.utils.AppProperties;

import javafx.animation.FadeTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.FileChooser;
import javafx.event.ActionEvent;
import javafx.util.Duration;
import java.io.File;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class DashboardController {

    @FXML
    private TableView<Student> table;
    @FXML
    private TableColumn<Student, String> colNumero;
    @FXML
    private TableColumn<Student, String> colNom;
    @FXML
    private TableColumn<Student, String> colPrenom;
    @FXML
    private TableColumn<Student, String> colDateNaissance;
    @FXML
    private TableColumn<Student, String> colNiveau;
    @FXML
    private TableColumn<Student, String> colTel;
    @FXML
    private TableColumn<Student, String> colSexe;
    @FXML
    private TextField searchField;

    private final StudentDAO dao = new StudentDAO();
    private final ObservableList<Student> data = FXCollections.observableArrayList();

    private static final Pattern E164 = Pattern.compile("^\\+[1-9]\\d{1,14}$");
    private static final Pattern NUMERO_PATTERN = Pattern.compile("^[A-Z0-9]+(?:\\s*-\\s*[A-Z0-9]+)*$");

    public void initialize() {
        colNumero.setCellValueFactory(
                c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNumeroInscription()));
        colNom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNom()));
        colPrenom.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPrenom()));
        colDateNaissance.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDateNaissance() != null ? c.getValue().getDateNaissance().toString() : ""));
        colNiveau.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNiveau()));
        colTel.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getNumeroTel() != null ? c.getValue().getNumeroTel() : ""));
        colSexe.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getSexe() != null ? c.getValue().getSexe() : ""));

        table.setItems(data);

        // Animation d'entrée du tableau
        fadeIn(table);

        refresh();
    }

    @FXML
    private void refresh() {
        List<Student> list = dao.getAll();
        data.setAll(list);
        fadeIn(table);
    }

    @FXML
    private void handleSearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty())
            refresh();
        else {
            data.setAll(dao.search(q));
            fadeIn(table);
        }
    }

    @FXML
    private void handleAdd() {
        Optional<Student> opt = showStudentDialog(null);
        opt.ifPresent(s -> {
            boolean ok = dao.insert(s);
            if (ok) {
                showInfo("Ajouté", "Étudiant ajouté avec succès.");
                refresh();
            } else {
                showError("Erreur", "Impossible d'ajouter l'étudiant (vérifier numéro unique ou la connexion).");
            }
        });
    }

    @FXML
    private void handleEdit() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Sélection requise", "Veuillez sélectionner un étudiant à modifier.");
            return;
        }
        Optional<Student> opt = showStudentDialog(selected);
        opt.ifPresent(s -> {
            boolean ok = dao.update(s);
            if (ok) {
                showInfo("Modifié", "Étudiant modifié avec succès.");
                refresh();
            } else {
                showError("Erreur", "Impossible de modifier l'étudiant.");
            }
        });
    }

    @FXML
    private void handleDelete() {
        Student selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Sélection requise", "Veuillez sélectionner un étudiant à supprimer.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Supprimer l'étudiant " + selected.getNumeroInscription() + " ?", ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            boolean ok = dao.delete(selected.getNumeroInscription());
            if (ok) {
                showInfo("Supprimé", "Étudiant supprimé.");
                refresh();
            } else
                showError("Erreur", "Impossible de supprimer l'étudiant.");
        }
    }

    @FXML
    private void handleExport() {
        FileChooser fc = new FileChooser();
        fc.setInitialFileName("etudiants.csv");
        File file = fc.showSaveDialog(table.getScene().getWindow());
        if (file == null)
            return;
        try (FileWriter fw = new FileWriter(file)) {
            fw.write("numero_inscription;nom;prenom;date_naissance;niveau;numero_tel;sexe\n");
            for (Student s : data) {
                fw.write(String.format("%s;%s;%s;%s;%s;%s;%s\n",
                        safe(s.getNumeroInscription()),
                        safe(s.getNom()),
                        safe(s.getPrenom()),
                        s.getDateNaissance() != null ? s.getDateNaissance().toString() : "",
                        safe(s.getNiveau()),
                        safe(s.getNumeroTel()),
                        safe(s.getSexe())));
            }
            showInfo("Export", "Export CSV effectué avec succès.");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur", "Impossible d'écrire le fichier CSV.");
        }
    }

    private boolean isNumeroValid(String numero) {
        return NUMERO_PATTERN.matcher(numero).matches();
    }

    private Optional<Student> showStudentDialog(Student existing) {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter étudiant" : "Modifier étudiant");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(6);
        grid.getStyleClass().add("grid-pane");

        TextField numeroField = new TextField();
        numeroField.setPromptText("Numero inscription");
        TextField nomField = new TextField();
        nomField.setPromptText("Nom");
        TextField prenomField = new TextField();
        prenomField.setPromptText("Prénom");
        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Date naissance");
        datePicker.setEditable(false);
        ComboBox<String> niveauBox = new ComboBox<>();
        niveauBox.setEditable(false);
        List<String> niveaux = AppProperties.getNiveaux();
        if (!niveaux.isEmpty())
            niveauBox.getItems().addAll(niveaux);
        TextField telField = new TextField();
        telField.setPromptText("Numéro téléphone (+...)");
        ComboBox<String> sexeBox = new ComboBox<>();
        sexeBox.getItems().addAll("garcon", "fille");

        if (existing != null) {
            numeroField.setText(existing.getNumeroInscription());
            numeroField.setDisable(true);
            nomField.setText(existing.getNom());
            prenomField.setText(existing.getPrenom());
            datePicker.setValue(existing.getDateNaissance());
            niveauBox.setValue(existing.getNiveau());
            telField.setText(existing.getNumeroTel());
            sexeBox.setValue(existing.getSexe());
        }

        int r = 0;
        grid.addRow(r++, new Label("N° inscription:"), numeroField);
        grid.addRow(r++, new Label("Nom:"), nomField);
        grid.addRow(r++, new Label("Prénom:"), prenomField);
        grid.addRow(r++, new Label("Date naissance:"), datePicker);
        grid.addRow(r++, new Label("Niveau:"), niveauBox);
        grid.addRow(r++, new Label("Téléphone:"), telField);
        grid.addRow(r++, new Label("Sexe:"), sexeBox);

        dialog.getDialogPane().setContent(grid);

        java.util.concurrent.atomic.AtomicReference<Student> resultRef = new java.util.concurrent.atomic.AtomicReference<>();

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String numero = numeroField.getText().trim();
            String nom = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            LocalDate dn = datePicker.getValue();
            String niveau = niveauBox.getValue();
            if (niveau == null) {
                niveau = "";
            } else {
                niveau = niveau.trim();
            }
            String tel = telField.getText().trim();
            String sexe = sexeBox.getValue();

            if (existing == null && numero.isEmpty()) {
                showError("Numero d'inscription", "Le numéro d'inscription est obligatoire.");
                event.consume();
                return;
            }
            if (existing == null && !isNumeroValid(numero)) {
                showError("Numéro d'inscription",
                        "Format invalide. Utilise uniquement chiffres (et éventuellement lettres) séparés par des tirets.");
                event.consume();
                return;
            }
            if (existing == null && dao.existsByNumeroInscription(numero)) {
                showError("Numero d'inscription", "Ce numéro existe déjà dans la base.");
                event.consume();
                return;
            }
            if (nom.isEmpty()) {
                showError("Nom", "Le nom ne peut pas être vide.");
                event.consume();
                return;
            }
            if (prenom.isEmpty()) {
                showError("Prenom", "Le prénom ne peut pas être vide.");
                event.consume();
                return;
            }
            if (dn == null) {
                showError("Date de naissance", "La date de naissance est obligatoire.");
                event.consume();
                return;
            }
            if (!dn.isBefore(LocalDate.now())) {
                showError("Date de naissance", "La date de naissance doit être antérieure à aujourd'hui.");
                event.consume();
                return;
            }
            if (niveau.isEmpty()) {
                showError("Niveau", "Le niveau est obligatoire.");
                event.consume();
                return;
            }
            if (!tel.isEmpty() && !isPhoneValid(tel)) {
                showError("Numero telephone", "Numéro invalide. Utilise le format international +261XXXXXXX");
                event.consume();
                return;
            }
            if (sexe == null || (!sexe.equals("garcon") && !sexe.equals("fille"))) {
                showError("Sexe", "Sélectionne le sexe (garcon ou fille).");
                event.consume();
                return;
            }

            if (existing != null)
                numero = existing.getNumeroInscription();
            resultRef.set(new Student(numero, nom, prenom, dn, niveau, tel, sexe));
        });
        dialog.setResultConverter(btn -> btn == ButtonType.OK ? resultRef.get() : null);

        return dialog.showAndWait();
    }

    private boolean isPhoneValid(String phone) {
        return E164.matcher(phone).matches();
    }

    private void showError(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private void showInfo(String titre, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(titre);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }

    private String safe(String s) {
        return s == null ? "" : s.replaceAll("[\\r\\n;]", " ");
    }

    // Méthode pour ajouter une animation fade-in
    private void fadeIn(javafx.scene.Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(300), node);
        ft.setFromValue(0.7);
        ft.setToValue(1.0);
        ft.play();
    }
}