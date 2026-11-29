package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*

class TestPoziomu {
    private fun sprawdz(g:Grupa){
        assertTrue(g.pola.any{it.id==96})
        assertTrue(g.pola.any{it.id==97})
        // Pełna odpowiedź usługowa, nie podstawione wartości bezpośrednio w UI.
        for((m,b) in listOf(0x10 to 0,0x11 to 1,0x13 to 0,0x17 to 0,0x1F to 0)){
            val d=byteArrayOf(0x62,0xF3.toByte(),g.numer.toByte(),0,100)+g.pola.flatMap{p->
                List(p.bajty){i->if(i==0&&p.id==96)m.toByte() else if(i==0&&p.id==97)b.toByte() else 0.toByte()}
            }.toByteArray()
            val w=g.pomiar(d)!!
            val h=HistoriaPomiarow()
            for(p in w.pola)h.dodaj(p.pole.id,Punkt(1000,w.czas,p.fizyczna,p.raw))
            val k=StanPaliwa.kontrolki(h.aktualny(96,1000),h.aktualny(97,1000))!!
            assertEquals(m and 15,k.poziom)
            assertEquals(m==0x11&&b==1,k.rezerwa)
            assertNull(StanPaliwa.kontrolki(h.aktualny(96,13001),h.aktualny(97,13001)))
        }
    }
    @Test fun d08(){
        val g=GrupyD08.grupy
        assertEquals(listOf(10,23,23),g.map{it.pola.size})
        assertEquals(katalog_d08.filter{it.id !in setOf(24,18,8)}.toSet(),g.flatMap{it.pola}.toSet())
        assertEquals(8547,g.first().pola.single{it.id==96}.adres)
        assertEquals(8548,g.first().pola.single{it.id==97}.adres)
        sprawdz(g.first())
    }
    @Test fun model_d07(){
        val ids=listOf(8,14,6,7,29,9,12,13,11,15,5,4,16,17,18,19,20,21,22,23,25,26,27,28,30,31,32,33,34,35,36,37,38,39,40,41,56,57,58,62,67,68,69,70,71,72,73,76,83,84,85,86,92,93,96,97,125,142,143,144,145,146,220,235,253,254,269,270,271,272,273)
        val z=DefinicjaProfilu(Pole(24,"Zegar",10641,2,false,"ms",1.0,0.0,false),"Timems")
        val p=ids.map{ i ->
            val a=when(i){96->9676;97->9677;else->20000+i*4}
            val s=when(i){96->"DatiACommutatore";97->"BlinkACommutatore";else->"test"+i}
            DefinicjaProfilu(Pole(i,s,a,if(i in 96..97)1 else 2,false,"-",1.0,0.0,false),s)
        }
        val model=ProfilOdczytu(Tozsamosc("DE817025","S32AA107025D07"),"test","a",72,72,listOf(z)+p)
        val g=model.plan()
        assertEquals(listOf(4,23,23,21),g.map{it.pola.size})
        assertEquals(ids.toSet(),g.flatMap{it.pola}.map{it.id}.toSet())
        assertEquals(listOf(8,14,96,97),g.first().pola.map{it.id})
        sprawdz(g.first())
    }
    @Test fun brak_pary(){
        val p=listOf(Pole(96,"LED",1,1,false,"-",1.0,0.0,false),Pole(7,"MAP",2,2,false,"mbar",1.0,0.0,false))
        assertEquals(p,PlanKontrolek.razem(p,0,listOf(96,97)))
    }
}
