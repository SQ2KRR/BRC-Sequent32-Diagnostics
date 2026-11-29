package pl.brc.mini

/** SwitchFuel MD612/672, FieldRVA stary 1260F/12642, nowy 29228/292C8.
 * Żądanie benzyny true -> 00, gazu false -> 01. Nie jest to zmiana kalibracji.
 * ACK 6E FD CE jest oczekiwanym formatem 14229, nie fizycznie potwierdzonym. */
object PoleceniePaliwa {
    fun zadanie(benzyna:Boolean)=ProtokolMini.bajty(if(benzyna)"2E FD CE 00" else "2E FD CE 01")
    fun dozwolone(d:ByteArray)=d.contentEquals(zadanie(true))||d.contentEquals(zadanie(false))
    fun profil(id:Tozsamosc)=id==Tozsamosc("DE817020","S32AA102020D08")||id==Tozsamosc("DE817025","S32AA107025D07")
    fun ack(d:ByteArray)=d.contentEquals(ProtokolMini.bajty("6E FD CE"))
    /** Jedna komenda i rozstrzyganie pełnych obwiedni, bez skanowania ich wnętrza. */
    class Odbior(private val zadanie:ByteArray){
        init{require(dozwolone(zadanie))}
        private var bufor=byteArrayOf()
        val surowe get()=bufor.copyOf()
        fun dodaj(b:ByteArray):List<ByteArray>{
            require(bufor.size+b.size<=8192){"Nadmiar bajtów odpowiedzi FDCE"}
            bufor+=b
            return przetworz(bufor)
        }
        private var poz=0
        private var blad=false
        private fun przetworz(bufor:ByteArray):List<ByteArray>{
            val wynik=mutableListOf<ByteArray>()
            while(!blad&&bufor.size-poz>=4){
                val h=bufor[poz].toInt() and 255
                val n=h and 127
                if(h and 128==0||n==0){blad=true;break}
                if(bufor.size-poz<n+4)break
                val r=bufor.copyOfRange(poz,poz+n+4)
                poz+=r.size
                if(ProtokolMini.suma(r.copyOfRange(0,r.lastIndex))!=r.last()){blad=true;break}
                val d=r.copyOfRange(3,r.lastIndex)
                val adres= r[1]==0xF1.toByte()&&r[2]==0x91.toByte()
                if(adres&&(ack(d)||(d.size==3&&d[0]==0x7F.toByte()&&d[1]==0x2E.toByte())))wynik.add(d)
                else if(!adres&&(!r.contentEquals(ProtokolMini.ramka(zadanie,::dozwolone)))){blad=true;break}
            }
            return if(blad)emptyList()else wynik
        }
    }
}
