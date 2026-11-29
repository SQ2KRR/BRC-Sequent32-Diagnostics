package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestInicjalizacji{
    @Test fun ramka_i_odpowiedz(){
        val start=ProtokolMini.start()
        val tx=ProtokolMini.ramka(start)
        assertArrayEquals(ProtokolMini.bajty("81 91 F1 81 84"),tx)
        for(klucz in listOf("6B","E9")){
            val d=ProtokolMini.bajty("C1 "+klucz+" 8E")
            val r=ProtokolMini.bajty("83 F1 91")+d
            val strumien=tx+r+ProtokolMini.suma(r)
            for(i in 0..strumien.size){
                val o=ProtokolMini.Odbior(start)
                val w=o.dodaj(strumien.copyOfRange(0,i))+o.dodaj(strumien.copyOfRange(i,strumien.size))
                assertEquals(1,w.size);assertTrue(ProtokolMini.zgodny_typ(w.single()))
            }
        }
    }
    @Test fun ponawianie(){
        for(proba in 1..3)for(n in 0..8)for(stop in listOf(false,true)){
            assertEquals(proba==1&&n==0&&!stop,InicjalizacjaKLine.ponow(proba,ProtokolMini.start(),n,stop))
            assertFalse(InicjalizacjaKLine.ponow(proba,ProtokolMini.identyfikacja(),n,stop))
            assertFalse(InicjalizacjaKLine.ponow(proba,PoleceniePaliwa.zadanie(true),n,stop))
        }
    }
}
