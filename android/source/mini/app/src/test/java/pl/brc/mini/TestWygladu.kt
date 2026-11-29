package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestWygladu{
 @Test fun jezyki(){
    assertEquals(Jezyk.PL,Jezyk.z_kodu("xx"))
    assertEquals("Dashboard",Jezyk.EN.tekst("Kokpit"))
    assertEquals("Параметры",Jezyk.RU.tekst("Parametry"))
    assertEquals("Identified S32AA102020D08",Jezyk.EN.status("Rozpoznano S32AA102020D08"))
    assertEquals("F301 unavailable: NRC 31. F300 reading continues.",Jezyk.EN.status("F301 niedostępna: NRC 31. F300 nadal odczytywana."))
    for(j in Jezyk.entries)assertEquals("PETINJPOSI",j.tekst("PETINJPOSI"))
 }
 @Test fun motywy(){
    assertEquals(Motyw.SPORT,Motyw.z_kodu("xx"))
    assertEquals(4,Motyw.entries.map{it.tlo}.distinct().size)
    fun luminancja(k:Int):Double{
        fun c(przes:Int):Double{val v=((k ushr przes) and 255)/255.0;return if(v<=0.04045)v/12.92 else Math.pow((v+0.055)/1.055,2.4)}
        return 0.2126*c(16)+0.7152*c(8)+0.0722*c(0)
    }
    fun kontrast(a:Int,b:Int):Double{val x=luminancja(a);val y=luminancja(b);return (maxOf(x,y)+0.05)/(minOf(x,y)+0.05)}
    for(m in Motyw.entries){
        assertTrue(m.nazwa,kontrast(m.tekst,m.panel)>=4.5)
        assertTrue(m.nazwa,kontrast(m.opis,m.panel)>=4.5)
        assertTrue(m.nazwa,kontrast(m.na_akcencie,m.akcent)>=4.5)
        assertEquals(4,m.kanaly().distinct().size)
    }
 }
}
