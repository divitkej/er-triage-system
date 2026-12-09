# Live Demo Script (7 Dec)

About 5-6 minutes, using the **window (GUI) version**. A console fallback is at the end.
Every patient gets the next number, so if you follow this order the teacher's patient will be **P6**.

## 0. Before the teacher arrives
Open a terminal in the **project folder** (not in `src`):
```
cd "C:\Users\Administrator\Documents\oops project"
javac -d out -sourcepath src src/Main.java src/GuiMain.java
```
- There should be no errors. Compiled files go into `out\`.
- If a `patients.csv` is left over from a rehearsal (in the project folder), delete it so the demo starts clean.
- Maximise the window once it opens (double-click the title bar).

## 1. Start
Type: **`java -cp out GuiMain`**
Teacher sees: the window with 5 dashboard cards (all 0 except **Doctors free 5**), an empty queue, and 5 doctors in green ("Available").
Say: *"Five doctors are on duty: a cardiologist, an orthopedist, a neurologist and two general physicians."*

## 2. Load the demo data
Click **Load demo data** (top right).
Teacher sees: 5 patients in the queue, **Waiting 5**, and the rows coloured yellow (MODERATE) and green (MINOR).
```
Pos  ID  Name   Severity  Score
1    P2  Priya  MODERATE  35
2    P3  Karan  MODERATE  25
3    P1  Arjun  MINOR     5
4    P4  Meera  MINOR     8
5    P5  Sneha  MINOR     5
```
Say: *"Arjun arrived first (P1) but he's third. MODERATE patients go ahead of MINOR ones, and within the same category it's first come, first served. That's the PriorityQueue using Patient's compareTo()."*

## 3. The teacher admits a critical patient
Let the teacher type into the form on the left (the cursor starts in **Name**; Enter moves to the next box):

| Field | Type |
|---|---|
| Name | **Ravi** |
| Age | **50** |
| Symptoms | tick **Chest pain** |
| Heart rate | **130** |
| Oxygen level | **85** |
| Systolic BP | **140** |
| Temperature | **37.2** |
| Pain level | **8** |

**Point at the "Live triage preview" box before clicking Admit.** It already says **Score 100 → CRITICAL / Immediate - life threatening / Needs Cardiology** on a red background.
Say: *"Chest pain 40, oxygen below 90 adds 30, heart rate above 120 adds 20, pain 8 adds 10. That's 100, which is CRITICAL. The preview uses the same strategy object that Admit will use."*

Click **Admit patient** (or press Enter in the Pain box).
Teacher sees:
- a **"Critical patient"** warning popup. Click OK.
- **P6 Ravi** at **position 1** in red, highlighted.
- **Waiting 6**, **Critical waiting 1**.

## 4. Assign → Cardiologist
Click **Assign next patient to a doctor**.
Teacher sees the popup: *"Assigned P6 Ravi (CRITICAL) to Dr. Mehta [Cardiologist]. Dr. Mehta is running an ECG and stabilising Ravi's heart. Expected treatment time: about 45 minutes."* Click OK.
Dr. Mehta's row turns **orange: Busy, P6 Ravi**. The cards show **In treatment 1**, **Doctors free 4**, **Critical waiting 0**.
Say: *"It matched the specialty of his most serious symptom. That message comes from Cardiologist's overridden method, which is polymorphism."*

## 5. Impossible vitals → custom exception
Type: Name **Test**, Age **30**, tick **High fever**, Heart rate **80**, Oxygen **150**, BP **120**, Temperature **37**, Pain **2**.
**Point at the preview:** it turns red with *"Invalid: Oxygen level must be 50-100%, got 150%"* while you type.
Click **Admit patient**. An error popup says the same thing, plus *"Patient was NOT admitted."* Click OK.
Say: *"The Vitals constructor throws my InvalidVitalsException, and the GUI catches it. There's no crash, and the bad patient never enters the queue."*
Click **Clear form**.

## 6. Discharge a patient who doesn't exist
In **Patient ID** (bottom), type **P99**, then click **Discharge**.
Teacher sees the error popup *"No patient found with ID P99"*. Click OK.
Say: *"That's PatientNotFoundException, thrown by EmergencyRoom and caught by the GUI."*

## 7. Discharge the real patient
Click **Dr. Mehta's row** in the Doctors table. **P6** appears in the Patient ID box. Press **Enter** (or click Discharge).
Teacher sees: Dr. Mehta goes green again, **Discharged 1**, **Doctors free 5**, and the log says *"Discharged P6 Ravi. Dr. Mehta is now available."*

## 8. All patients + details (optional, 30 seconds)
Click the **All patients today (6)** tab. Every patient is listed with status and doctor.
Double-click **P6 Ravi** to open the details popup (vitals, symptoms, score, doctor), then click OK.
You can also type **P99** in "Find patient by ID" and press Enter to show the same clean "not found" error.
Click back to the **Emergency room** tab.

## 9. End-of-day report
Click **End-of-day report**.
Teacher sees: 6 admitted (Waiting 5, In treatment 0, Discharged 1); by severity CRITICAL 1, MODERATE 2, MINOR 3; each doctor's workload (Dr. Mehta treated 1); `P6 Ravi - CRITICAL - treated by Dr. Mehta`; and who is still waiting.

## 10. Close
Close the window with the X. The program ends.

---

## If the teacher asks to "show the Strategy pattern" live
1. Change **Triage strategy** (top right) to **Symptoms only**.
2. In the form, tick **Chest pain** and type HR **130**, O2 **85**, BP **140**, Temp **37.2**, Pain **8**.
3. The preview now says **Score 40 → MODERATE**.
4. Switch back to **Vitals + Symptoms** and the same form immediately shows **100 → CRITICAL**.
5. Say: *"Same patient, different algorithm. EmergencyRoom didn't change at all. I only swapped the TriageStrategy object. It also shows why vitals matter: ignoring them under-triages a heart attack."*
6. Click **Clear form**, and leave the strategy on **Vitals + Symptoms**.

## If the teacher asks about "No doctor available"
After step 7, click **Assign next patient** 4 times: Priya → Dr. Khan, Karan → Dr. Rao, Arjun → Dr. Das. The 4th (Meera needs Orthopedics, Dr. Rao is busy, and both GPs are busy) shows the **NoDoctorAvailableException** popup. Meera stays at the top of the queue.

## Save and load (bonus)
1. Click **Save to file**. The log says "Saved N patients to patients.csv" (the file is in the project folder and opens in Excel).
2. Close the window and start again with `java -cp out GuiMain`.
3. Click **Load from file**. The queue, the busy doctors, the cards and the report all come back.
4. Delete `patients.csv` afterwards so the next rehearsal starts clean.

## If something goes wrong
- Typed letters into a number box? Admit shows "Heart rate must be a whole number". Fix it and click Admit again.
- "Load only works on a fresh start"? You already have patients in this run. Close and restart, then click Load first.
- Need a completely fresh start? Close the window and run `java -cp out GuiMain` again.

---

## Console fallback (if the window won't open)
Same folder, same compile step, then: **`java -cp out Main`**

| Step | Type |
|---|---|
| Load demo data | **7** |
| View queue | **2** |
| Admit critical patient | **1**, then Ravi / 50 / **1** (chest pain) / 130 / 85 / 140 / 37.2 / 8 |
| Assign | **3** → Dr. Mehta [Cardiologist] |
| Impossible vitals | **1**, then Test / 30 / **6** / 80 / **150** / 120 / 37 / 2 → "ERROR - Invalid vitals" |
| Discharge non-existent | **4**, then **P99** → "ERROR - No patient found with ID P99" |
| Discharge real | **4**, then **P6** |
| Report | **6** |
| Change strategy | **8** |
| Save / Load | **9** / **10** |
| Exit | **0** |
