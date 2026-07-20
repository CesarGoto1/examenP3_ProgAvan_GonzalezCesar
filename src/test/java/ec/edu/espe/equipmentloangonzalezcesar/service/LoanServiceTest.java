package ec.edu.espe.equipmentloangonzalezcesar.service;

import ec.edu.espe.equipmentloangonzalezcesar.dto.LoanResponse;
import ec.edu.espe.equipmentloangonzalezcesar.exception.BussinessRuleException;
import ec.edu.espe.equipmentloangonzalezcesar.exception.ValidationException;
import ec.edu.espe.equipmentloangonzalezcesar.model.EquipmentLoan;
import ec.edu.espe.equipmentloangonzalezcesar.repository.LoanRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

public class LoanServiceTest {
    //MOCKEAR DEPENDENCIAS
    private LoanRepository loanRepository;
    private ConfirmationService confirmationService;
    private EquipmentPolicyClient equipmentPolicyClient;
    //CLASE A PROBAR
    private LoanService loanService;

    @BeforeEach
    public void setUp() {
        loanRepository = Mockito.mock(LoanRepository.class);
        confirmationService = Mockito.mock(ConfirmationService.class);
        equipmentPolicyClient = Mockito.mock(EquipmentPolicyClient.class);
        loanService = new LoanService(equipmentPolicyClient,loanRepository , confirmationService );
    }

    @Test
    void createLoan_validData_shouldSaveAndReturnCode(){
        //ARRANGE
        String borrowerEmail = "cesar.gonzalez@espe.edu.ec";
        int loanDays = 5;
        String equipmentCode = "123-ABC";
        System.out.println("---CESAR GONZALEZ - Creación exitosa de un préstamo--- ");
        Mockito.when(equipmentPolicyClient.isBlocked(borrowerEmail)).thenReturn(false);
        Mockito.when(loanRepository.existsActiveLoanByCode(equipmentCode)).thenReturn(false);
        Mockito.when(loanRepository.save(ArgumentMatchers.any(EquipmentLoan.class))).thenAnswer(invocation ->  invocation.getArgument(0));

        //ACT
        LoanResponse response = loanService.createLoan(borrowerEmail, loanDays, equipmentCode);

        //ASSERT
        Mockito.verify(equipmentPolicyClient).isBlocked(borrowerEmail);
        Mockito.verify(loanRepository).save(ArgumentMatchers.any(EquipmentLoan.class));
        Mockito.verify(confirmationService).generateConfirmationCode();
    }

    @Test
    void createLoan_invalidEmail_shouldThrowValidationException_andNotCallDependencies(){
        //ARRANGE
        String borrowerEmail = "cesar.gonzalez-espe.edu.ec";
        int loanDays = 5;
        String equipmentCode = "123-ABC";
        System.out.println("---CESAR GONZALEZ - Correo electrónico inválido--- ");
        //ACT
        ValidationException exception = Assertions.assertThrows(
                ValidationException.class,
                () -> loanService.createLoan(borrowerEmail, loanDays, equipmentCode),
                "Debe lanzar ValidationException por email invalido");
        //ASSERT INVALID EMAIL
        Assertions.assertEquals("Invalid email address", exception.getMessage());

        //ASSERT NO INTERACCIONES
        Mockito.verifyNoInteractions(equipmentPolicyClient, loanRepository, confirmationService);
    }

    @Test
    void createLoan_invalidDays_shouldThrowValidationException_andNotCallDependencies(){
        //ARRANGE
        String borrowerEmail = "cesar.gonzalez@espe.edu.ec";
        int loanDays = 30;
        String equipmentCode = "123-ABC";
        System.out.println("---CESAR GONZALEZ - Cantidad de días fuera del rango permitido.---");
        //ACT
        ValidationException exception = Assertions.assertThrows(
                ValidationException.class,
                () -> loanService.createLoan(borrowerEmail, loanDays, equipmentCode),
                "Debe lanzar ValidationException por horas invalidas"
        );
        //ASSERT HORAS
        Assertions.assertEquals("Invalid days", exception.getMessage());
        //ASSERT NO INTERACCIONES
        Mockito.verifyNoInteractions(equipmentPolicyClient, loanRepository, confirmationService);
    }

    @Test
    void createReservation_reservationAlreadyExistsByCodEquipo_shouldBussinessRuleException_andNotSave_andNotGenerateCode(){
        //ARRANGE
        String borrowerEmail = "cesar.gonzalez@espe.edu.ec";
        int loanDays = 10;
        String equipmentCode = "123-ABC";
        //ACT
        Mockito.when(loanRepository.existsActiveLoanByCode(equipmentCode)).thenReturn(true);
        BussinessRuleException exception = Assertions.assertThrows(
                BussinessRuleException.class,
                () -> loanService.createLoan(borrowerEmail, loanDays, equipmentCode),
                "Debe lanzar BussinessRuleException por reserva existente por codEquipo"
        );

        System.out.println("---CESAR GONZALEZ - Equipo ya prestado---");
        //ASSERT
        Assertions.assertEquals("Loan already exists", exception.getMessage());
        //ASSERT
        Mockito.verify(equipmentPolicyClient).isBlocked(borrowerEmail);
        Mockito.verify(loanRepository).existsActiveLoanByCode(equipmentCode);
        Mockito.verify(loanRepository, Mockito.never()).save(ArgumentMatchers.any(EquipmentLoan.class));
        Mockito.verifyNoInteractions(confirmationService);
    }

    //FEATURE CASO EXITOSO CON ARGUMENT CAPTOR
    @Test
    void createLoan_validData_usingArgumentCaptor() {
        // ARRANGE
        String borrowerEmail = "cesar.gonzalez@espe.edu.ec";
        int loanDays = 5;
        String equipmentCode = "123-ABC";

        System.out.println("---CESAR GONZALEZ - Caso exitoso utilizando ArgumentCaptor---");
        //Simular dependencias
        Mockito.when(equipmentPolicyClient.isBlocked(borrowerEmail)).thenReturn(false);
        Mockito.when(loanRepository.existsActiveLoanByCode(equipmentCode)).thenReturn(false);
        Mockito.when(loanRepository.save(ArgumentMatchers.any(EquipmentLoan.class))).thenAnswer(
                invocation -> invocation.getArgument(0));
        ArgumentCaptor<EquipmentLoan> captor = ArgumentCaptor.forClass(EquipmentLoan.class);
        // ACT
        loanService.createLoan(borrowerEmail, loanDays, equipmentCode);
        Mockito.verify(loanRepository).save(captor.capture());
        EquipmentLoan capturedReservation = captor.getValue();
        //VERIFICACION
        Assertions.assertNotNull(capturedReservation, "La reserva capturada no debe ser nula");
        Assertions.assertEquals(borrowerEmail, capturedReservation.getBorrowerEmail(), "El correo debe ser igual");
        Assertions.assertEquals(loanDays, capturedReservation.getLoanDays(), "Las horas debe ser igual");
        Assertions.assertEquals(equipmentCode, capturedReservation.getEquipmentCode(), "La codigo debe ser igual");
        Assertions.assertEquals("CREATED", capturedReservation.getStatus(), "El status debe ser igual");
    }
}
