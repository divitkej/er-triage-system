# Hospital Emergency Room Triage System

A Java OOP mini project. A receptionist enters a patient's symptoms and vitals; the system calculates a severity score, places the patient in a priority queue (most critical first, then earliest arrival), assigns an available doctor with the right specialty, and tracks treatment, discharge and an end-of-day report.

## OOP concepts shown
Encapsulation, inheritance, polymorphism, abstraction, interfaces, the Strategy pattern (`TriageStrategy`), enums with behaviour, `Comparable` + `PriorityQueue`, custom exceptions, and composition.

## Project layout
```
code/
  Main.java, GuiMain.java   entry points (console / Swing GUI)
  person/     Person (abstract)
  patient/    Patient, Vitals, Symptom, PatientStatus
  doctor/     Doctor (abstract) + Cardiologist, Orthopedist, Neurologist, GeneralPhysician, Specialty
  triage/     TriageStrategy, VitalsAndSymptomsTriage, SymptomOnlyTriage, Severity
  hospital/   EmergencyRoom, DemoData, PatientFileManager
  exception/  InvalidVitalsException, PatientNotFoundException, NoDoctorAvailableException
  ui/         ConsoleMenu, HospitalGui + renderers
```

## Build and run (Java 17+, no external libraries)
```
cd code
javac -d ../out $(find . -name "*.java")      # Linux/macOS
java -cp ../out Main                          # console version
java -cp ../out GuiMain                       # GUI version
```
On Windows PowerShell:
```
cd code
javac -d ..\out (Get-ChildItem -Recurse -Filter *.java).FullName
java -cp ..\out Main
```

See `DEMO_SCRIPT.md` for the live demo walkthrough and `VIVA_NOTES.md` for concept notes.
