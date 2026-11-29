package pl.brc.mini
import org.junit.Test
import org.junit.Assert.*
class TestPoleceniaPaliwa{
    @Test fun polecenia(){
        assertArrayEquals(ProtokolMini.bajty("2E FD CE 00"),PoleceniePaliwa.zadanie(true))
        assertArrayEquals(ProtokolMini.bajty("2E FD CE 01"),PoleceniePaliwa.zadanie(false))
        for(i in 0..255){
            val d=ProtokolMini.bajty("2E FD CE 00");d[3]=i.toByte()
            assertEquals(i in 0..1,PoleceniePaliwa.dozwolone(d))
            assertFalse(ProtokolMini.dozwolone(d))
        }
        assertTrue(PoleceniePaliwa.profil(Tozsamosc("DE817025","S32AA107025D07")))
        assertFalse(PoleceniePaliwa.profil(Tozsamosc("DE817020","S32AA107025D07")))
    }
    @Test fun odbior(){
        for(pb in listOf(true,false)){
            val z=PoleceniePaliwa.zadanie(pb)
            val echo=ProtokolMini.ramka(z,PoleceniePaliwa::dozwolone)
            fun odpowiedz(s:String):ByteArray{
                val d=ProtokolMini.bajty(s)
                val r=byteArrayOf((128+d.size).toByte(),0xF1.toByte(),0x91.toByte())+d
                return r+ProtokolMini.suma(r)
            }
            val ack=odpowiedz("6E FD CE");val calosc=echo+ack
            for(i in 0..calosc.size){
                val o=PoleceniePaliwa.Odbior(z)
                val w=o.dodaj(calosc.copyOfRange(0,i))+o.dodaj(calosc.copyOfRange(i,calosc.size))
                assertEquals(1,w.size);assertTrue(PoleceniePaliwa.ack(w.single()))
            }
            assertTrue(PoleceniePaliwa.Odbior(z).dodaj(echo).isEmpty())
            assertTrue(PoleceniePaliwa.Odbior(z).dodaj(odpowiedz("6E FD CF")).isEmpty())
            assertArrayEquals(ProtokolMini.bajty("7F 2E 31"),PoleceniePaliwa.Odbior(z).dodaj(odpowiedz("7F 2E 31")).single())
            val zla=ack.copyOf();zla[zla.lastIndex]=(zla.last().toInt() xor 1).toByte()
            assertTrue(PoleceniePaliwa.Odbior(z).dodaj(zla).isEmpty())
        }
    }
}
