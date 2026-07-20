package ec.edu.espe.equipmentloangonzalezcesar.repository;

import ec.edu.espe.equipmentloangonzalezcesar.model.EquipmentLoan;

public interface LoanRepository {
    EquipmentLoan save(EquipmentLoan loan);
    boolean existsActiveLoanByCode(String code);
}
