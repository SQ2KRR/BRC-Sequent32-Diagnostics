package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestPaliwa{
    @Test fun klasyfikacja(){
        val n=(0..255).map{StanPaliwa.status(it.toLong())}.groupingBy{it}.eachCount()
        assertEquals(20,n[Paliwo.BENZYNA]);assertEquals(136,n[Paliwo.GAZ])
        assertEquals(50,n[Paliwo.PRZELACZANIE]);assertEquals(50,n[Paliwo.NIEUSTALONE])
        assertEquals(Paliwo.NIEUSTALONE,StanPaliwa.status(null))
        assertEquals(Paliwo.GAZ,StanPaliwa.status(192))
        assertEquals(true,StanPaliwa.zadanie(1));assertEquals(true,StanPaliwa.zadanie(-1));assertNull(StanPaliwa.zadanie(null))
    }
    @Test fun led(){
        for(a in 0..255)for(b in 0..255){
            val k=StanPaliwa.kontrolki(Punkt(100,200,a.toDouble(),a.toLong()),Punkt(100,200,b.toDouble(),b.toLong()))!!
            assertEquals(a and 15,k.poziom)
            assertEquals((a and 15)==1&&(b and 1)!=0,k.rezerwa)
            for(i in 0..3){assertEquals((a and (1 shl i))!=0,k.led(i));assertEquals((a and b and (1 shl i))!=0,k.miga(i))}
        }
        assertNull(StanPaliwa.kontrolki(null,null))
        assertNull(StanPaliwa.kontrolki(Punkt(100,200,1.0,1),Punkt(101,200,1.0,1)))
        assertNull(StanPaliwa.kontrolki(Punkt(100,200,1.0,1),Punkt(100,201,1.0,1)))
    }
}
