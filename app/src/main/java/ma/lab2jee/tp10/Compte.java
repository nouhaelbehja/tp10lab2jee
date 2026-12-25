package ma.lab2jee.tp10;

import java.math.BigDecimal;
import java.time.LocalDate;

record Compte(Long id, BigDecimal solde, LocalDate dateCreation, String type,
              String titulaire, String agence, String devise, boolean actif) {
}
