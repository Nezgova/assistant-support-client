package ma.emsi.neo.ticket;

import ma.emsi.neo.modele.Priorite;
import ma.emsi.neo.modele.Role;
import ma.emsi.neo.modele.StatutTicket;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Lecture des filtres et requête de recherche (tâche 13), testées sans base de données. */
class FiltreTicketsTest {

    @Test
    void sansParametreAucunFiltre() {
        FiltreTickets filtre = FiltreTickets.lire(null, null, null, null);
        assertTrue(filtre.isVide());
        assertEquals(FiltreTickets.AUCUN, filtre);
    }

    @Test
    void champsVidesIgnores() {
        assertTrue(FiltreTickets.lire("   ", "", "", "").isVide());
    }

    @Test
    void litLesTroisFiltres() {
        FiltreTickets filtre = FiltreTickets.lire("  VPN ", "EN_COURS", "HAUTE", "1");
        assertEquals("VPN", filtre.texte());
        assertEquals(StatutTicket.EN_COURS, filtre.statut());
        assertEquals(Priorite.HAUTE, filtre.priorite());
        assertTrue(filtre.enRetard());
        assertFalse(filtre.isVide());
    }

    @Test
    void valeurInconnueIgnoree() {
        FiltreTickets filtre = FiltreTickets.lire(null, "PERDU", "urgente", null);
        assertNull(filtre.statut());
        assertNull(filtre.priorite());
        assertTrue(filtre.isVide());
    }

    @Test
    void numeroDeTicket() {
        assertEquals(12L, FiltreTickets.lire("12", null, null, null).numero());
        assertEquals(12L, FiltreTickets.lire("#12", null, null, null).numero());
        assertNull(FiltreTickets.lire("écran 12", null, null, null).numero());
        assertNull(FiltreTickets.lire("#", null, null, null).numero());
    }

    @Test
    void motifEnMinusculesEtProtege() {
        assertEquals("%imprimante%", FiltreTickets.lire("Imprimante", null, null, null).motif());
        assertEquals("%100!% cpu!_1 !!%", FiltreTickets.lire("100% CPU_1 !", null, null, null).motif());
    }

    @Test
    void requeteSansFiltreGardeLePerimetreDuRole() {
        assertEquals("select t from Ticket t join t.demandeur d left join t.technicien tc where t.demandeur.id = :utilisateur order by t.id desc",
                TicketDao.requeteRecherche(Role.EMPLOYE, FiltreTickets.AUCUN));
        assertTrue(TicketDao.requeteRecherche(Role.TECHNICIEN, FiltreTickets.AUCUN).contains("t.technicien.id = :utilisateur"));
        assertTrue(TicketDao.requeteRecherche(Role.MANAGER, FiltreTickets.AUCUN).contains("t.statut <> :nouveau"));
    }

    @Test
    void requeteAvecTousLesFiltres() {
        String jpql = TicketDao.requeteRecherche(Role.TECHNICIEN, FiltreTickets.lire("7", "EN_COURS", "BASSE", "1"));
        assertTrue(jpql.contains("lower(t.titre) like :motif"));
        assertTrue(jpql.contains("or t.id = :numero)"));
        assertTrue(jpql.contains("and t.statut = :statut"));
        assertTrue(jpql.contains("and t.priorite = :priorite"));
        assertTrue(jpql.contains("t.dateEcheance < :maintenant and t.statut not in :termines"));
    }

    @Test
    void texteSansNumeroNeCherchePasLId() {
        assertFalse(TicketDao.requeteRecherche(Role.EMPLOYE, FiltreTickets.lire("wifi", null, null, null)).contains(":numero"));
    }
}
