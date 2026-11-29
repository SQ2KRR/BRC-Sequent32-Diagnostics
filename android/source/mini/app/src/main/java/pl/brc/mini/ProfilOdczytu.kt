package pl.brc.mini
data class Tozsamosc(val sprzet:String,val firmware:String)
object IdentyfikacjaEcu{
    fun odczytaj(d:ByteArray):Tozsamosc?{
        if(d.size<101||!d.copyOfRange(0,3).contentEquals(ProtokolMini.bajty("62 FD 80")))return null
        fun pole(a:Int,b:Int)=d.copyOfRange(a,b).toString(Charsets.US_ASCII).trim(' ','\u0000')
        val hw=pole(3,11);val fw=pole(27,32)+pole(32,35)+pole(35,38)+pole(40,46)
        if(!hw.matches(Regex("[A-Z0-9]{8}"))||!fw.matches(Regex("[A-Z0-9]{14}")))return null
        return Tozsamosc(hw,fw)
    }
}
data class DefinicjaProfilu(val pole:Pole,val symbol:String)
data class ProfilOdczytu(val id:Tozsamosc,val opis:String,val skrot:String?,val rekordy:Int,val kandydaci:Int,val definicje:List<DefinicjaProfilu>){
    val d08 get()=id==Tozsamosc(ProtokolMini.SPRZET,ProtokolMini.FIRMWARE)
    fun plan():List<Grupa>{
        val z=definicje.singleOrNull{it.symbol=="Timems"&&it.pole.bajty==2&&!it.pole.znak&&it.pole.jednostka=="ms"&&it.pole.gain==1.0&&it.pole.offset==0.0&&!it.pole.kwadrat}?.pole?:return emptyList()
        val p=definicje.filter{it.pole.id!=z.id}.map{it.pole}
        if(p.size<2||p.map{it.id}.distinct().size!=p.size)return emptyList()
        val wybrane=p.take(71)
        val id_led=listOf("DatiACommutatore","BlinkACommutatore").mapNotNull{s->definicje.singleOrNull{it.symbol==s}?.pole?.id}
        // D07: najwcześniejszy odczyt masek, bez utraty pozostałych zmiennych.
        if(id==Tozsamosc("DE817025","S32AA107025D07")&&id_led.size==2&&id_led.distinct().size==2){
            val led=id_led.mapNotNull{i->wybrane.singleOrNull{it.id==i&&it.bajty==1&&!it.znak&&it.gain==1.0&&it.offset==0.0&&!it.kwadrat}}
            if(led.size==2&&wybrane.take(2).none{it.id in id_led}){
                val pierwsza=wybrane.take(2)+led
                return (listOf(pierwsza)+wybrane.filter{p->pierwsza.none{it.id==p.id}}.chunked(23)).mapIndexed{i,lista->Grupa(i,lista,z)}
            }
        }
        val razem=PlanKontrolek.razem(wybrane,2,id_led)
        return (listOf(razem.take(2))+razem.drop(2).chunked(23)).mapIndexed{i,lista->Grupa(i,lista,z)}
    }
    fun pola():List<Pole> = if(d08)katalog_d08.filter{it.id!=24}else plan().flatMap{it.pola}
    fun glowne():List<Int>{
        val symbole=listOf("Rpm_UI","P1","Map_UI","DeltaP","TGAS","TH2O","TotTonInjB","TotTonInjG","ALIMVBAT","LivelloGas","STATUSAlim","LAMBDA1")
        val dostepne=pola().map{it.id}.toSet()
        return symbole.mapNotNull{s->definicje.singleOrNull{it.symbol==s}?.pole?.id?.takeIf{it in dostepne}}
    }
}
