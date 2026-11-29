package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestProfilu {
 @Test fun identyfikacja(){
    val b=ByteArray(111);ProtokolMini.bajty("62 FD 80").copyInto(b)
    "DE817035".toByteArray().copyInto(b,3);"S32AB106122".toByteArray().copyInto(b,27);"D10".toByteArray().copyInto(b,40)
    assertEquals(Tozsamosc("DE817035","S32AB106122D10"),IdentyfikacjaEcu.odczytaj(b))
    assertNull(IdentyfikacjaEcu.odczytaj(b.copyOf(40)))
 }
 @Test fun plan(){
    val z=Pole(24,"Zegar",0x25c8,2,false,"ms",1.0,0.0,false)
    val p=Pole(18,"Inna zmienna",0x1234,4,false,"mV",1.0,0.0,false)
    val t=Pole(8,"Temperatura",0x2234,4,true,"°C",1.0,0.0,false)
    val x=ProfilOdczytu(Tozsamosc("DE817035","S32AB106122D10"),"test","a",3,3,listOf(DefinicjaProfilu(z,"Timems"),DefinicjaProfilu(p,"PETINJPOSI"),DefinicjaProfilu(t,"TH2O")))
    assertEquals(listOf(8),x.glowne());val g=x.plan().single()
    assertEquals(0,g.numer);assertEquals(10,g.dlugosc);assertEquals(20,g.definicja().size)
    assertFalse(ProtokolMini.dozwolone(g.definicja()))
    assertEquals(24,ProtokolMini.ramka(g.definicja()){it.contentEquals(g.definicja())}.size)
    assertNull(g.pomiar(ByteArray(12)))
 }
}
