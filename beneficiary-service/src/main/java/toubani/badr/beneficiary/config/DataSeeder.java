package toubani.badr.beneficiary.config;

import lombok.extern.slf4j.Slf4j;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import toubani.badr.common.beneficiary.BeneficiaryCommands.CreateBeneficiaryCommand;
import toubani.badr.common.beneficiary.PersonType;

import java.util.List;

/**
 * Jeu de donnees initial. Les identifiants sont fixes : au second demarrage, Axon Server refuse de recreer
 * un agregat deja present dans l'Event Store, donc les beneficiaires ne sont jamais dupliques.
 */
@Configuration
@Slf4j
public class DataSeeder {

    @Bean
    ApplicationRunner seedBeneficiaries(CommandGateway gateway) {
        return args -> List.of(
                new CreateBeneficiaryCommand("B-001", "Toubani", "Badr Eddine", "007780000123456789012396", PersonType.PHYSIQUE),
                new CreateBeneficiaryCommand("B-002", "Bennani", "Salma", "230780000456781234567883", PersonType.PHYSIQUE),
                new CreateBeneficiaryCommand("B-003", "Wadouz", "SARL AU", "011780000987654321098765", PersonType.MORALE),
                new CreateBeneficiaryCommand("B-004", "Alaoui", "Youssef", "007180000111222333444594", PersonType.PHYSIQUE)
        ).forEach(cmd -> {
            try {
                gateway.sendAndWait(cmd);
                log.info("Beneficiaire initial cree : {}", cmd.id());
            } catch (Exception e) {
                log.info("Beneficiaire {} deja present dans l'Event Store", cmd.id());
            }
        });
    }
}
