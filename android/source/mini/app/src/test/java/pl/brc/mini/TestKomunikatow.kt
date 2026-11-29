package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestKomunikatow{
 @Test fun stan(){
    assertEquals("Łączenie ze sterownikiem…",Komunikaty.stan("1/5 Inicjalizacja K-Line"))
    assertEquals("Oczekiwanie na dane",Komunikaty.stan("4/5 Definicja dwóch pomiarów F300"))
    assertEquals("Połączono z ECU",Komunikaty.stan("Odczyt ECU • profil do potwierdzenia"))
    assertEquals("Oczekiwanie na dane",Komunikaty.stan("Brak aktualnej próbki F300"))
    assertEquals("Nie udało się połączyć",Komunikaty.stan(Komunikaty.koniec("1/5 Inicjalizacja K-Line: brak odpowiedzi",false)))
    assertEquals("Utracono połączenie",Komunikaty.koniec("Odczyt F300: NRC 31",true))
    assertEquals("Sterownik nieobsługiwany",Komunikaty.koniec("2/5: Brak dokładnego profilu dla X",false))
 }
 @Test fun paliwo(){
    assertEquals("",Komunikaty.paliwo("ACK FDCE odebrany — sprawdź stan paliwa"))
    assertEquals("Nie potwierdzono zmiany paliwa",Komunikaty.paliwo("FDCE bez potwierdzenia — NRC 31"))
    assertEquals("Nie wysłano polecenia",Komunikaty.paliwo("Nie wysłano: brak aktualnego stanu lub upłynął czas"))
 }
 @Test fun tlumaczenia(){
    for(j in listOf(Jezyk.EN,Jezyk.RU))for(s in listOf("Nie potwierdzono zmiany paliwa","Utracono połączenie","Oczekiwanie na dane","Kopiuj raport diagnostyczny","Szczegóły parametrów"))assertNotEquals(s,j.tekst(s))
 }
}
