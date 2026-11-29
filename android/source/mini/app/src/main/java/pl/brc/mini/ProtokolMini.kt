package pl.brc.mini
import java.util.Locale

/** Typ 1 (C1 6B 8E), D08. MOB02-03, MOB03-01/06, MOB04-02/04.
 * Plan tylko zegar, VBAT i TH2O. Skale z profilu D08; odbiór fizyczny otwarty. */
object ProtokolMini {
    const val FIRMWARE = "S32AA102020D08"
    const val SPRZET = "DE817020"
    const val DANE_B = 10
    fun hex(b:ByteArray)=b.joinToString(" "){"%02X".format(Locale.ROOT,it.toInt() and 255)}
    fun bajty(s:String)=s.split(" ").map{it.toInt(16).toByte()}.toByteArray()
    fun start()=bajty("81")
    fun identyfikacja()=bajty("22 FD 80")
    // Timems 0x25C8/2; ALIMVBAT 0x2264/4; TH2O 0x2268/4. MSB_FIRST.
    fun definicja()=bajty("2C 02 F3 00 41 00 00 25 C8 02 00 00 22 64 04 00 00 22 68 04")
    fun odczyt()=bajty("22 F3 00")
    fun dozwolone(d:ByteArray)=listOf(start(),identyfikacja(),definicja(),odczyt()).any{d.contentEquals(it)}||GrupyD08.dozwolone(d)
    fun suma(b:ByteArray)=b.sumOf{it.toInt() and 255}.toByte()
    fun ramka(d:ByteArray,zezwolenie:(ByteArray)->Boolean=::dozwolone):ByteArray{
        require(zezwolenie(d)&&d.size in 1..127)
        val b=byteArrayOf((128 xor d.size).toByte(),0x91.toByte(),0xF1.toByte())+d
        return b+suma(b)
    }
    fun zgodny_typ(d:ByteArray)=d.size>=3&&d[0]==0xC1.toByte()&&
        ((d[1]==0x6B.toByte()||d[1]==0xE9.toByte())&&d[2]==0x8E.toByte())
    fun zgodny_ecu(d:ByteArray):Boolean{
        if(d.size<101||!d.copyOfRange(0,3).contentEquals(bajty("62 FD 80")))return false
        fun tekst(a:Int,b:Int)=d.copyOfRange(a,b).toString(Charsets.US_ASCII).trim(' ','\u0000')
        return tekst(3,11)==SPRZET && tekst(27,32)+tekst(32,35)+tekst(35,38)+tekst(40,46)==FIRMWARE
    }
    /** 6C 02 F3 02 rzeczywiście odebrane po definicji F300.
     * 02 może być liczbą parametrów lub innym polem statusu; nie zmieniamy
     * DID odczytu na tej podstawie. Oryginał czyta grupę według żądania (MOB05-04).
     * Dopuszczamy tylko zaobserwowany wariant i poprzednio przewidywany wariant. */
    fun pelny_ack(d:ByteArray)=d.contentEquals(bajty("6C 02 F3 00"))||d.contentEquals(bajty("6C 02 F3 02"))
    fun zezwol_na_odczyt(ack:ByteArray,stara_dlugosc:Int?)=
        pelny_ack(ack)||(skrocony_ack(ack)&&stara_dlugosc!=null&&stara_dlugosc!=DANE_B)
    fun skrocony_ack(d:ByteArray)=d.contentEquals(bajty("6C 02"))
    data class Pomiar(val napiecie:Double?,val temperatura:Double?,val raw_v:Long,val raw_t:Int,val czas:Int)
    fun pomiar(d:ByteArray):Pomiar?{
        if(d.size!=DANE_B+3||!d.copyOfRange(0,3).contentEquals(bajty("62 F3 00")))return null
        fun u32(i:Int):Long=(i until i+4).fold(0L){a,k->(a shl 8) or (d[k].toLong() and 255)}
        val v=u32(5);val t=u32(9).toInt()
        val czas=((d[3].toInt() and 255) shl 8) or (d[4].toInt() and 255)
        return Pomiar((v/1000.0).takeIf{it in 0.0..32.0},(t.toDouble()*t/1024.0-273.0).takeIf{it in -60.0..180.0},v,t,czas)
    }
    fun delta_czasu(a:Int,b:Int)=(b-a) and 65535
    /** Odbiór w kontekście pojedynczego żądania. Skanowanie nie czeka na
     * przypadkowy fałszywy nagłówek; każdy pełny kandydat zwracany raz.
     * Echo rozróżniamy po adresie; sumę i usługę sprawdzamy niezależnie. */
    class Odbior(private val zadanie:ByteArray,private val ack_profil:((ByteArray)->Boolean)?=null){
        private var bufor=byteArrayOf()
        private val zwrocone=HashSet<Int>()
        val surowe get()=bufor.copyOf()
        fun dodaj(b:ByteArray):List<ByteArray>{
            require(bufor.size+b.size<=8192){"Nadmiar bajtów odpowiedzi"}
            bufor+=b
            val wynik=mutableListOf<ByteArray>()
            for(i in 0 until maxOf(0,bufor.size-3)){
                if(i in zwrocone||bufor[i+1]!=0xF1.toByte()||bufor[i+2]!=0x91.toByte())continue
                val n=(bufor[i].toInt() and 255) xor 128
                if(n==0||i+n+4>bufor.size)continue
                val r=bufor.copyOfRange(i,i+n+4)
                if(suma(r.copyOfRange(0,r.lastIndex))!=r.last())continue
                val d=r.copyOfRange(3,r.lastIndex)
                if(d.size==3&&d[0]==0x7F.toByte()&&d[1]==zadanie[0]){
                    zwrocone.add(i);wynik.add(d);continue
                }
                val sid=zadanie[0].toInt() and 255
                if((d[0].toInt() and 255)!=sid+64)continue
                val pasuje=when(sid){
                    0x81->d.size>=3
                    0x22->d.size>=3&&d[1]==zadanie[1]&&d[2]==zadanie[2]
                    0x2C->ack_profil?.invoke(d) ?: (if(zadanie.contentEquals(definicja()))pelny_ack(d)||skrocony_ack(d) else GrupyD08.ack(zadanie,d))
                    else->false
                }
                if(pasuje){zwrocone.add(i);wynik.add(d)}
            }
            return wynik
        }
    }
}
