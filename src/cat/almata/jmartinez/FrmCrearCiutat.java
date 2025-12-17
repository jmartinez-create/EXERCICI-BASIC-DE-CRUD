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

public class FrmCrearCiutat extends JDialog {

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
	private final Runnable onCiutatCreat;

	public FrmCrearCiutat(Frame parent, Runnable onCiutatCreat) {
		super(parent, true);
		this.onCiutatCreat = onCiutatCreat;
		setTitle("Crear Ciutat");
		setBounds(100, 100, 450, 250);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

		getContentPane().setLayout(new BorderLayout());
		initialize();
	}

	private void initialize() {
		GridBagConstraints gbc;

		JPanel panel = new JPanel();
		panel.setBorder(new LineBorder(new Color(51, 153, 0), 2));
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
		getContentPane().add(buttonPane, BorderLayout.SOUTH);
		buttonPane.setLayout(new FlowLayout(FlowLayout.RIGHT, 5, 5));

		btnDesar = new JButton("Desar");
		btnDesar.setForeground(new Color(255, 255, 255));
		btnDesar.setBackground(new Color(51, 153, 0));
		btnDesar.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				onDesar();
			}
		});
		buttonPane.add(btnDesar);

		btnCancel = new JButton("Cancel·lar");
		btnCancel.setBackground(new Color(255, 51, 0));
		btnCancel.setForeground(new Color(255, 255, 255));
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

		txtNom = new JTextField();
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

		txtPoblacio = new JTextField();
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
			for (Pais p : paisos) {
				cmbPais.addItem(p);
			}
			paisosCarregats = true;
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error al carregar països.");
		}
	}

	private void carregarDistrictes(String codiPais) {
		try {
			List<String> districtes = paisDao.obtenirDistrictes(codiPais);
			for (String d : districtes) {
				cmbDistricte.addItem(d);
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

			Ciutat ciutat = new Ciutat(0, nom, districte, poblacio, pais.getCodi());
			ciutatDao.crear(ciutat);
			JOptionPane.showMessageDialog(this, "Ciutat creada correctament.");
			if (onCiutatCreat != null)
				onCiutatCreat.run();
			dispose();

		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "La població ha de ser un número enter.");
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
		}
	}
}