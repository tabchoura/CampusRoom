package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;
import model.Enseignant;
import dao.EnseignantDAO;

public class GestionEnseignants extends JFrame implements ActionListener {
    private JTextField txtMatricule, txtNom, txtDepartement, txtEmail;
    private JTextField txtRechercheNom, txtRechercheDept;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnRechercher, btnAfficher, btnEffacer;
    private DefaultTableModel modele;
    private EnseignantDAO dao = new EnseignantDAO();

    public GestionEnseignants() {
        setTitle("Gestion des enseignants");
        setSize(800, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel formulaire = new JPanel(new GridLayout(4, 2, 5, 5));
        txtMatricule = new JTextField();
        txtNom = new JTextField();
        txtDepartement = new JTextField();
        txtEmail = new JTextField();
        formulaire.add(new JLabel("Matricule :")); formulaire.add(txtMatricule);
        formulaire.add(new JLabel("Nom :")); formulaire.add(txtNom);
        formulaire.add(new JLabel("Département :")); formulaire.add(txtDepartement);
        formulaire.add(new JLabel("Email :")); formulaire.add(txtEmail);
        add(formulaire, BorderLayout.NORTH);

        modele = new DefaultTableModel(new String[]{"Matricule", "Nom", "Département", "Email"}, 0);
        JTable tableau = new JTable(modele);
        tableau.setDefaultEditor(Object.class, null);
        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableau.getSelectedRow() != -1) {
                int ligne = tableau.convertRowIndexToModel(tableau.getSelectedRow());
                txtMatricule.setText(modele.getValueAt(ligne, 0).toString());
                txtNom.setText(modele.getValueAt(ligne, 1).toString());
                txtDepartement.setText(modele.getValueAt(ligne, 2).toString());
                txtEmail.setText(modele.getValueAt(ligne, 3).toString());
            }
        });
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JPanel bas = new JPanel(new GridLayout(2, 1));
        JPanel boutons = new JPanel(new FlowLayout());
        btnAjouter = new JButton("Ajouter"); btnModifier = new JButton("Modifier");
        btnSupprimer = new JButton("Supprimer"); btnEffacer = new JButton("Effacer");
        boutons.add(btnAjouter); boutons.add(btnModifier); boutons.add(btnSupprimer); boutons.add(btnEffacer);
        bas.add(boutons);

        JPanel recherche = new JPanel(new FlowLayout());
        txtRechercheNom = new JTextField(10); txtRechercheDept = new JTextField(10);
        btnRechercher = new JButton("Rechercher"); btnAfficher = new JButton("Afficher tout");
        recherche.add(new JLabel("Nom :")); recherche.add(txtRechercheNom);
        recherche.add(new JLabel("Département :")); recherche.add(txtRechercheDept);
        recherche.add(btnRechercher); recherche.add(btnAfficher);
        bas.add(recherche); add(bas, BorderLayout.SOUTH);

        btnAjouter.addActionListener(this); btnModifier.addActionListener(this);
        btnSupprimer.addActionListener(this); btnEffacer.addActionListener(this);
        btnRechercher.addActionListener(this); btnAfficher.addActionListener(this);
        try { afficher(dao.trouverTous()); }
        catch (SQLException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
        setVisible(true);
    }

    private Enseignant saisirEnseignant() {
        String mat = txtMatricule.getText().trim();
        String nom = txtNom.getText().trim();
        String dept = txtDepartement.getText().trim();
        String email = txtEmail.getText().trim();
        if (mat.isEmpty() || nom.isEmpty() || dept.isEmpty() || email.isEmpty())
            throw new IllegalArgumentException("Veuillez remplir tous les champs.");
        if (!email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new IllegalArgumentException("Email invalide.");
        return new Enseignant(mat, nom, dept, email);
    }

    private void afficher(List<Enseignant> liste) {
        modele.setRowCount(0);
        for (Enseignant en : liste)
            modele.addRow(new Object[]{en.getMatricule(), en.getNom(), en.getDepartement(), en.getEmail()});
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnAjouter) {
                if (dao.ajouter(saisirEnseignant())) JOptionPane.showMessageDialog(this, "Enseignant ajouté !");
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnModifier) {
                if (dao.modifier(saisirEnseignant())) JOptionPane.showMessageDialog(this, "Enseignant modifié !");
                else JOptionPane.showMessageDialog(this, "Matricule introuvable ou aucune modification.");
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnSupprimer) {
                String mat = txtMatricule.getText().trim();
                if (mat.isEmpty()) throw new IllegalArgumentException("Saisissez le matricule.");
                int choix = JOptionPane.showConfirmDialog(this, "Supprimer cet enseignant ?", "Confirmation", JOptionPane.YES_NO_OPTION);
                if (choix == JOptionPane.YES_OPTION) {
                    if (dao.supprimer(mat)) JOptionPane.showMessageDialog(this, "Enseignant supprimé !");
                    else JOptionPane.showMessageDialog(this, "Enseignant introuvable.");
                    afficher(dao.trouverTous());
                }
            } else if (e.getSource() == btnRechercher)
                afficher(dao.rechercher(txtRechercheNom.getText().trim(), txtRechercheDept.getText().trim()));
            else if (e.getSource() == btnAfficher) afficher(dao.trouverTous());
            else if (e.getSource() == btnEffacer) {
                txtMatricule.setText(""); txtNom.setText(""); txtDepartement.setText(""); txtEmail.setText("");
            }
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }
}
