package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import model.*;
import dao.*;

// Fenêtre simple : formulaire, boutons et liste des salles.
public class GestionSalles extends JFrame implements ActionListener {
    private JTextField txtCode, txtCapacite, txtRecherche;
    private JComboBox<Batiment> cmbBatiment;
    private JComboBox<TypeSalle> cmbType;
    private JComboBox<String> cmbRecherche;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnRechercher, btnAfficher, btnEffacer;
    private JTable tableau;
    private DefaultTableModel modele;
    private SalleDAO dao = new SalleDAO();

    public GestionSalles() {
        setTitle("Gestion des salles");
        setSize(750, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel formulaire = new JPanel(new GridLayout(4, 2, 5, 5));
        txtCode = new JTextField();
        txtCapacite = new JTextField();
        cmbBatiment = new JComboBox<>();
        cmbType = new JComboBox<>();

        formulaire.add(new JLabel("Code :")); formulaire.add(txtCode);
        formulaire.add(new JLabel("Bâtiment :")); formulaire.add(cmbBatiment);
        formulaire.add(new JLabel("Capacité :")); formulaire.add(txtCapacite);
        formulaire.add(new JLabel("Type :")); formulaire.add(cmbType);
        add(formulaire, BorderLayout.NORTH);

        modele = new DefaultTableModel(new String[]{"Code", "Bâtiment", "Capacité", "Type"}, 0);
        tableau = new JTable(modele);
        tableau.setDefaultEditor(Object.class, null);
        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableau.getSelectedRow() != -1) {
                int ligne = tableau.convertRowIndexToModel(tableau.getSelectedRow());
                txtCode.setText(modele.getValueAt(ligne, 0).toString());
                txtCapacite.setText(modele.getValueAt(ligne, 2).toString());
                for (int i = 0; i < cmbBatiment.getItemCount(); i++) {
                    if (cmbBatiment.getItemAt(i).getNom().equals(modele.getValueAt(ligne, 1).toString())) {
                        cmbBatiment.setSelectedIndex(i);
                        break;
                    }
                }
                for (int i = 0; i < cmbType.getItemCount(); i++) {
                    if (cmbType.getItemAt(i).getNom().equals(modele.getValueAt(ligne, 3).toString())) {
                        cmbType.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JPanel bas = new JPanel(new GridLayout(2, 1));
        JPanel boutons = new JPanel(new FlowLayout());
        btnAjouter = new JButton("Ajouter");
        btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer");
        btnEffacer = new JButton("Effacer");
        boutons.add(btnAjouter); boutons.add(btnModifier);
        boutons.add(btnSupprimer); boutons.add(btnEffacer);
        bas.add(boutons);

        JPanel recherche = new JPanel(new FlowLayout());
        cmbRecherche = new JComboBox<>(new String[]{"Code", "Capacité minimale", "Bâtiment", "Type"});
        txtRecherche = new JTextField(15);
        btnRechercher = new JButton("Rechercher");
        btnAfficher = new JButton("Afficher tout");
        recherche.add(cmbRecherche); recherche.add(txtRecherche);
        recherche.add(btnRechercher); recherche.add(btnAfficher);
        bas.add(recherche);
        add(bas, BorderLayout.SOUTH);

        btnAjouter.addActionListener(this);
        btnModifier.addActionListener(this);
        btnSupprimer.addActionListener(this);
        btnEffacer.addActionListener(this);
        btnRechercher.addActionListener(this);
        btnAfficher.addActionListener(this);

        try {
            ReferenceDAO referenceDAO = new ReferenceDAO();
            for (Batiment b : referenceDAO.batiments()) cmbBatiment.addItem(b);
            for (TypeSalle t : referenceDAO.types()) cmbType.addItem(t);
            afficher(dao.trouverTous());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
        setVisible(true);
    }

    private Salle saisirSalle() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) throw new IllegalArgumentException("Saisissez le code.");
        int capacite = Integer.parseInt(txtCapacite.getText().trim());
        if (capacite <= 0) throw new IllegalArgumentException("La capacité doit être positive.");
        Batiment b = (Batiment) cmbBatiment.getSelectedItem();
        TypeSalle t = (TypeSalle) cmbType.getSelectedItem();
        if (b == null || t == null) throw new IllegalArgumentException("Choisissez le bâtiment et le type.");
        return new Salle(code, b, capacite, t);
    }

    private void afficher(List<Salle> liste) {
        modele.setRowCount(0);
        for (Salle s : liste) {
            modele.addRow(new Object[]{s.getCode(), s.getBatiment().getNom(), s.getCapacite(), s.getType().getNom()});
        }
    }

    private void rechercher() throws SQLException {
        String valeur = txtRecherche.getText().trim();
        int choix = cmbRecherche.getSelectedIndex();
        String code = "", batiment = "", type = "";
        int capacite = 0;
        if (choix == 0) code = valeur;
        else if (choix == 1) {
            capacite = Integer.parseInt(valeur);
            if (capacite <= 0) throw new IllegalArgumentException("Capacité positive attendue.");
        } else if (choix == 2) batiment = valeur;
        else type = valeur;
        afficher(dao.rechercher(code, capacite, batiment, type));
    }

    // Le code de salle est l'identifiant, comme l'ISBN dans le TP.
    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnAjouter) {
                if (dao.ajouter(saisirSalle())) JOptionPane.showMessageDialog(this, "Salle ajoutée !");
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnModifier) {
                if (dao.modifier(saisirSalle())) JOptionPane.showMessageDialog(this, "Salle modifiée !");
                else JOptionPane.showMessageDialog(this, "Code introuvable ou aucune modification.");
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnSupprimer) {
                String code = txtCode.getText().trim();
                if (code.isEmpty()) throw new IllegalArgumentException("Saisissez le code de la salle.");
                int choix = JOptionPane.showConfirmDialog(this, "Supprimer cette salle ?", "Confirmation", JOptionPane.YES_NO_OPTION);
                if (choix == JOptionPane.YES_OPTION) {
                    if (dao.supprimer(code)) JOptionPane.showMessageDialog(this, "Salle supprimée !");
                    else JOptionPane.showMessageDialog(this, "Salle introuvable.");
                    afficher(dao.trouverTous());
                }
            } else if (e.getSource() == btnRechercher) rechercher();
            else if (e.getSource() == btnAfficher) afficher(dao.trouverTous());
            else if (e.getSource() == btnEffacer) {
                txtCode.setText(""); txtCapacite.setText(""); txtRecherche.setText("");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La capacité doit être un entier.");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }
}
