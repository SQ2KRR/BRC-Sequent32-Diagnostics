package pl.brc.mini

/** Jawne typy i skale katalogu D08. Nowe wskazania są modelowe. */
data class Pole(val id:Int,val nazwa:String,val adres:Int,val bajty:Int,val znak:Boolean,
    val jednostka:String,val gain:Double,val offset:Double,val kwadrat:Boolean){
    fun surowa(d:ByteArray,p:Int):Long{
        require(p>=0&&p+bajty<=d.size)
        var v=0L
        repeat(bajty){v=(v shl 8) or (d[p+it].toLong() and 255)}
        if(znak && (v and (1L shl (bajty*8-1)))!=0L)v-=1L shl (bajty*8)
        return v
    }
    fun fizyczna(x:Long):Double? {
        val v=x.toDouble()
        return ((if(kwadrat)v*v else v)*gain+offset).takeIf{it.isFinite()}
    }
}
data class Wartosc(val pole:Pole,val raw:Long,val fizyczna:Double?)
data class ProbkaGrupy(val czas:Int,val pola:List<Wartosc>)
data class Grupa(val numer:Int,val pola:List<Pole>,val zegar:Pole=katalog_d08.single{it.id==24}){
    val dlugosc=2+pola.sumOf{it.bajty}
    fun definicja():ByteArray {
        require(numer in 0..3&&pola.size in 1..23&&dlugosc<=123)
        return byteArrayOf(0x2C,2,0xF3.toByte(),numer.toByte(),0x41)+(listOf(zegar)+pola).flatMap{
            listOf((it.adres ushr 24).toByte(),(it.adres ushr 16).toByte(),(it.adres ushr 8).toByte(),it.adres.toByte(),it.bajty.toByte())
        }.toByteArray()
    }
    fun odczyt()=byteArrayOf(0x22,0xF3.toByte(),numer.toByte())
    fun ack(d:ByteArray)=d.size==4&&d[0]==0x6C.toByte()&&d[1]==2.toByte()&&d[2]==0xF3.toByte()&&
        (d[3].toInt() and 255) in setOf(0,numer,pola.size,2)
    fun pomiar(d:ByteArray):ProbkaGrupy?{
        if(d.size!=dlugosc+3||!d.copyOfRange(0,3).contentEquals(byteArrayOf(0x62,0xF3.toByte(),numer.toByte())))return null
        var poz=5
        val czas=((d[3].toInt() and 255) shl 8) or (d[4].toInt() and 255)
        return ProbkaGrupy(czas,pola.map{p->
            val x=p.surowa(d,poz);poz+=p.bajty
            Wartosc(p,x,p.fizyczna(x))
        })
    }
}
object GrupyD08{
    val grupy:List<Grupa> by lazy{
        check(katalog_d08.size==59&&katalog_d08.map{it.id}.distinct().size==59)
        val reszta=katalog_d08.filter{it.id !in setOf(24,18,8)}
        val priorytet=listOf(4,5,96,97,11,14,6,7,29,9)
        val pierwsza=priorytet.map{id->reszta.single{it.id==id}}
        (listOf(pierwsza)+reszta.filter{it.id !in priorytet}.chunked(23)).mapIndexed{i,p->Grupa(i+1,p)}.also{check(it.size==3&&it.all{g->g.dlugosc<=123})}
    }
    val pola get()=grupy.flatMap{it.pola}
    fun dozwolone(d:ByteArray)=grupy.any{d.contentEquals(it.definicja())||d.contentEquals(it.odczyt())}
    fun ack(zadanie:ByteArray,d:ByteArray)=grupy.any{zadanie.contentEquals(it.definicja())&&it.ack(d)}
}
