package pl.brc.mini
data class Punkt(val ms:Long,val ecu:Int,val wartosc:Double?,val raw:Long)
class HistoriaPomiarow(private val limit:Int=600,private val okres:Long=120000){
    init{require(limit>0&&okres>0)}
    private val dane=mutableMapOf<Int,ArrayDeque<Punkt>>()
    fun dodaj(id:Int,p:Punkt){
        val q=dane.getOrPut(id){ArrayDeque()}
        if(q.lastOrNull()?.let{p.ms<it.ms}==true)return
        q.addLast(p)
        while(q.size>limit||q.first().ms<p.ms-okres)q.removeFirst()
    }
    fun ostatni(id:Int)=dane[id]?.lastOrNull()
    fun aktualny(id:Int,teraz:Long)=ostatni(id)?.takeIf{teraz-it.ms in 0..(if(id==18||id==8)3500L else 12000L)}
    fun okno(id:Int,koniec:Long,dlugosc:Long)=dane[id].orEmpty().filter{it.ms in koniec-dlugosc..koniec}
    fun wyczysc(){dane.clear()}
    fun csv(pola:List<Pole>,teraz:Long):String=buildString{
        appendLine("czas_telefonu_ms;czas_ecu_mod65536_ms;id;jednostka;wartosc;raw")
        val wiersze=pola.flatMap{p->okno(p.id,teraz,okres).map{p to it}}.sortedBy{it.second.ms}
        val start=wiersze.firstOrNull()?.second?.ms?:0
        for((p,w) in wiersze)appendLine((w.ms-start).toString()+";"+w.ecu+";"+p.id+";"+p.jednostka.replace(";"," ")+";"+(w.wartosc?.toString()?:"")+";"+w.raw)
    }
}
