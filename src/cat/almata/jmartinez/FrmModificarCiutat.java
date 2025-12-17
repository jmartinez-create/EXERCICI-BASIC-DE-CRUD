package cat.almata.jmartinez;

import cat.almata.jmartinez.dades.Ciutat;
import cat.almata.jmartinez.dades.Pais;
import cat.almata.jmartinez.dao.CiutatDAO;
import cat.almata.jmartinez.dao.PaisDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.border.LineBorder;

public class FrmModificarCiutat extends JDialog {

	private static final long serialVersionUID = 1L;

	private JTextField txtNom;
	private JTextField txtPoblacio;
	private JComboBox<Pais> cmbPais;
	private JComboBox<String> cmbDistricte;
	private JButton btnDesar;
	private JButton btnCancel;

	private final CiutatDAO ciutatDao = new CiutatDAO();
	private final PaisDAO paisDao = new PaisDAO();
	private boolean paisosCarregats = false;
	private int idCiutat;
	private final Runnable onCiutatModificat;
	private Ciutat ciutatActual;

	public FrmModificarCiutat(Frame parent, int id, Runnable onCiutatModificat) {
		super(parent, true);
		this.idCiutat = id;
		this.onCiutatModificat = onCiutatModificat;
		setTitle("Modificar Ciutat");
		setBounds(100, 100, 450, 250);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

		try {
			ciutatActual = ciutatDao.obtenirPerId(id);
			if (ciutatActual == null) {
				JOptionPane.showMessageDialog(this, "Ciutat no trobada.");
				dispose();
				return;
			}
			initialize();
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error carregant dades: " + ex.getMessage());
			dispose();
		}
	}

	private void initialize() {
		GridBagConstraints gbc;

		JPanel panel = new JPanel();
		panel.setBorder(new LineBorder(new Color(255, 255, 0), 2));
		getContentPane().add(panel, BorderLayout.CENTER);

		GridBagLayout gbl_panel = new GridBagLayout();
		gbl_panel.columnWidths = new int[] { 80, 200, 0 };
		gbl_panel.rowHeights = new int[] { 30, 30, 30, 30, 40, 0 };
		gbl_panel.columnWeights = new double[] { 0.0, 1.0, Double.MIN_VALUE };
		gbl_panel.rowWeights = new double[] { 0.0, 0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE };
		panel.setLayout(gbl_panel);

		JLabel lblNom = new JLabel("Nom:");
		JLabel lblPoblacio = new JLabel("Població:");
		JLabel lblPais = new JLabel("País:");
		JLabel lblDistricte = new JLabel("Districte:");
		JPanel buttonPane = new JPanel();

		btnDesar = new JButton("Desar");
		btnDesar.setBackground(new Color(0, 153, 0));
		btnDesar.setForeground(new Color(255, 255, 255));
		btnDesar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				onDesar();
			}
		});
		buttonPane.add(btnDesar);

		btnCancel = new JButton("Cancel·lar");
		btnCancel.setForeground(new Color(255, 255, 255));
		btnCancel.setBackground(new Color(255, 51, 0));
		btnCancel.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				dispose();
			}
		});
		buttonPane.add(btnCancel);

		gbc = new GridBagConstraints();
		gbc.anchor = GridBagConstraints.EAST;
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.gridx = 0;
		gbc.gridy = 0;
		panel.add(lblNom, gbc);

		txtNom = new JTextField(ciutatActual.getNom());
		gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridx = 1;
		gbc.gridy = 0;
		panel.add(txtNom, gbc);
		txtNom.setColumns(15);

		gbc = new GridBagConstraints();
		gbc.anchor = GridBagConstraints.EAST;
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.gridx = 0;
		gbc.gridy = 1;
		panel.add(lblPoblacio, gbc);

		txtPoblacio = new JTextField(String.valueOf(ciutatActual.getPoblacio()));
		gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridx = 1;
		gbc.gridy = 1;
		panel.add(txtPoblacio, gbc);
		txtPoblacio.setColumns(15);

		gbc = new GridBagConstraints();
		gbc.anchor = GridBagConstraints.EAST;
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.gridx = 0;
		gbc.gridy = 2;
		panel.add(lblPais, gbc);

		cmbPais = new JComboBox<>();
		gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridx = 1;
		gbc.gridy = 2;
		panel.add(cmbPais, gbc);

		gbc = new GridBagConstraints();
		gbc.anchor = GridBagConstraints.EAST;
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.gridx = 0;
		gbc.gridy = 3;
		panel.add(lblDistricte, gbc);

		cmbDistricte = new JComboBox<>();
		cmbDistricte.setEditable(false);
		gbc = new GridBagConstraints();
		gbc.insets = new Insets(5, 5, 5, 5);
		gbc.fill = GridBagConstraints.HORIZONTAL;
		gbc.gridx = 1;
		gbc.gridy = 3;
		panel.add(cmbDistricte, gbc);

		getContentPane().add(buttonPane, BorderLayout.SOUTH);
		buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 5));

		cmbPais.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
			@Override
			public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
				if (!paisosCarregats) {
					carregarPaisos();
				}
			}

			@Override
			public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {
			}

			@Override
			public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {
			}
		});

		cmbPais.addActionListener(e -> {
			cmbDistricte.removeAllItems();
			Object selecionat = cmbPais.getSelectedItem();
			if (selecionat instanceof Pais) {
				carregarDistrictes(((Pais) selecionat).getCodi());
			}
		});
	}

	private void carregarPaisos() {
		try {
			List<Pais> paisos = paisDao.llistar();
			for (Pais pais : paisos) {
				cmbPais.addItem(pais);
				if (pais.getCodi().equals(ciutatActual.getCodiPais())) {
					cmbPais.setSelectedItem(pais);
				}
			}
			paisosCarregats = true;
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error carregant països.");
		}
	}

	private void carregarDistrictes(String codiPais) {
		try {
			List<String> districtes = paisDao.obtenirDistrictes(codiPais);
			for (String districte : districtes) {
				cmbDistricte.addItem(districte);
				if (districte.equals(ciutatActual.getDistricte())) {
					cmbDistricte.setSelectedItem(districte);
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	private void onDesar() {
		try {
			String nom = txtNom.getText().trim();
			if (nom.isEmpty()) {
				JOptionPane.showMessageDialog(this, "El nom no pot estar buit.");
				return;
			}

			int poblacio = Integer.parseInt(txtPoblacio.getText().trim());
			if (poblacio < 0) {
				JOptionPane.showMessageDialog(this, "La població ha de ser positiva.");
				return;
			}

			Pais pais = (Pais) cmbPais.getSelectedItem();
			if (pais == null) {
				JOptionPane.showMessageDialog(this, "Selecciona un país.");
				return;
			}

			String districte = (String) cmbDistricte.getSelectedItem();
			if (districte == null || districte.trim().isEmpty()) {
				JOptionPane.showMessageDialog(this, "Selecciona un districte.");
				return;
			}

			Ciutat ciutat = new Ciutat(idCiutat, nom, districte, poblacio, pais.getCodi());
			ciutatDao.modificar(ciutat);
			JOptionPane.showMessageDialog(this, "Ciutat modificada correctament.");
			if (onCiutatModificat != null)
				onCiutatModificat.run();
			dispose();

		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "La població ha de ser un número enter.");
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
		}
	}
}