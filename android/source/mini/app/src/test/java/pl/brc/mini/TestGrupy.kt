package pl.brc.mini
import org.junit.Assert.*
import org.junit.Test
class TestGrupy{
 @Test fun katalog(){
   val g=GrupyD08.grupy
   assertEquals(listOf(10,23,23),g.map{it.pola.size})
   assertEquals(56,GrupyD08.pola.map{it.id}.distinct().size)
   assertEquals("2C 02 F3 00 41 00 00 25 C8 02 00 00 22 64 04 00 00 22 68 04",ProtokolMini.hex(ProtokolMini.definicja()))
   for(x in g){
      assertTrue(x.dlugosc<=123)
      assertTrue(ProtokolMini.dozwolone(x.definicja()))
      assertEquals(10+5*x.pola.size,x.definicja().size)
      val d=ByteArray(x.dlugosc+3)
      d[0]=0x62;d[1]=0xF3.toByte();d[2]=x.numer.toByte();d[4]=10
      assertEquals(x.pola.size,x.pomiar(d)!!.pola.size)
      assertNull(x.pomiar(d.copyOf(d.size-1)))
      d[2]=0;assertNull(x.pomiar(d))
      for(i in x.definicja().indices){
         val b=x.definicja();b[i]=(b[i].toInt() xor 0x80).toByte()
         assertFalse(ProtokolMini.dozwolone(b))
      }
   }
 }
 @Test fun skale(){
   val t=katalog_d08.single{it.id==8};assertEquals(60.0625,t.fizyczna(584)!!,1e-8)
   val v=katalog_d08.single{it.id==18};assertEquals(13.8,v.fizyczna(13800)!!,1e-8)
   val c=katalog_d08.single{it.id==12};assertEquals(12.34,c.fizyczna(1234)!!,1e-8)
   val s=katalog_d08.single{it.id==4};assertEquals(-1L,s.surowa(byteArrayOf(-1),0))
 }
}
