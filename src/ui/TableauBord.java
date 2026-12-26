package ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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

public class TableauBord extends JFrame implements ActionListener {
    private JLabel lblSalles, lblReservations, lblDisponibles;
    private JTextField txtDate, txtDebut, txtFin;
    private JButton btnVerifier;
    private DefaultTableModel modeleSalles, modeleReservations;
    private StatistiqueDAO dao = new StatistiqueDAO();

    public TableauBord() {
        setTitle("Tableau de bord");
        setSize(800, 540);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        JPanel haut = new JPanel(new GridLayout(2, 1));
        JPanel compteurs = new JPanel(new FlowLayout());
        lblSalles = new JLabel("Salles : 0");
        lblReservations = new JLabel("Réservations du jour : 0");
        lblDisponibles = new JLabel("Salles disponibles : 0");
        compteurs.add(lblSalles); compteurs.add(lblReservations); compteurs.add(lblDisponibles);
        haut.add(compteurs);

        JPanel recherche = new JPanel(new FlowLayout());
        txtDate = new JTextField(LocalDate.now().toString(), 10);
        txtDebut = new JTextField("09:00", 5);
        txtFin = new JTextField("10:00", 5);
        btnVerifier = new JButton("Vérifier disponibilité");
        recherche.add(new JLabel("Date :")); recherche.add(txtDate);
        recherche.add(new JLabel("Début :")); recherche.add(txtDebut);
        recherche.add(new JLabel("Fin :")); recherche.add(txtFin);
        recherche.add(btnVerifier);
        haut.add(recherche); add(haut, BorderLayout.NORTH);

        JPanel listes = new JPanel(new GridLayout(2, 1, 5, 5));
        JPanel pSalles = new JPanel(new BorderLayout());
        pSalles.add(new JLabel("Salles disponibles"), BorderLayout.NORTH);
        modeleSalles = new DefaultTableModel(new String[]{"Code", "Bâtiment", "Capacité", "Type"}, 0);
        JTable tSalles = new JTable(modeleSalles);
        tSalles.setDefaultEditor(Object.class, null);
        pSalles.add(new JScrollPane(tSalles), BorderLayout.CENTER);
        listes.add(pSalles);

        JPanel pRes = new JPanel(new BorderLayout());
        pRes.add(new JLabel("Prochaines réservations"), BorderLayout.NORTH);
        modeleReservations = new DefaultTableModel(new String[]{"Date", "Début", "Fin", "Salle", "Enseignant"}, 0);
        JTable tRes = new JTable(modeleReservations);
        tRes.setDefaultEditor(Object.class, null);
        pRes.add(new JScrollPane(tRes), BorderLayout.CENTER);
        listes.add(pRes);
        add(listes, BorderLayout.CENTER);

        btnVerifier.addActionListener(this);
        actualiser();
        setVisible(true);
    }

    private void actualiser() {
        try {
            Date date = Date.valueOf(LocalDate.parse(txtDate.getText().trim()));
            if (!txtDebut.getText().matches("[0-9]{2}:[0-9]{2}") ||
                !txtFin.getText().matches("[0-9]{2}:[0-9]{2}"))
                throw new IllegalArgumentException("Heures au format HH:MM.");
            Time debut = Time.valueOf(LocalTime.parse(txtDebut.getText()));
            Time fin = Time.valueOf(LocalTime.parse(txtFin.getText()));
            if (!fin.after(debut)) throw new IllegalArgumentException("L'heure de fin doit être après le début.");

            List<Salle> salles = dao.sallesDisponibles(date, debut, fin);
            lblSalles.setText("Salles : " + dao.nombreSalles());
            lblReservations.setText("Réservations du jour : " + dao.reservationsDuJour());
            lblDisponibles.setText("Salles disponibles : " + salles.size());

            modeleSalles.setRowCount(0);
            for (Salle s : salles)
                modeleSalles.addRow(new Object[]{s.getCode(), s.getBatiment().getNom(), s.getCapacite(), s.getType().getNom()});

            modeleReservations.setRowCount(0);
            for (Reservation r : new ReservationDAO().prochaines())
                modeleReservations.addRow(new Object[]{r.getDate(), r.getHeureDebut(), r.getHeureFin(),
                        r.getSalle().getCode(), r.getEnseignant().getNom()});
        } catch (SQLException | RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage());
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnVerifier) actualiser();
    }
}
