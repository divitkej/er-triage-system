import doctor.Cardiologist;
import doctor.GeneralPhysician;
import doctor.Neurologist;
import doctor.Orthopedist;
import hospital.EmergencyRoom;
import triage.VitalsAndSymptomsTriage;
import ui.ConsoleMenu;

public class Main {

    public static void main(String[] args) {
        EmergencyRoom er = createEmergencyRoom();
        ConsoleMenu menu = new ConsoleMenu(er);
        menu.run();
    }

    public static EmergencyRoom createEmergencyRoom() {
        EmergencyRoom er = new EmergencyRoom(new VitalsAndSymptomsTriage());
        er.addDoctor(new Cardiologist("D1", "Dr. Mehta", 52));
        er.addDoctor(new Orthopedist("D2", "Dr. Rao", 45));
        er.addDoctor(new Neurologist("D3", "Dr. Iyer", 50));
        er.addDoctor(new GeneralPhysician("D4", "Dr. Khan", 38));
        er.addDoctor(new GeneralPhysician("D5", "Dr. Das", 41));
        return er;
    }
}
