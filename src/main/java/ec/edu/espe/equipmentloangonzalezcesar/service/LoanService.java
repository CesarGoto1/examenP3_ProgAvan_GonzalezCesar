package ec.edu.espe.equipmentloangonzalezcesar.service;
import ec.edu.espe.equipmentloangonzalezcesar.model.EquipmentLoan;
import ec.edu.espe.equipmentloangonzalezcesar.dto.LoanResponse;
import ec.edu.espe.equipmentloangonzalezcesar.exception.BussinessRuleException;
import ec.edu.espe.equipmentloangonzalezcesar.exception.ValidationException;
import ec.edu.espe.equipmentloangonzalezcesar.repository.LoanRepository;

public class LoanService {
    private final EquipmentPolicyClient equipmentPolicyClient;
    private final ConfirmationService confirmationService;
    private final LoanRepository loanRepository;

    public LoanService(
            EquipmentPolicyClient equipmentPolicyClient,
            LoanRepository loanRepository,
            ConfirmationService confirmationService
    ) {
        this.equipmentPolicyClient = equipmentPolicyClient;
        this.loanRepository = loanRepository;
        this.confirmationService = confirmationService;
    }

    public LoanResponse createLoan(String borrowerEmail, int loanDays, String equipmentCode){
        //VALIDACIONES
        //Validar Email
        if(borrowerEmail == null || !borrowerEmail.contains("@")){
            throw new ValidationException("Invalid email address");
        }
        if(equipmentCode == null || equipmentCode.isEmpty()){
            throw new ValidationException("Invalid code");
        }
        if(loanDays < 1 || loanDays > 15){
            throw new ValidationException("Invalid days");
        }
        //REGLAS DE NEGOCIO
        //USUARIO BLOQUEADO
        if(equipmentPolicyClient.isBlocked(borrowerEmail)){throw new BussinessRuleException("User is blocked");}
        //EQUIPO YA PRESTADO
        if(loanRepository.existsActiveLoanByCode(equipmentCode)){
            throw new BussinessRuleException("Loan already exists");
        }

        EquipmentLoan loan = new EquipmentLoan(borrowerEmail, loanDays, equipmentCode);
        EquipmentLoan save = loanRepository.save(loan);

        //CODIGO DE CONFIRMACIPON
        String code = confirmationService.generateConfirmationCode();
        //RESPUESTA DEL DTO
        return new LoanResponse(save.getId(), code);
    }
}
