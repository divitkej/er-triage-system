# Viva Notes: Hospital ER Triage System

Java 17+ (tested on Java 21). Two front ends: a Swing window (GUI) and a console menu. No external libraries, no build tool.
Code submission: 4 Dec. Live demo + viva: 7 Dec.

## Who wrote what
- All code in `src/` was written by Claude (AI assistant) at my request.

## How to run (from the project folder, not from src)
```
javac -d out -sourcepath src src/Main.java src/GuiMain.java
java -cp out GuiMain      (window version)
java -cp out Main         (console version)
```
- `javac` compiles `.java` source into `.class` bytecode. `-d out` puts all `.class` files into an `out` folder, so the source folders stay clean. `-sourcepath src` tells javac where the packages live, so starting from `Main` and `GuiMain` it finds and compiles every other class they use.
- `java -cp out GuiMain` starts the JVM with `out` as the **classpath** (where to look for classes) and runs `GuiMain.main()`.
- Both versions use the same `EmergencyRoom` and domain classes. Only the user interface is different.

## Folder (package) structure
```
src/
  Main.java, GuiMain.java   entry points
  person/     Person
  patient/    Patient, Vitals, Symptom, PatientStatus
  doctor/     Doctor, Cardiologist, Orthopedist, Neurologist, GeneralPhysician, Specialty
  triage/     TriageStrategy, VitalsAndSymptomsTriage, SymptomOnlyTriage, Severity
  exception/  InvalidVitalsException, PatientNotFoundException, NoDoctorAvailableException
  hospital/   EmergencyRoom, DemoData, PatientFileManager
  ui/         ConsoleMenu, HospitalGui, StatCard, SeverityCellRenderer, DoctorStatusRenderer
```
**Q&A**
- *What is a package?* A folder of related classes with its own namespace. The first line of each file says which package it belongs to, e.g. `package patient;`, and that must match the folder name.
- *Why use packages?* They group related classes (all doctors together, all UI together) so the project is easier to navigate, and they avoid name clashes (two packages can each have a class with the same name).
- *What does `import doctor.Doctor;` do?* It lets a class in another package use `Doctor` by its short name. Without it you'd have to write `doctor.Doctor` everywhere. Classes in the **same** package don't need imports.
- *Why are almost all methods `public` now?* Classes in different packages can only use each other's `public` members. With no modifier ("default" or package-private), a member is visible only inside its own package. `private` stays private either way.
- *Why are Main and GuiMain not in a package?* They're just the entry points. Keeping them at the top means you run `java -cp out GuiMain` without typing a package name. Classes in the default (no) package **can't be imported** by packaged classes, so the dependency only goes one way: Main → packages, never back.
- *Why must the folder match the `package` line?* `java` looks for `patient.Patient` at `patient/Patient.class` under the classpath. That's why you run from the project folder with `-cp out`, not from inside a subfolder.
- *The four access levels?* `private` = this class only. No keyword (package-private) = the same package. `protected` = the same package + subclasses. `public` = everyone. My classes are `public` so other packages can use them, and my fields are `private`.
- *Don't public methods like `setTriageResult()` or `discharge()` break encapsulation?* They must be public because `EmergencyRoom` (package `hospital`) calls them on objects from other packages, and Java has no "friend" access. The **fields** are still private, and `Vitals`/`Person` still validate everything, so nobody can create invalid data.
- *`import patient.*` vs `import patient.Patient`?* The wildcard imports every public class of that package. Speed is the same. I import one by one because `java.awt.List` and `java.util.List` both exist, and wildcards for both would make `List` ambiguous.
- *`patient` imports `doctor` and `doctor` imports `patient`. Is that a problem?* No. Java allows circular references: a Patient HAS-A Doctor and a Doctor HAS-A current Patient, and javac compiles them together.
- *Why is there a `HospitalGui$1.class` in `out/ui`?* Each **anonymous class** compiles to its own file, named `Outer$1`, `Outer$2` and so on. Lambdas don't create these files.

---

## The problem and the solution (say this first, 30 seconds)
Many hospital queues are first-come-first-served, so a heart-attack patient can wait behind a minor cut. Manual triage under pressure is slow and error-prone.
My system: the receptionist enters symptoms + vitals, the system **calculates a severity score**, puts the patient in a **priority queue** (most critical first, then earliest arrival), **assigns an available doctor with the right specialty**, tracks treatment and discharge, and prints an **end-of-day report**.

## Class overview (28 files)
```
Person (abstract)                      enums: Symptom, Specialty, Severity, PatientStatus
 ├── Patient  implements Comparable<Patient>   (HAS-A Vitals, list of Symptoms, Doctor)
 └── Doctor (abstract)
      ├── Cardiologist
      ├── Orthopedist
      ├── Neurologist
      └── GeneralPhysician

TriageStrategy (interface)             exceptions (extend Exception):
 ├── VitalsAndSymptomsTriage            InvalidVitalsException
 └── SymptomOnlyTriage                  PatientNotFoundException
                                        NoDoctorAvailableException
Vitals
EmergencyRoom  (PriorityQueue<Patient>, List<Doctor>, List<Patient>, TriageStrategy)
DemoData, PatientFileManager, ConsoleMenu, Main          (console UI)
HospitalGui (extends JFrame), StatCard (extends JPanel),
SeverityCellRenderer + DoctorStatusRenderer (extend DefaultTableCellRenderer), GuiMain   (Swing window UI)
```

## OOP concept → where to point (the most important table)
| Concept | Where |
|---|---|
| Encapsulation | `private` fields + getters everywhere; `Vitals` has no setters; `Patient.getSymptoms()` returns a copy |
| Validation | `Vitals` constructor (5 range checks), `Person` constructor (name, age) |
| Inheritance | `Patient extends Person`, `Doctor extends Person`, `Cardiologist extends Doctor` ... |
| Abstraction | `abstract class Person` (`getRole()`), `abstract class Doctor` (`getTreatmentMessage()`, `getAverageTreatmentMinutes()`) |
| Method overriding | each doctor subclass overrides `getRole()`, `getTreatmentMessage()`, `getAverageTreatmentMinutes()`; `GeneralPhysician` overrides `canTreat()` |
| Polymorphism | `EmergencyRoom` stores a `List<Doctor>` and calls `doctor.getTreatmentMessage(...)`. Java runs the right subclass version at runtime |
| Interface | `TriageStrategy` with `calculateScore(Patient)` and `getName()` |
| Strategy pattern | `EmergencyRoom` holds a `TriageStrategy`; the GUI dropdown (or console option 8) swaps it at runtime |
| Enums with behaviour | `Symptom` (weight + specialty), `Severity.fromScore()`, label fields |
| Comparable + PriorityQueue | `Patient.compareTo()`, `EmergencyRoom.waitingQueue` |
| Custom exceptions | 3 exception classes; thrown in `Vitals`, `EmergencyRoom`; caught in `HospitalGui` (error popups) and `ConsoleMenu` |
| Constants (`static final`) | `Vitals.MIN_OXYGEN`, `MAX_OXYGEN`... used by the validation **and** by the GUI's range hints |
| Composition (HAS-A) | `Patient` has `Vitals`; `EmergencyRoom` has a queue, doctors, a strategy |
| File I/O (bonus) | `PatientFileManager.save()` / `load()` with try-with-resources |
| Inheritance from library classes (GUI) | `HospitalGui extends JFrame`; `SeverityCellRenderer extends DefaultTableCellRenderer` |
| Inheritance from library classes (GUI) | `StatCard extends JPanel`; `DoctorStatusRenderer extends DefaultTableCellRenderer` |
| Overriding a library method (GUI) | `getTableCellRendererComponent()` in both renderers; anonymous classes overriding `isCellEditable()` and `mouseClicked()` and implementing `DocumentListener` |
| Separation of concerns | Same `EmergencyRoom` used by `ConsoleMenu` **and** `HospitalGui`, with zero changes to the logic |

---

## M1: Person, Patient, Vitals (encapsulation)
- `Person` (abstract): `id`, `name`, `age`, abstract `getRole()`. Rejects a blank name and an age outside 0-120.
- `Vitals`: heartRate, oxygenLevel, systolicBP, temperature, painLevel. All `private final`, no setters. Throws `InvalidVitalsException` for impossible values.
- `Patient extends Person`: id = `"P" + arrivalOrder` (P1, P2...). Has Vitals, symptoms, score, severity, status, assigned doctor.

**Valid ranges:** HR 20-250, O2 50-100%, BP 50-250, Temp 30.0-45.0 C, Pain 0-10. They're stored once, as `public static final` constants in `Vitals` (e.g. `Vitals.MAX_OXYGEN = 100`). The validation and the GUI's grey range hints both read the same constants, so they can never disagree.

- *Why constants instead of writing 100 in the `if`?* One place to change, a readable name instead of a "magic number", and the GUI can show the same limits. `static` = one copy shared by the class, `final` = can't be changed.
- *What about typing "NaN" as the temperature?* `Double.parseDouble("NaN")` is legal Java, and NaN fails every `<` / `>` comparison, so it would slip through. `Vitals` checks `Double.isNaN(temperature)` explicitly to reject it.

**Q&A**
- *What is encapsulation?* Hiding data inside a class (`private`) and allowing access only through methods (getters). The class protects its own data, so a bad object can't exist. Example: `Vitals`.
- *Why no setters in Vitals?* A reading is a snapshot of one moment. If the patient is re-measured, that's a new Vitals object. `final` fields = immutable.
- *Why validate in the constructor?* Then an invalid Vitals object can never exist. Oxygen 150% would give a wrong score and a wrong place in the queue, which is dangerous in a real ER.
- *Why is Person abstract?* Nobody is "just a Person" in the hospital. Writing `new Person(...)` is a compile error. `getRole()` is abstract, so every child must provide it.
- *What does `super(...)` do?* It calls the parent constructor to set up the parent's fields. It must be the first line, because the parent part is built first.
- *Why does Patient use `getName()` instead of `name`?* `name` is private to Person, so even a subclass must use the getter.
- *Inheritance vs composition?* IS-A vs HAS-A. A Patient *is a* Person; a Patient *has* Vitals.
- *Why does `getSymptoms()` return `new ArrayList<>(symptoms)`?* So outside code gets a copy and can't add or remove symptoms from the patient's real list (encapsulation).

## M2: Enums
- `Specialty`: CARDIOLOGY, ORTHOPEDICS, NEUROLOGY, GENERAL (+ display name).
- `Symptom`: each has a **label, weight, and the Specialty it needs**:

| Symptom | Weight | Specialty |
|---|---|---|
| Chest pain | 40 | Cardiology |
| Breathing difficulty | 35 | General |
| Head injury | 35 | Neurology |
| Seizure | 35 | Neurology |
| Fracture | 20 | Orthopedics |
| High fever | 15 | General |
| Sprain | 8 | Orthopedics |
| Minor cut | 5 | General |

- `Severity`: CRITICAL (score ≥ 70), URGENT (≥ 45), MODERATE (≥ 25), MINOR (≥ 0). Each has a label. `fromScore(int)` converts a score into a Severity.
- `PatientStatus`: WAITING → IN_TREATMENT → DISCHARGED.

**Q&A**
- *Why enums instead of Strings?* Only fixed, valid values are possible. A typo like `"CHEST_PIAN"` is a compile error instead of a hidden bug. They're also type-safe: a method that takes a `Severity` can't receive a `Symptom`.
- *What does "enum with behaviour" mean?* Enums in Java are classes. They can have fields, constructors and methods, e.g. `Symptom.getWeight()` and `Severity.fromScore()`.
- *How does `Severity.fromScore()` work?* It loops through `values()` in declaration order (CRITICAL first) and returns the first one whose `minScore` the score reaches.
- *Why is the enum constructor not public?* Enum constructors are always private. Java creates the fixed objects itself, and no one can create new ones.
- *How does a patient's required specialty get decided?* `Patient.getRequiredSpecialty()` takes the specialty of the patient's highest-weight symptom.

## M3: Doctor hierarchy (inheritance, overriding, polymorphism)
- `Doctor` (abstract) extends Person: `specialty`, `currentPatient`, `patientsTreated`. `isAvailable()` returns true if `currentPatient == null`.
- Abstract methods: `getTreatmentMessage(Patient)`, `getAverageTreatmentMinutes()`. `getRole()` is still abstract (inherited from Person).
- 4 subclasses override them: Cardiologist (ECG, 45 min), Orthopedist (X-ray + splint, 40), Neurologist (CT scan, 50), GeneralPhysician (examine, 20).
- `GeneralPhysician` overrides `canTreat()` to return `true`, so a GP can act as a fallback for any specialty.

**Q&A**
- *What is polymorphism here?* `EmergencyRoom` has a `List<Doctor>`. When it calls `doctor.getTreatmentMessage(p)`, Java decides at **runtime** which version to run (Cardiologist's or Orthopedist's...) based on the actual object. One call, many forms.
- *Overloading vs overriding?* Overriding = a subclass replaces a parent method with the same signature (runtime polymorphism). Overloading = same method name, different parameters, in one class (compile-time).
- *Abstract class vs interface?* An abstract class can have fields, constructors and normal methods (Doctor has `specialty` and `isAvailable()`). An interface is a pure contract (`TriageStrategy`). A class extends one class but can implement many interfaces.
- *Why is Doctor abstract?* A "generic doctor" with no specialty doesn't exist. Each real doctor must say how they treat a patient.
- *Is a doctor's availability stored as a boolean?* No. It's derived: available = not treating anyone (`currentPatient == null`). So it can never get out of sync.

## M4: TriageStrategy (interface + Strategy pattern)
- `TriageStrategy` interface: `int calculateScore(Patient)`, `String getName()`.
- `VitalsAndSymptomsTriage` (default): sum of symptom weights **plus** vitals points:

| Vital | Points |
|---|---|
| Oxygen < 90% | +30 (< 94% → +15) |
| Heart rate > 120 or < 50 | +20 (> 100 → +10) |
| Systolic BP < 90 | +25 (> 180 → +15) |
| Temperature ≥ 39.5 or < 35.0 | +10 |
| Pain ≥ 8 | +10 (≥ 5 → +5) |

- `SymptomOnlyTriage`: only the symptom weights.
- Demo patient: chest pain 40 + O2 85 (+30) + HR 130 (+20) + pain 8 (+10) = **100 → CRITICAL**. With symptoms only it would be 40 → MODERATE, which shows why vitals matter.

**Q&A**
- *What is the Strategy pattern?* You put an algorithm behind an interface so it can be swapped without changing the class that uses it. `EmergencyRoom` only knows "some TriageStrategy". It doesn't care which one.
- *Why is that useful here?* Hospitals use different triage protocols. To add a new one, you write one new class that implements `TriageStrategy`. `EmergencyRoom` doesn't change (open/closed principle).
- *How do you switch strategies?* In the GUI, the "Triage strategy" dropdown (top right). In the console, menu option 8. Both call `er.setTriageStrategy(new SymptomOnlyTriage())`. New admissions, and the live preview, use the new strategy at once.
- *Why is `calculateScore` in an interface and not in Patient?* Scoring is a separate responsibility that changes independently. Patient stores data; the strategy decides the rules.

## M5: EmergencyRoom (Comparable, PriorityQueue, composition)
- Fields: `PriorityQueue<Patient> waitingQueue`, `List<Doctor> doctors`, `List<Patient> allPatients`, `TriageStrategy triageStrategy`, `nextArrivalNumber`.
- `admitPatient()`: creates Patient → scores it with the strategy → `Severity.fromScore()` → adds it to the queue.
- `assignNextPatient()`: `peek()` the top patient, then find a doctor. First choice is an available doctor with the exact specialty. Fallback is an available doctor whose `canTreat()` is true (a GP). Only on success does it `poll()` the patient. With no doctor, it throws `NoDoctorAvailableException` and the patient stays at the top.
- `dischargePatient(id)`: finds the patient, checks they're IN_TREATMENT, frees the doctor, marks them DISCHARGED.
- `Patient.compareTo()`: compares by severity first (CRITICAL before URGENT...), then by arrival order (earlier first).

**Q&A**
- *How does PriorityQueue know the order?* Patient implements `Comparable<Patient>`. PriorityQueue calls `compareTo()`. A negative result means "this comes first".
- *Why is P4 Meera (score 8) listed below P1 Arjun (score 5)?* Both are MINOR. Within the same severity category it's **first come, first served**: Arjun arrived first. Ordering is by category, then arrival time, which is fairer than tiny score differences.
- *Why does `getWaitingQueueInOrder()` copy and poll the queue?* Looping over a PriorityQueue directly does **not** give sorted order. Only `poll()` gives the next-highest item. So we copy the queue (to avoid emptying the real one) and poll the copy.
- *peek vs poll?* `peek()` looks at the top without removing it. `poll()` removes it. We peek first, so if no doctor is free the patient isn't lost from the queue.
- *Where is composition?* EmergencyRoom HAS a queue, a list of doctors and a strategy. Patient HAS Vitals. Doctor HAS a current Patient.
- *Time complexity?* PriorityQueue add/poll is O(log n), and peek is O(1).

## M6: Custom exceptions + try/catch
- `InvalidVitalsException`: thrown by the `Vitals` constructor. Caught in `HospitalGui.admitPatient()` (error popup) and `ConsoleMenu.admitPatient()`, both of which say "Patient was NOT admitted". The GUI's live preview also catches it and shows the message in red **while you type**.
- `PatientNotFoundException`: thrown by `EmergencyRoom.findPatient()`. Caught when discharging and when searching a patient ID (GUI "All patients" tab).
- `NoDoctorAvailableException`: thrown by `EmergencyRoom.assignNextPatient()`. Caught in `assignNextPatient()` of both UIs.
- Built-in ones used too: `IllegalArgumentException` (bad name/age), `IllegalStateException` (discharging a waiting patient), `NumberFormatException` (typing letters where a number is needed).

**Q&A**
- *Why custom exceptions?* The name explains the problem (`PatientNotFoundException` is clearer than a generic error), and the menu can react differently to each kind.
- *Checked vs unchecked?* Mine extend `Exception`, so they're **checked**: the compiler forces the caller to catch them or declare `throws`. So we can't forget to handle a missing patient. `IllegalArgumentException` extends `RuntimeException`, so it's unchecked.
- *throw vs throws?* `throw` actually raises an exception (`throw new InvalidVitalsException(...)`). `throws` in a method header warns callers that the method can raise one.
- *Why throw in EmergencyRoom but catch in the UI?* The logic layer detects the problem. The UI layer decides how to show it: a popup in the GUI, a printed line in the console. Same exception, two presentations, and the program never crashes.
- *What does `super(message)` do in the exception?* It passes the message to `Exception`, so `e.getMessage()` returns it.

## M7: Console menu
- `ConsoleMenu` has a `Scanner` and a `while (running)` loop with a `switch` for options 0-10.
- `readInt()`/`readDouble()` loop until the user types a valid number, using try/catch on `NumberFormatException`.
- Symptoms are picked by number, e.g. `1,6`.
- `Main` creates the EmergencyRoom with the default strategy, adds 5 doctors, and starts the menu.

**Q&A**
- *Why keep the menu separate from EmergencyRoom?* Separation of concerns. EmergencyRoom holds the hospital logic, and ConsoleMenu handles input/output. You could replace the console with a GUI without changing EmergencyRoom.
- *Why `scanner.nextLine()` + `parseInt` instead of `nextInt()`?* `nextInt()` leaves the newline behind, which breaks the next `nextLine()`. Reading full lines avoids that, and bad input is easy to catch.

## M8: Demo data + end-of-day report
- `DemoData.loadPatients()` admits 5 minor/moderate patients (Arjun, Priya, Karan, Meera, Sneha). It's a `static` method because it doesn't need an object.
- `EmergencyRoom.printEndOfDayReport()`: strategy in use, totals by status, count by severity, each doctor's workload, discharged patients and who treated them, and who is still waiting.

**Q&A**
- *What does `static` mean?* It belongs to the class, not to an object. You call it as `DemoData.loadPatients(er)` without `new DemoData()`.
- *How is "count by severity" done?* An outer loop over `Severity.values()` and an inner loop over all patients, counting matches.

## Bonus: Save and load patients (CSV file)
- "Save to file" (GUI) / menu **9** (console) saves every patient to `patients.csv`, created in the folder you run from, i.e. the **project folder**. "Load from file" / menu **10** loads them back after a restart. Saving with 0 patients is refused, so an empty save can't wipe a good file.
- Each line holds: arrival number, name, age, symptoms (enum names joined with `;`), the 5 vitals, score, severity, status, and the doctor's id (`-` if none). The first line is a header, so the file opens nicely in Excel.
- `PatientFileManager.save()`: `BufferedWriter` + `FileWriter`, one line per patient.
- `PatientFileManager.load()`:
  1. Reads all lines.
  2. **Checks and builds every patient first**: numbers parse, enum names exist, vitals are valid (the `Vitals` constructor runs again), and the doctor id exists.
  3. Only if everything is valid does it call `EmergencyRoom.restorePatient()` for each one. A bad file never half-loads.
- `restorePatient()` puts WAITING patients back in the queue, gives IN_TREATMENT patients back to their doctor, and counts DISCHARGED patients in the doctor's "treated" number. It also moves `nextArrivalNumber` forward, so the next new patient gets P7, not P1 again.
- Load only works on a fresh start (no patients yet), so IDs can't clash.
- The score and severity are **saved, not recalculated**. A patient keeps the triage they were given, even if the strategy has changed since.

**Q&A**
- *What is try-with-resources?* `try (BufferedWriter writer = ...) { }`. Java closes the file automatically when the block ends, even if an exception happens. Without it, you'd need a `finally` block to close the file.
- *Why BufferedWriter/BufferedReader?* They collect text in memory and write or read it in big chunks instead of one character at a time, which is faster. `readLine()` and `newLine()` are also convenient.
- *What is IOException?* A checked exception for file problems (file not found, no permission, disk full). The menu catches it and prints a clean message.
- *How do you turn the text "CHEST_PAIN" back into an enum?* `Symptom.valueOf("CHEST_PAIN")`. Saving uses `symptom.name()`. If the text doesn't match any constant, `valueOf` throws `IllegalArgumentException`, which I report as "Line X has invalid data".
- *What if someone edits the file and writes oxygen 150?* Loading creates a new `Vitals`, so the same validation runs and throws `InvalidVitalsException` with the line number. Nothing is loaded.
- *Why `static` methods in PatientFileManager?* It has no data of its own. It's a helper that works on the EmergencyRoom passed in, so there's no need to create an object.
- *What if a name contains a comma?* The comma would break the CSV columns, so `save()` replaces commas in names with semicolons (`;`). That's safe because `;` isn't the column separator.

## GUI (Swing window)
- Run with `java -cp out GuiMain` from the project folder. Swing is part of the JDK, so it needs no external library.
- **`GuiMain`** builds the same EmergencyRoom (`Main.createEmergencyRoom()`), then opens the window with `SwingUtilities.invokeLater(...)` and puts the cursor in the Name field.
- **`HospitalGui extends JFrame`** is the window:
  - **Top:** the title, the triage strategy dropdown, Load demo data, Save to file, Load from file.
  - **Dashboard:** 5 `StatCard`s (Waiting, Critical waiting, In treatment, Discharged, Doctors free) that update after every action.
  - **Left, admit form:** name, age, a checkbox per symptom, the 5 vitals with their allowed range in grey next to each, and the **live triage preview**. It shows "Score 100 → CRITICAL / Needs Cardiology" while you type, or the validation error in red if a value is impossible. Pressing Enter moves to the next field, and Enter in the last field (Pain) admits.
  - **Tab "Emergency room":** the waiting queue (colour-coded by severity, with a score-range legend; the newly admitted patient is highlighted) and the doctors table (green = Available, orange = Busy). Clicking a busy doctor puts their patient's ID in the discharge box, so then just press Enter.
  - **Tab "All patients today (N)":** every patient admitted today, with status and doctor, plus "Find patient by ID". Double-clicking a patient (here or in the queue) opens a details popup with all their data.
  - **Bottom:** "Assign next patient to a doctor", Patient ID + Discharge, End-of-day report, and the activity log.
- **`StatCard extends JPanel`** is a reusable little component: a title plus a big coloured number, with `setValue(int)`.
- **`SeverityCellRenderer`** / **`DoctorStatusRenderer`** (both `extends DefaultTableCellRenderer`) colour the table rows.
- **Live preview:** `EmergencyRoom.createTriagePreview(vitals, symptoms)` builds a temporary Patient, scores it with the **current strategy**, and returns it **without** adding it to the queue. The GUI re-runs it on every keystroke (a `DocumentListener`) and every tick (an `ItemListener`).
- **Errors:** the GUI catches the same custom exceptions as the console and shows them in an error popup (`JOptionPane`). It never crashes.
- **`refresh()`** clears all three tables and the stat cards and refills them from EmergencyRoom after every action, so the screen always matches the data.

**Q&A**
- *Did you have to change your logic classes to add the GUI?* Only to **add** things, never to change how they work: `buildEndOfDayReport()` (returns the report as a String so a window can show it), `createTriagePreview()` (for the live preview), and the range constants in `Vitals`. Scoring, the queue, assigning and discharging are untouched, and the console still works the same. That's the benefit of keeping logic (EmergencyRoom) separate from the user interface (ConsoleMenu / HospitalGui).
- *What is event-driven programming?* The program doesn't run top to bottom like the console menu loop. It waits, and when the user clicks a button, Swing calls the method we attached to that button (an "event listener").
- *What is `e -> admitPatient()`?* A **lambda**: a short way to write "when this button is clicked, run admitPatient()". It replaces a whole anonymous class that implements `ActionListener`. `e` is the click event, which we don't need.
- *What is an anonymous class?* A class with no name, written and created in one place. In `createTableModel()` we make a subclass of `DefaultTableModel` on the spot and override `isCellEditable()` to return false, so users can't type into the tables.
- *What is a cell renderer? Where is the polymorphism?* JTable asks a renderer "how should this cell look?". Our `SeverityCellRenderer` **overrides** `getTableCellRendererComponent()`. JTable only knows it has "a renderer", but at runtime it calls our version. That's polymorphism with a library class.
- *What is the EDT / why `SwingUtilities.invokeLater`?* Swing isn't thread-safe. All screen work must happen on one special thread, the **Event Dispatch Thread**. `invokeLater` says "build the window on that thread".
- *What is `DefaultTableModel`?* It holds the table's rows and columns (the data). The JTable is just the view that draws it. `setRowCount(0)` clears it and `addRow(...)` adds a row.
- *What is a layout manager?* It decides where components go, so we don't use pixel positions. `BorderLayout` gives the north/south/east/west/centre regions of the window, `GridBagLayout` gives the form's label + field grid, and `FlowLayout` places the rows of buttons.
- *Why text fields for vitals instead of sliders/spinners?* So impossible values like 150% can be typed, and you can see that the `Vitals` class itself rejects them. Validation belongs in the model, not only in the UI.
- *How does the live preview work without admitting anyone?* `createTriagePreview()` makes a Patient object with arrival number 0, scores it, and simply never adds it to the queue or the list. The garbage collector throws it away. It uses the same strategy as a real admission, so the preview always matches what Admit will do.
- *What is a `DocumentListener`, and why isn't it a lambda?* It's an interface with **three** methods (insert, remove, change), so a lambda can't be used: lambdas only work for interfaces with exactly one method. I wrote an **anonymous class** implementing all three, and each one calls `updatePreview()`. One listener object is shared by all five vital fields.
- *How does double-click work?* `addDoubleClickDetails()` adds an anonymous subclass of `MouseAdapter` that overrides `mouseClicked()` and checks `e.getClickCount() == 2`. `MouseAdapter` is a class with empty versions of all mouse methods, so I only override the one I need.
- *Is this MVC (Model-View-Controller)?* Roughly. Model = EmergencyRoom and the domain classes. View = the JFrame and JTables. Controller = the listener methods in HospitalGui. `DefaultTableModel` is Swing's own little model for each table, and `refresh()` copies my data into it.
- *Why doesn't the screen update by itself?* There's no observer pattern. I call `refresh()` after every action, which is simple and always correct.
- *Why does every GUI handler catch the checked exceptions itself?* A listener method (`actionPerformed`) has no `throws` clause, so it **can't** pass a checked exception up. Each handler catches it and shows a popup.
- *What does `EXIT_ON_CLOSE` do?* It ends the program when the window closes. The default, `HIDE_ON_CLOSE`, would leave the JVM running invisibly.
- *`extends JFrame` vs having a JFrame field?* Both work. Inheritance (IS-A window) lets me call `setSize()` or `setContentPane()` directly. Composition (`JFrame frame = new JFrame()`) is the HAS-A alternative.
- *Why `severity == Severity.CRITICAL` with `==`?* Each enum constant is a single object, so `==` is correct (and null-safe).
- *Why does `readInt()` catch `NumberFormatException` and throw `IllegalArgumentException`?* To give a friendly message with the field's name ("Age must be a whole number"). `NumberFormatException` is itself a subclass of `IllegalArgumentException`.
- *Why is the strategy dropdown not focusable?* Otherwise it got the keyboard focus at start-up, and typing a name starting with "S" silently selected "Symptoms only". Now the cursor starts in the Name field.
- *Can the console and the GUI run at the same time?* Yes, as two separate programs (two JVMs) with separate data. They only share `patients.csv`.

---

## Quick-fire answers
- **Four pillars of OOP:** encapsulation, inheritance, polymorphism, abstraction (all four are shown above).
- **Why `@Override`?** The compiler checks I'm really overriding a parent method, so a typo becomes a compile error.
- **Why `toString()`?** `System.out.println(patient)` calls it automatically. Without it Java prints something like `Patient@1b6d3586`.
- **What would you add next?** Real timestamps instead of arrival numbers, re-triage when vitals change, a proper database instead of a CSV file, and several reception desks sharing one server.
- **Limitation:** if a patient's vitals change while they're waiting, their priority doesn't update. You'd need to remove them, re-score them and add them back. It's a known simplification.
