package cat.almata.jmartinez;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import cat.almata.jmartinez.dades.Ciutat;
import cat.almata.jmartinez.dao.CiutatDAO;
import java.awt.Color;

public class FrmCiutats implements ActionListener {
	private JFrame frame;
	private JTextField txtCerca;
	private JTable tblTaula;
	private CiutatDAO ciutatDao = new CiutatDAO();

	public FrmCiutats() throws Exception {
		frame = new JFrame("Gestió de Ciutats");
		frame.setSize(950, 650);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.getContentPane().setLayout(new BorderLayout());

		JPanel pnlCerca = new JPanel();
		txtCerca = new JTextField(20);
		JButton btnCercar = new JButton("Buscar");
		btnCercar.setForeground(new Color(255, 255, 255));
		btnCercar.setBackground(new Color(51, 51, 204));
		btnCercar.addActionListener(this);
		pnlCerca.add(new JLabel("Buscar per nom:"));
		pnlCerca.add(txtCerca);
		pnlCerca.add(btnCercar);
		frame.getContentPane().add(pnlCerca, BorderLayout.NORTH);

		tblTaula = new JTable();
		frame.getContentPane().add(new JScrollPane(tblTaula), BorderLayout.CENTER);

		JPanel pnlAccions = new JPanel(new FlowLayout());

		JButton btnCrear = new JButton("Crear ciutat");
		btnCrear.setForeground(new Color(255, 255, 255));
		btnCrear.setBackground(new Color(0, 153, 0));

		JButton btnModificar = new JButton("Modificar ciutat");
		btnModificar.setBackground(new Color(255, 255, 0));
		btnModificar.setForeground(new Color(0, 0, 0));
		
		JButton btnEliminar = new JButton("Eliminar ciutat");
		btnEliminar.setForeground(new Color(255, 255, 255));
		btnEliminar.setBackground(new Color(255, 51, 0));

		btnCrear.addActionListener(e -> new FrmCrearCiutat(frame, () -> carregarCiutatsTaula()).setVisible(true));

		btnModificar.addActionListener(e -> {
			String idStr = JOptionPane.showInputDialog(frame, "Introdueix l'ID de la ciutat a modificar:");
			if (idStr != null && !idStr.trim().isEmpty()) {
				try {
					int id = Integer.parseInt(idStr.trim());
					new FrmModificarCiutat(frame, id, () -> carregarCiutatsTaula()).setVisible(true);
				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(frame, "L'ID ha de ser un numero enter.", "Error",
							JOptionPane.ERROR_MESSAGE);
				}
			}
		});

		btnEliminar.addActionListener(this);

		pnlAccions.add(btnCrear);
		pnlAccions.add(btnModificar);
		pnlAccions.add(btnEliminar);
		frame.getContentPane().add(pnlAccions, BorderLayout.SOUTH);

		frame.setLocationRelativeTo(null);
		carregarCiutatsTaula();
		frame.setVisible(true);
	}

	private void carregarCiutatsTaula() {
		try {
			carregarTaula(ciutatDao.llistar());
		} catch (Exception e) {
			e.printStackTrace();
			JOptionPane.showMessageDialog(frame, "Error carregant les ciutats: " + e.getMessage());
		}
	}

	private void carregarTaula(List<Ciutat> ciutats) {
		String[] columnes = { "ID", "Nom", "Districte", "Poblacio", "Pais" };
		Object[][] dades = new Object[ciutats.size()][5];
		for (int i = 0; i < ciutats.size(); i++) {
			Ciutat ciutat = ciutats.get(i);
			dades[i][0] = ciutat.getId();
			dades[i][1] = ciutat.getNom();
			dades[i][2] = ciutat.getDistricte();
			dades[i][3] = ciutat.getPoblacio();
			dades[i][4] = ciutat.getCodiPais();
		}
		tblTaula.setModel(new DefaultTableModel(dades, columnes));
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String accio = e.getActionCommand();
		try {
			if ("Buscar".equals(accio)) {
				String terme = txtCerca.getText().trim();
				List<Ciutat> resultat = terme.isEmpty() ? ciutatDao.llistar() : ciutatDao.buscar(terme);
				carregarTaula(resultat);
			} else if ("Eliminar ciutat".equals(((JButton) e.getSource()).getText())) {
				String msgID = JOptionPane.showInputDialog(frame, "Introdueix l'ID de la ciutat a eliminar:");
				if (msgID == null || msgID.trim().isEmpty())
					return;
				int id = Integer.parseInt(msgID.trim());
				int confirmacio = JOptionPane.showConfirmDialog(frame, "Segur que vols eliminar la ciutat amb ID " + id + "?",
						"Confirmar eliminació", JOptionPane.YES_NO_OPTION);
				if (confirmacio == JOptionPane.YES_OPTION) {
					ciutatDao.eliminar(id);
					carregarCiutatsTaula();
					JOptionPane.showMessageDialog(frame, "Ciutat eliminada correctament.");
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
			JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				new FrmCiutats();
			} catch (Exception e) {
				e.printStackTrace();
				JOptionPane.showMessageDialog(null, "Error en iniciar: " + e.getMessage());
			}
		});
	}
}