import hospital.EmergencyRoom;
import ui.HospitalGui;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class GuiMain {

    public static void main(String[] args) {
        EmergencyRoom er = Main.createEmergencyRoom();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.out.println("Using the default look and feel.");
            }
            HospitalGui gui = new HospitalGui(er);
            gui.setVisible(true);
            gui.focusNameField();
        });
    }
}
