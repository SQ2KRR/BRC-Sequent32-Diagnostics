package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestHistorii{
 @Test fun retencja(){
   val h=HistoriaPomiarow(3,1000)
   for(i in 0..4)h.dodaj(18,Punkt(i*300L,i,12.0,i.toLong()))
   assertEquals(listOf(600L,900L,1200L),h.okno(18,1200,1000).map{it.ms})
   h.dodaj(18,Punkt(100,0,1.0,1))
   assertEquals(1200L,h.ostatni(18)!!.ms)
   assertNotNull(h.aktualny(18,4700));assertNull(h.aktualny(18,4701))
   h.wyczysc();assertNull(h.ostatni(18))
 }
 @Test fun csv(){
   val h=HistoriaPomiarow()
   h.dodaj(18,Punkt(2000,65535,12.3,12300))
   h.dodaj(18,Punkt(2100,99,null,999))
   val s=h.csv(katalog_d08,2100)
   assertTrue(s.contains("0;65535;18;V;12.3;12300"))
   assertTrue(s.contains("100;99;18;V;;999"))
 }
}
