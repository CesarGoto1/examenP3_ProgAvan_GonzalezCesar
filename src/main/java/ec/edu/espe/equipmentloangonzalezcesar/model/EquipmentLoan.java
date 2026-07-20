package ec.edu.espe.equipmentloangonzalezcesar.model;

import java.util.UUID;

public class EquipmentLoan {
    private final String id;
    private final String equipmentCode;
    private final String borrowerEmail;
    private final int loanDays;
    private final String status;

    public EquipmentLoan(String borrowerEmail, int loanDays, String equipmentCode) {
        this.id = UUID.randomUUID().toString();
        this.equipmentCode = equipmentCode;
        this.borrowerEmail = borrowerEmail;
        this.loanDays = loanDays;
        this.status = "CREATED";
    }

    public String getId() {return id;}
    public String getEquipmentCode() {return equipmentCode;}
    public String getBorrowerEmail() {return borrowerEmail;}
    public int getLoanDays() {return loanDays;}
    public String getStatus() {return status;}
}
