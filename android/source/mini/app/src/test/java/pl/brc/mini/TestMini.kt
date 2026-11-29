package pl.brc.mini
import org.junit.Assert.*
import org.junit.Test
class TestMini{
    private fun rx(d:ByteArray):ByteArray{
        val b=byteArrayOf((128 xor d.size).toByte(),0xF1.toByte(),0x91.toByte())+d
        return b+ProtokolMini.suma(b)
    }
    @Test fun ramki(){
        assertEquals("81 91 F1 81 84",ProtokolMini.hex(ProtokolMini.ramka(ProtokolMini.start())))
        assertEquals(24,ProtokolMini.ramka(ProtokolMini.definicja()).size)
        assertEquals("94 91 F1 2C 02 F3 00 41 00 00 25 C8 02 00 00 22 64 04 00 00 22 68 04 7F",ProtokolMini.hex(ProtokolMini.ramka(ProtokolMini.definicja())))
        assertFalse(ProtokolMini.dozwolone(byteArrayOf(0x2E,0,0)))
        for(i in ProtokolMini.definicja().indices){val b=ProtokolMini.definicja();b[i]=(b[i].toInt() xor 1).toByte();assertFalse(ProtokolMini.dozwolone(b))}
    }
    @Test fun pomiary(){
        val b=ProtokolMini.bajty("62 F3 00 FF FE 00 00 35 E8 00 00 02 48")
        val p=ProtokolMini.pomiar(b)!!
        assertEquals(13.8,p.napiecie!!,0.000001);assertEquals(60.0625,p.temperatura!!,0.000001)
        assertEquals(65534,p.czas);assertEquals(5,ProtokolMini.delta_czasu(p.czas,3))
        assertNull(ProtokolMini.pomiar(b.copyOf(12)));assertNull(ProtokolMini.pomiar(b.copyOf(16)))
        b[2]=3;assertNull(ProtokolMini.pomiar(b))
    }
    @Test fun fragmenty_i_echo(){
        val d=ProtokolMini.bajty("62 F3 00 00 01 00 00 35 E8 00 00 02 48")
        val s=ProtokolMini.bajty("7F F1 91 00 00")+ProtokolMini.ramka(ProtokolMini.odczyt())+rx(d)
        for(i in 0..s.size)for(j in i..s.size){
            val p=ProtokolMini.Odbior(ProtokolMini.odczyt())
            val wynik=p.dodaj(s.copyOfRange(0,i))+p.dodaj(s.copyOfRange(i,j))+p.dodaj(s.copyOfRange(j,s.size))
            assertEquals(1,wynik.size);assertArrayEquals(d,wynik.single())
        }
        val z=rx(d);z[z.lastIndex]=(z.last()+1).toByte()
        assertTrue(ProtokolMini.Odbior(ProtokolMini.odczyt()).dodaj(z).isEmpty())
    }
    @Test fun pending_i_ack(){
        val p=ProtokolMini.Odbior(ProtokolMini.definicja())
        val n=ProtokolMini.bajty("7F 2C 78");val a=ProtokolMini.bajty("6C 02 F3 00")
        assertArrayEquals(n,p.dodaj(rx(n)).single())
        assertTrue(p.dodaj(byteArrayOf()).isEmpty())
        assertArrayEquals(a,p.dodaj(rx(a)).single())
        assertTrue(p.dodaj(rx(ProtokolMini.bajty("6C 02 F3 03"))).isEmpty())
        assertTrue(ProtokolMini.skrocony_ack(ProtokolMini.bajty("6C 02")))
    }
    @Test fun rzeczywista_odpowiedz_424(){
        val s=ProtokolMini.bajty("94 91 F1 2C 02 F3 00 41 00 00 25 C8 02 00 00 22 64 04 00 00 22 68 04 7F 84 F1 91 6C 02 F3 02 69")
        val ack=ProtokolMini.bajty("6C 02 F3 02")
        assertEquals(32,s.size)
        assertArrayEquals(ProtokolMini.ramka(ProtokolMini.definicja()),s.copyOfRange(0,24))
        for(i in 0..s.size)for(j in i..s.size){
            val odb=ProtokolMini.Odbior(ProtokolMini.definicja())
            val wynik=odb.dodaj(s.copyOfRange(0,i))+odb.dodaj(s.copyOfRange(i,j))+odb.dodaj(s.copyOfRange(j,s.size))
            assertEquals(1,wynik.size)
            assertArrayEquals(ack,wynik.single())
            assertTrue(ProtokolMini.zezwol_na_odczyt(wynik.single(),13))
        }
        val z=s.copyOf();z[z.lastIndex]=(z.last().toInt() xor 1).toByte()
        assertTrue(ProtokolMini.Odbior(ProtokolMini.definicja()).dodaj(z).isEmpty())
        assertArrayEquals(ProtokolMini.bajty("22 F3 00"),ProtokolMini.odczyt())
        for(i in 0..255){
            val d=byteArrayOf(0x6C,2,0xF3.toByte(),i.toByte())
            assertEquals(i==0||i==2,ProtokolMini.pelny_ack(d))
        }
        assertFalse(ProtokolMini.zezwol_na_odczyt(ProtokolMini.bajty("6C 02"),null))
        assertFalse(ProtokolMini.zezwol_na_odczyt(ProtokolMini.bajty("6C 02"),10))
        assertTrue(ProtokolMini.zezwol_na_odczyt(ProtokolMini.bajty("6C 02"),13))
        assertTrue(ProtokolMini.zezwol_na_odczyt(ack,null))
    }
    @Test fun identyfikacja(){
        val b=ByteArray(111);ProtokolMini.bajty("62 FD 80").copyInto(b)
        "DE817020".toByteArray().copyInto(b,3);"S32AA102020".toByteArray().copyInto(b,27);"D08".toByteArray().copyInto(b,40)
        assertTrue(ProtokolMini.zgodny_ecu(b));b[40]=0;assertFalse(ProtokolMini.zgodny_ecu(b))
        assertTrue(ProtokolMini.zgodny_typ(ProtokolMini.bajty("C1 6B 8E")))
        assertFalse(ProtokolMini.zgodny_typ(ProtokolMini.bajty("C1 6B 71")))
    }
}
