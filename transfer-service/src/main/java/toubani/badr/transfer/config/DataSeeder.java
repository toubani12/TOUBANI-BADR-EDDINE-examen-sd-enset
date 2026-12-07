package toubani.badr.transfer.config;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import toubani.badr.common.transfer.TransferCommands.CancelTransferCommand;
import toubani.badr.common.transfer.TransferCommands.CreateTransferCommand;
import toubani.badr.common.transfer.TransferCommands.RejectTransferCommand;
import toubani.badr.common.transfer.TransferType;

import java.math.BigDecimal;

/**
 * Jeu de donnees initial couvrant les quatre etats. Identifiants fixes : rien n'est duplique au redemarrage.
 */
@Configuration
@Slf4j
public class DataSeeder {

    private static final String RIB_CLIENT = "007180000111222333444594";

    @Bean
    ApplicationRunner seedTransfers(CommandGateway gateway) {
        return args -> {
            seed(gateway, new CreateTransferCommand("T-001", "B-001", RIB_CLIENT, new BigDecimal("1500"), "Loyer decembre", TransferType.NORMAL), null);
            seed(gateway, new CreateTransferCommand("T-002", "B-002", RIB_CLIENT, new BigDecimal("2500"), "Remboursement", TransferType.INSTANTANE), null);
            seed(gateway, new CreateTransferCommand("T-003", "B-003", RIB_CLIENT, new BigDecimal("800"), "Facture services", TransferType.NORMAL),
                    new CancelTransferCommand("T-003"));
            seed(gateway, new CreateTransferCommand("T-004", "B-004", RIB_CLIENT, new BigDecimal("12000"), "Achat materiel", TransferType.NORMAL),
                    new RejectTransferCommand("T-004", "Beneficiaire non verifie"));
        };
    }

    private void seed(CommandGateway gateway, CreateTransferCommand create, Object next) {
        try {
            gateway.sendAndWait(create);
            if (next != null) gateway.sendAndWait(next);
            log.info("Virement initial cree : {}", create.id());
        } catch (Exception e) {
            log.info("Virement {} deja present dans l'Event Store", create.id());
        }
    }
}
