package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestWznowienia{
    @Test fun ograniczone(){
        for(i in 0..3)for(b in listOf(false,true))for(w in listOf(false,true)){
            assertEquals(i<2&&(b||w),PolitykaWznowienia.ponow(i,b,w,"Odczyt F300: Brak odpowiedzi"))
            assertFalse(PolitykaWznowienia.ponow(i,b,w,"Odczyt F300: NRC 31"))
            assertFalse(PolitykaWznowienia.ponow(i,b,w,"Brak dokładnego profilu dla ECU"))
        }
    }
}
