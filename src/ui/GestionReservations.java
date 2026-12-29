package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.Date;
import java.sql.Time;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import model.*;
import dao.*;

public class GestionReservations extends JFrame implements ActionListener {
    private JTextField txtId, txtDate, txtDebut, txtFin;
    private JComboBox<Salle> cmbSalle;
    private JComboBox<Enseignant> cmbEnseignant;
    private JButton btnAjouter, btnModifier, btnAnnuler, btnAfficher, btnEffacer;
    private DefaultTableModel modele;
    private ReservationDAO dao = new ReservationDAO();
    private final Runnable onReservationChange;

    public GestionReservations() {
        this(() -> {});
    }

    public GestionReservations(Runnable onReservationChange) {
        this.onReservationChange = onReservationChange;
        setTitle("Gestion des réservations");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        JPanel formulaire = new JPanel(new GridLayout(6, 2, 5, 5));
        txtId = new JTextField();
        cmbSalle = new JComboBox<>();
        cmbEnseignant = new JComboBox<>();
        txtDate = new JTextField(LocalDate.now().toString());
        txtDebut = new JTextField("09:00");
        txtFin = new JTextField("11:00");

        formulaire.add(new JLabel("N° (uniquement pour modifier/annuler) :")); formulaire.add(txtId);
        formulaire.add(new JLabel("Salle :")); formulaire.add(cmbSalle);
        formulaire.add(new JLabel("Enseignant :")); formulaire.add(cmbEnseignant);
        formulaire.add(new JLabel("Date (AAAA-MM-JJ) :")); formulaire.add(txtDate);
        formulaire.add(new JLabel("Heure de début (HH:MM) :")); formulaire.add(txtDebut);
        formulaire.add(new JLabel("Heure de fin (HH:MM) :")); formulaire.add(txtFin);
        add(formulaire, BorderLayout.NORTH);

        modele = new DefaultTableModel(new String[]{"N°", "Date", "Début", "Fin", "Salle", "Enseignant"}, 0);
        JTable tableau = new JTable(modele);
        tableau.setDefaultEditor(Object.class, null);
        tableau.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableau.getSelectedRow() != -1) {
                int ligne = tableau.convertRowIndexToModel(tableau.getSelectedRow());
                txtId.setText(modele.getValueAt(ligne, 0).toString());
                txtDate.setText(modele.getValueAt(ligne, 1).toString());
                txtDebut.setText(modele.getValueAt(ligne, 2).toString().substring(0, 5));
                txtFin.setText(modele.getValueAt(ligne, 3).toString().substring(0, 5));
                String codeSalle = modele.getValueAt(ligne, 4).toString();
                String nomEnseignant = modele.getValueAt(ligne, 5).toString();
                for (int i = 0; i < cmbSalle.getItemCount(); i++) {
                    if (cmbSalle.getItemAt(i).getCode().equals(codeSalle)) {
                        cmbSalle.setSelectedIndex(i);
                        break;
                    }
                }
                for (int i = 0; i < cmbEnseignant.getItemCount(); i++) {
                    if (cmbEnseignant.getItemAt(i).getNom().equals(nomEnseignant)) {
                        cmbEnseignant.setSelectedIndex(i);
                        break;
                    }
                }
            }
        });
        add(new JScrollPane(tableau), BorderLayout.CENTER);

        JPanel boutons = new JPanel(new FlowLayout());
        btnAjouter = new JButton("Ajouter"); btnModifier = new JButton("Modifier");
        btnAnnuler = new JButton("Annuler réservation"); btnAfficher = new JButton("Afficher tout");
        btnEffacer = new JButton("Effacer");
        boutons.add(btnAjouter); boutons.add(btnModifier); boutons.add(btnAnnuler);
        boutons.add(btnAfficher); boutons.add(btnEffacer);
        add(boutons, BorderLayout.SOUTH);

        Color fond = new Color(249, 246, 252);
        Color lavande = new Color(239, 231, 248);
        Color rose = new Color(250, 229, 235);
        Color menthe = new Color(226, 243, 234);
        Color bleu = new Color(226, 238, 250);
        Color peche = new Color(252, 239, 224);

        getContentPane().setBackground(fond);
        formulaire.setBackground(lavande);
        boutons.setBackground(lavande);
        for (Component composant : formulaire.getComponents()) {
            if (composant instanceof JLabel) {
                composant.setForeground(new Color(75, 65, 88));
            } else if (composant instanceof JTextField || composant instanceof JComboBox<?>) {
                composant.setBackground(Color.WHITE);
            }
        }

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

        styliserBouton(btnAjouter, menthe);
        styliserBouton(btnModifier, bleu);
        styliserBouton(btnAnnuler, rose);
        styliserBouton(btnAfficher, peche);
        styliserBouton(btnEffacer, new Color(239, 234, 244));

        btnAjouter.addActionListener(this); btnModifier.addActionListener(this);
        btnAnnuler.addActionListener(this); btnAfficher.addActionListener(this);
        btnEffacer.addActionListener(this);

        try {
            for (Salle s : new SalleDAO().trouverTous()) cmbSalle.addItem(s);
            for (Enseignant en : new EnseignantDAO().trouverTous()) cmbEnseignant.addItem(en);
            afficher(dao.trouverTous());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
        setVisible(true);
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

    private Reservation saisirReservation(int id) {
        Salle salle = (Salle) cmbSalle.getSelectedItem();
        Enseignant en = (Enseignant) cmbEnseignant.getSelectedItem();
        if (salle == null || en == null) throw new IllegalArgumentException("Choisissez une salle et un enseignant.");

        Date date;
        Time debut, fin;
        try {
            // LocalDate et LocalTime valident le format et les valeurs calendaires.
            date = Date.valueOf(LocalDate.parse(txtDate.getText().trim()));
            if (!txtDebut.getText().matches("[0-9]{2}:[0-9]{2}") ||
                !txtFin.getText().matches("[0-9]{2}:[0-9]{2}"))
                throw new IllegalArgumentException();
            debut = Time.valueOf(LocalTime.parse(txtDebut.getText()));
            fin = Time.valueOf(LocalTime.parse(txtFin.getText()));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Date AAAA-MM-JJ et heures HH:MM obligatoires.");
        }
        if (!fin.after(debut))
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début.");
        return new Reservation(id, salle, en, date, debut, fin);
    }

    private int idReservation() {
        int id = Integer.parseInt(txtId.getText().trim());
        if (id <= 0) throw new IllegalArgumentException("N° de réservation invalide.");
        return id;
    }

    private void afficher(List<Reservation> liste) {
        modele.setRowCount(0);
        for (Reservation r : liste) {
            modele.addRow(new Object[]{r.getId(), r.getDate(), r.getHeureDebut(), r.getHeureFin(),
                    r.getSalle().getCode(), r.getEnseignant().getNom()});
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == btnAjouter) {
                if (dao.ajouter(saisirReservation(0))) {
                    JOptionPane.showMessageDialog(this, "Réservation ajoutée !");
                    onReservationChange.run();
                }
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnModifier) {
                if (dao.modifier(saisirReservation(idReservation()))) {
                    JOptionPane.showMessageDialog(this, "Réservation modifiée !");
                    onReservationChange.run();
                } else {
                    JOptionPane.showMessageDialog(this, "Réservation introuvable ou aucune modification.");
                }
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnAnnuler) {
                int id = idReservation();
                int choix = JOptionPane.showConfirmDialog(this, "Annuler la réservation n°" + id + " ?", "Confirmation", JOptionPane.YES_NO_OPTION);
                if (choix == JOptionPane.YES_OPTION) {
                    if (dao.supprimer(id)) {
                        JOptionPane.showMessageDialog(this, "Réservation annulée !");
                        onReservationChange.run();
                    } else {
                        JOptionPane.showMessageDialog(this, "Réservation introuvable.");
                    }
                    afficher(dao.trouverTous());
                }
            } else if (e.getSource() == btnAfficher) {
                afficher(dao.trouverTous());
            } else if (e.getSource() == btnEffacer) {
                txtId.setText(""); txtDate.setText(LocalDate.now().toString());
                txtDebut.setText("09:00"); txtFin.setText("11:00");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Saisissez un numéro de réservation valide.");
        } catch (IllegalArgumentException | SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }
}
