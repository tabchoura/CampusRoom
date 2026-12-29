package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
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

        Color fond = new Color(249, 246, 252);
        Color lavande = new Color(239, 231, 248);
        getContentPane().setBackground(fond);
        formulaire.setBackground(lavande);
        bas.setBackground(fond);
        boutons.setBackground(lavande);
        recherche.setBackground(new Color(233, 243, 239));
        for (Component composant : formulaire.getComponents()) {
            if (composant instanceof JLabel) {
                composant.setForeground(new Color(75, 65, 88));
            } else if (composant instanceof JTextField) {
                composant.setBackground(Color.WHITE);
            }
        }
        txtRechercheNom.setBackground(Color.WHITE);
        txtRechercheDept.setBackground(Color.WHITE);
        styliserTableau(tableau);
        styliserBouton(btnAjouter, new Color(226, 243, 234));
        styliserBouton(btnModifier, new Color(226, 238, 250));
        styliserBouton(btnSupprimer, new Color(250, 229, 235));
        styliserBouton(btnEffacer, new Color(239, 234, 244));
        styliserBouton(btnRechercher, new Color(224, 241, 236));
        styliserBouton(btnAfficher, new Color(252, 239, 224));

        btnAjouter.addActionListener(this); btnModifier.addActionListener(this);
        btnSupprimer.addActionListener(this); btnEffacer.addActionListener(this);
        btnRechercher.addActionListener(this); btnAfficher.addActionListener(this);
        try { afficher(dao.trouverTous()); }
        catch (SQLException e) { JOptionPane.showMessageDialog(this, e.getMessage()); }
        setVisible(true);
    }

    private void styliserTableau(JTable tableau) {
        tableau.setBackground(Color.WHITE);
        tableau.setGridColor(new Color(226, 220, 234));
        tableau.setSelectionBackground(new Color(220, 232, 247));
        tableau.setSelectionForeground(new Color(55, 58, 75));
        tableau.getTableHeader().setBackground(new Color(225, 215, 239));
        tableau.getTableHeader().setForeground(new Color(65, 55, 78));
        tableau.getTableHeader().setFont(tableau.getTableHeader().getFont().deriveFont(Font.BOLD));
        tableau.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component cellule = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    cellule.setBackground(row % 2 == 0 ? new Color(248, 245, 251) : Color.WHITE);
                    cellule.setForeground(new Color(65, 60, 72));
                }
                return cellule;
            }
        });
    }

    private void styliserBouton(JButton bouton, Color couleur) {
        bouton.setBackground(couleur);
        bouton.setForeground(new Color(65, 58, 73));
        bouton.setFocusPainted(false);
        bouton.setOpaque(true);
        bouton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 214, 228)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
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
