//Model/Staff.java
Package rhu.model;

Import java.time.LocalDate;

Public class Staff {

Private final int staffId;

Private String name;

Private String role; // Nurse, Midwife, Front desk
Private String password;


Public Staff(int staffId, String name, String role, String password) {

This.staffId = staffId;

This.name = name;

This.role = role;

This.password = password;

}


Public int getStaffId() { return staffId; }

Public String getName() { return name; }

Public String getRole() { return role; }


Public boolean login(String pwd) { return password.equals(pwd); }


Public Resident registerResident(int id, String name, LocalDate birth,

String address, String tag) {

Return new Resident(id, name, birth, address, tag);

}


Public QueueTicket manageQueue(int ticketId, int queueNo, String service,

Resident r) {

QueueTicket t = new QueueTicket(ticketId, queueNo, service, r);

t.issueTicket();

return t;
}


Public Consultation recordConsultation(int consultId, Resident r, QueueTicket t,

String diagnosis, String notes) {

Consultation c = new Consultation(consultId, LocalDate.now(), this, r, t);

c.recordVisit(diagnosis, notes);

r.addConsultation©;

return c;

}


Public Prescription prescribe(Consultation c, int rxId, Medicine m, int qty,

String instructions) {

Prescription p = new Prescription(rxId, qty, instructions, m);

c.addPrescription(p);

return p;

}

}

//Admin.java
Package rhu.model;

Import java.util.ArrayList;

Import java.util.Collections;

Import java.util.List;

Public class Admin {
Private final int adminId;

Private String name;

Private String email;

Private String password;

Private final List<Staff> staff = new ArrayList<>(); // manages 0..*

Private final List<Pharmacist> pharmacists = new ArrayList<>(); // manages 0..*

Private final List<Report> reports = new ArrayList<>(); // generates 0..*


Public Admin(int adminId, String name, String email, String password) {

This.adminId = adminId;

This.name = name;

This.email = email;

This.password = password;

}

Public int getAdminId() { return adminId; }

Public String getName() { return name; }

Public String getEmail() { return email; }

Public boolean login(String pwd) { return password.equals(pwd); }

Public void manageAccounts(Staff s) { staff.add(s); }

Public void manageAccounts(Pharmacist p) { pharmacists.add(p); }

Public void addReport(Report r) { reports.add®; }


Public List<Staff> getStaff() { return Collections.unmodifiableList(staff); }

Public List<Pharmacist> getPharmacists() { return

Collections.unmodifiableList(pharmacists); }

Public List<Report> viewReports() { return Collections.unmodifiableList(reports); }

}

//Pharmacist.java
Package rhu.model;

Import java.time.LocalDate;

Import java.util.ArrayList;

Import java.util.Collections;

Import java.util.List;


Public class Pharmacist {

Private final int staffId;

Private String name;

Private String role; // Pharmacy / Stock custodian

Private String password;

Private final List<StockTransaction> transactions = new ArrayList<>(); // records

0..*

Private final List<Dispensing> dispensings = new ArrayList<>(); // performs

0..*


Public Pharmacist(int staffId, String name, String role, String password) {

This.staffId = staffId;

This.name = name;

This.role = role;

This.password = password;

}


Public int getStaffId() { return staffId; }

Public String getName() { return name; }

Public String getRole() { return role; }

Public List<StockTransaction> getTransactions() { return

Collections.unmodifiableList(transactions); }

Public List<Dispensing> getDispensings() { return

Collections.unmodifiableList(dispensings); }


Public void addTransaction(StockTransaction t) { transactions.add(t); }


Public boolean login(String pwd) { return password.equals(pwd); }


Public Dispensing dispenseMedicine(int dispenseId, Prescription rx, int txnId) {

Dispensing d = new Dispensing(dispenseId, rx, this);

d.dispense(txnId);

dispensings.add(d);

return d;

}


Public StockBatch receiveStock(int txnId, Medicine m, String batchNo, int qty,

LocalDate expiry, String source) {
StockBatch b = new StockBatch(batchNo, 0, expiry, source, m);

New StockTransaction(txnId, “IN”, qty, “Delivery from “ + source, b,

This).logStockIn();

Return b;

}


Public int viewStock(Medicine m) { return m.getBalance(); }

}

//Resident.java
Package rhu.model;


Import java.time.LocalDate;

Import java.util.ArrayList;

Import java.util.Collections;

Import java.util.List;


Public class Resident {

Private final int residentId;

Private String name;

Private final LocalDate birthDate;

Private String address;

Private String priorityTag; // NONE, SENIOR, PREGNANT, PWD, EMERGENCY

Private final List<Consultation> history = new ArrayList<>();


Public Resident(int residentId, String name, LocalDate birthDate, String address,

String priorityTag) {

This.residentId = residentId;

This.name = name;

This.birthDate = birthDate;

This.address = address;

This.priorityTag = priorityTag;

}


Public int getResidentId() { return residentId; }

Public String getName() { return name; }

Public LocalDate getBirthDate() { return birthDate; }

Public String getAddress() { return address; }

Public String getPriorityTag() { return priorityTag; }


Public void addConsultation(Consultation c) { history.add©; }

Public List<Consultation> getHistory() { return

Collections.unmodifiableList(history); }

}

//QueueTicket.java
Package rhu.model;


Import java.time.LocalTime;


Public class QueueTicket {

Private final int ticketId;

Private final int queueNo;

Private final String service; // consultation, immunization, prenatal, pharmacy

Private String priorityTag;

Private String status; // WAITING, CALLED, DONE, CANCELLED

Private LocalTime timeIssued;

Private final Resident resident; // Resident 1 --- 0..* QueueTicket


Public QueueTicket(int ticketId, int queueNo, String service, Resident resident) {

This.ticketId = ticketId;

This.queueNo = queueNo;

This.service = service;

This.resident = resident;

This.priorityTag = resident.getPriorityTag();

This.status = “WAITING”;

}


Public int getTicketId() { return ticketId; }

Public int getQueueNo() { return queueNo; }

Public String getService() { return service; }

Public String getPriorityTag() { return priorityTag; }

Public String getStatus() { return status; }

Public LocalTime getTimeIssued() { return timeIssued; }

Public Resident getResident() { return resident; }


Public void issueTicket() { this.timeIssued = LocalTime.now(); this.status =

“WAITING”; }

Public boolean prioritize() { return priorityTag != null &&

!priorityTag.equals(“NONE”); }

Public void callNext() { this.status = “CALLED”; }

Public void updateStatus(String newStatus) { this.status = newStatus; }

}


//Consultation.java
Package rhu.model;


Import java.time.LocalDate;

Import java.util.ArrayList;

Import java.util.Collections;

Import java.util.List;


Public class Consultation {

Private final int consultId;

Private final LocalDate visitDate;

Private String diagnosis;

Private String notes;

Private final Staff staff; // Staff 1 conducts 0..*

Private final Resident resident;

Private final QueueTicket ticket; // 0..1 (may be null)

Private final List<Prescription> prescriptions = new ArrayList<>(); // issues 0..*


Public Consultation(int consultId, LocalDate visitDate, Staff staff,

Resident resident, QueueTicket ticket) {

This.consultId = consultId;

This.visitDate = visitDate;

This.staff = staff;

This.resident = resident;

This.ticket = ticket;

}


Public int getConsultId() { return consultId; }

Public LocalDate getVisitDate() { return visitDate; }

Public String getDiagnosis() { return diagnosis; }

Public String getNotes() { return notes; }

Public Staff getStaff() { return staff; }

Public Resident getResident() { return resident; }

Public QueueTicket getTicket() { return ticket; }

Public List<Prescription> getPrescriptions() { return

Collections.unmodifiableList(prescriptions); }


Public void recordVisit(String diagnosis,

String notes) { this.diagnosis = diagnosis; this.notes = notes; }

Public void addPrescription(Prescription p) { prescriptions.add(p); }

}

//Prescription.java
Package rhu.model;


Public class Prescription {

Private final int rxId;

Private final int quantity;

Private final String instructions;

Private final Medicine medicine; // for: Medicine 1 --- 0..* Prescription


Public Prescription(int rxId, int quantity, String instructions,

Medicine medicine) {

This.rxId = rxId;

This.quantity = quantity;

This.instructions = instructions;

This.medicine = medicine;

}


Public int getRxId() { return rxId; }

Public int getQuantity() { return quantity; }

Public String getInstructions() { return instructions; }

Public Medicine getMedicine() { return medicine; }


Public boolean checkAvailability() { return medicine.getBalance() >= quantity; }

}

4.8Medicine.java
Package rhu.model;


Import java.util.ArrayList;

Import java.util.Collections;

Import java.util.List;


Public class Medicine {

Private final int medicineId;

Private String name;

Private String unit;

Private int minLevel;

Private final List<StockBatch> batches = new ArrayList<>(); // composition: has 0..*


Public Medicine(int medicineId, String name, String unit, int minLevel) {

This.medicineId = medicineId;

This.name = name;

This.unit = unit;

This.minLevel = minLevel;

}


Public int getMedicineId() { return medicineId; }

Public String getName() { return name; }

Public String getUnit() { return unit; }

Public int getMinLevel() { return minLevel; }

Public List<StockBatch> getBatches() { return

Collections.unmodifiableList(batches); }


Public void addBatch(StockBatch b) { batches.add(b); }


Public int getBalance() {

Int total = 0;

For (StockBatch b : batches) total += b.getQuantity();

Return total;

}


Public boolean isLowStock() { return getBalance() <= minLevel; }

}

This.qty = qty;

This.txnDate = LocalDate.now();

This.remarks = remarks;

This.batch = batch;

This.recordedBy = recordedBy;

}


Public int getTxnId() { return txnId; }

Public String getType() { return type; }

Public int getQty() { return qty; }

Public LocalDate getTxnDate() { return txnDate; }

Public String getRemarks() { return remarks; }

Public StockBatch getBatch() { return batch; }

Public Pharmacist getRecordedBy() { return recordedBy; }


public void logStockIn() { batch.add(qty); batch.addTransaction(this);

recordedBy.addTransaction(this); }

public void logStockOut() { batch.deduct(qty); batch.addTransaction(this);

recordedBy.addTransaction(this); }

}

//StockBatch.java
Package rhu.model;

Import java.time.LocalDate;

Import java.util.ArrayList;

Import java.util.Collections;

Import java.util.List;


Public class StockBatch {

Private static final int NEAR_EXPIRY_DAYS = 90;


Private final String batchNo;

Private int quantity;

Private final LocalDate expiryDate;

Private final String source;

Private final Medicine medicine;

Private final List<StockTransaction> transactions = new ArrayList<>(); // logs 0..*


Public StockBatch(String batchNo, int quantity, LocalDate expiryDate,

String source, Medicine medicine) {

This.batchNo = batchNo;

This.quantity = quantity;

This.expiryDate = expiryDate;

This.source = source;

This.medicine = medicine;

Medicine.addBatch(this);

}


Public String getBatchNo() { return batchNo; }

Public int getQuantity() { return quantity; }

Public LocalDate getExpiryDate() { return expiryDate; }

Public String getSource() { return source; }

Public Medicine getMedicine() { return medicine; }

Public List<StockTransaction> getTransactions() { return

Collections.unmodifiableList(transactions); }


Public void addTransaction(StockTransaction t) { transactions.add(t); }


Public boolean isNearExpiry() { return

!expiryDate.isAfter(LocalDate.now().plusDays(NEAR_EXPIRY_DAYS)); }


Public void add(int qty) {

If (qty <= 0) throw new IllegalArgumentException(“Quantity must be positive”);

Quantity += qty;

}


Public void deduct(int qty) {

If (qty <= 0 || qty > quantity) throw new

IllegalArgumentException(“Invalid quantity”);

Quantity -= qty;

}

}

//StockTransaction.java
Package rhu.model;


Import java.time.LocalDate;


Public class StockTransaction {

Private final int txnId;

Private final String type; // IN or OUT

Private final int qty;

Private final LocalDate txnDate;

Private final String remarks;

Private final StockBatch batch;

Private final Pharmacist recordedBy;


Public StockTransaction(int txnId, String type, int qty, String remarks,

StockBatch batch, Pharmacist recordedBy) {

This.txnId = txnId;

This.type = type;

This.qty = qty;

This.txnDate = LocalDate.now();

This.remarks = remarks;

This.batch = batch;

This.recordedBy = recordedBy;

}


Public int getTxnId() { return txnId; }

Public String getType() { return type; }

Public int getQty() { return qty; }

Public LocalDate getTxnDate() { return txnDate; }

Public String getRemarks() { return remarks; }

Public StockBatch getBatch() { return batch; }

Public Pharmacist getRecordedBy() { return recordedBy; }


Public void logStockIn() { batch.add(qty); batch.addTransaction(this);

recordedBy.addTransaction(this); }

public void logStockOut() { batch.deduct(qty); batch.addTransaction(this);

recordedBy.addTransaction(this); }

}

//Dispensing.java
Package rhu.model;


Import java.time.LocalDate;


Public class Dispensing {

Private final int dispenseId;

Private int qtyGiven;

Private LocalDate dispDate;

Private final Prescription prescription; // filled by 0..*

Private final Pharmacist pharmacist; // performs

Private StockBatch batch; // FEFO from

Private StockTransaction transaction; // stock-out dependency


Public Dispensing(int dispenseId, Prescription prescription,

Pharmacist pharmacist) {

This.dispenseId = dispenseId;

This.prescription = prescription;

This.pharmacist = pharmacist;

}


Public int getDispenseId() { return dispenseId; }

Public int getQtyGiven() { return qtyGiven; }

Public LocalDate getDispDate() { return dispDate; }

Public Prescription getPrescription() { return prescription; }

Public Pharmacist getPharmacist() { return pharmacist; }

Public StockBatch getBatch() { return batch; }

Public StockTransaction getTransaction() { return transaction; }


/** First-expiry-first-out: earliest-expiring batch that still has stock. */

Public StockBatch selectBatchFEFO() {

StockBatch best = null;

For (StockBatch b : prescription.getMedicine().getBatches()) {

If (b.getQuantity() < prescription.getQuantity()) continue;

If (best == null || b.getExpiryDate().isBefore(best.getExpiryDate())) best

= b;

}

Return best;

}


Public void dispense(int txnId) {

Batch = selectBatchFEFO();

If (batch == null) throw new IllegalStateException(“Insufficient stock”);

qtyGiven = prescription.getQuantity();

dispDate = LocalDate.now();

transaction = new StockTransaction(txnId, “OUT”, qtyGiven, “Dispensed (Rx “

+ prescription.getRxId() + “)”, batch, pharmacist);

Transaction.logStockOut();

}

}

//Alert.java
Package rhu.model;


Import java.time.LocalDate;


Public class Alert {

Private final int alertId;

Private final String type; // LOW_STOCK or EXPIRY

Private final String message;

Private LocalDate dateRaised;

Private final Medicine medicine; // low stock

Private final StockBatch batch; // expiry (null for low-stock alerts)


Public Alert(int alertId, String type, String message, Medicine medicine,

StockBatch batch) {

This.alertId = alertId;

This.type = type;

This.message = message;

This.medicine = medicine;

This.batch = batch;

}


Public int getAlertId() { return alertId; }

Public String getType() { return type; }

Public String getMessage() { return message; }

Public LocalDate getDateRaised() { return dateRaised; }

Public Medicine getMedicine() { return medicine; }

Public StockBatch getBatch() { return batch; }


Public void raiseAlert() { this.dateRaised = LocalDate.now(); }

}

//Report.java
Package rhu.model;


Import java.time.LocalDate;

Import java.util.List;


Public class Report {

Private final int reportId;

Private final String reportType; // inventory, consumption, resident-count

Private final String period;

Private LocalDate generatedOn;

Private final List<StockTransaction> source; // reads

Private final Database database; // uses


Public Report(int reportId, String reportType, String period,

List<StockTransaction> source, Database database) {

This.reportId = reportId;

This.reportType = reportType;

This.period = period;

This.source = source;

This.database = database;

}

Public int getReportId() { return reportId; }

Public String getReportType() { return reportType; }

Public String getPeriod() { return period; }

Public LocalDate getGeneratedOn() { return generatedOn; }

Public List<StockTransaction> getSource() { return source; }

Public Database getDatabase() { return database; }


Public void generate() { this.generatedOn = LocalDate.now(); }

Public void exportPDF() { /* TODO: later task */ }

Public void exportExcel() { /* TODO: later task */ }

//Database.java
Package rhu.model;


Public class Database {

Private final String dbName;

Private final String host;


Public Database(String dbName, String host) {

This.dbName = dbName;

This.host = host;

}


Public String getDbName() { return dbName; }

Public String getHost() { return host; }


Public void connect() { /* TODO: later task */ }

Public void saveData() { /* TODO: later task */ }

Public void loadData() { /* TODO: later task */ }

Public void backup() { /* TODO: later task */ }

}

//Main.java (demo)
Package rhu;


Import java.time.LocalDate;

Import rhu.model.*;


Public class Main {

Public static void main(String[] args) {

// Accounts

Admin admin = new Admin(1, “Dr. Reyes”, admin@rhu.ph, “admin123”);

Staff nurse = new Staff(1, “Nurse Ana”, “Nurse”, “pw1”);

Pharmacist pharmacist = new Pharmacist(2, “Ben Cruz”, “Stock custodian”, “pw2”);

Admin.manageAccounts(nurse);

Admin.manageAccounts(pharmacist);

System.out.println(“Login OK: “ + nurse.login(“pw1”) + “ / “

+ pharmacist.login(“pw2”));


// Stock-in: two batches, B-002 expires first

Medicine para = new Medicine(1, “Paracetamol 500mg”, “tablet”, 50);

Pharmacist.receiveStock(1, para, “B-001”, 100, LocalDate.now().plusMonths(6),

“DOH”);

Pharmacist.receiveStock(2, para, “B-002”, 40, LocalDate.now().plusDays(60),

“Municipal”);

System.out.println(“Balance after stock-in: “ + pharmacist.viewStock(para));

For (StockBatch b : para.getBatches())

System.out.println(“ “ + b.getBatchNo() + “ qty=” + b.getQuantity()

+ “ expires=” + b.getExpiryDate() + “ nearExpiry=”

+ b.isNearExpiry());


// Registration and queue

Resident maria = nurse.registerResident(1, “Maria Santos”, LocalDate.of(1950,

3, 12), “Brgy. San Jose”, “SENIOR”);

QueueTicket ticket = nurse.manageQueue(1, 1, “consultation
