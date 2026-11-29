package pl.brc.mini
import android.bluetooth.BluetoothDevice
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

/** Dane sesji należą do usługi, nie do okna. Wszystkie zmiany na głównym wątku. */
internal object StanSesji{
    private val zegar=Handler(Looper.getMainLooper())
    var polaczenie:Polaczenie?=null
        private set
    private var wznawianie=false
    val aktywna get()=polaczenie!=null||wznawianie
    private var od_ms=0L
    var generacja=0
        private set
    private var token=0
    var ident:Tozsamosc?=null
        private set
    var profil:ProfilOdczytu?=null
        private set
    var stan="Wybierz sparowany adapter Bluetooth"
        private set
    var tekst_polecenia=""
        private set
    private var zniknie_polecenie_ms=0L
    private var ostatni_ms=0L
    private var byly_pomiary=false
    private var tekst_grup="Oczekiwanie na ECU"
    val historia=HistoriaPomiarow()
    private val poczatek_dziennika=ArrayList<String>()
    private val dziennik=ArrayDeque<String>()
    private var pominiete=0
    private var liczba_profili="—"
    private fun zapisz(s:String){
        val w=SystemClock.elapsedRealtime().toString()+" "+s
        if(poczatek_dziennika.size<120){poczatek_dziennika.add(w);return}
        if(dziennik.size>=600){dziennik.removeFirst();pominiete++};dziennik.addLast(w)
    }
    fun log_ekranu(s:String){if(aktywna)zapisz(s)}
    fun aktualny(id:Int,teraz:Long)=if(polaczenie!=null&&byly_pomiary)historia.aktualny(id,teraz)?.takeIf{it.ms>=od_ms}else null
    fun raport()=(listOf("BRC Android 32 0.7.6","ECU: "+(ident?.sprzet?:"—")+" / "+(ident?.firmware?:"—"),"Opis katalogowy: "+(profil?.opis?:"—"),"Profil: "+(profil?.skrot?:"—"),"Baza: "+liczba_profili,"Pola w planie: "+(profil?.pola()?.size?:0),"Stan grup: "+tekst_grup)+poczatek_dziennika+listOf("Pominięte wpisy: "+pominiete)+dziennik).joinToString("\n")
    fun komunikat(s:String){if(!aktywna)stan=s}
    fun stan_aktualny(teraz:Long)=if(polaczenie!=null&&ostatni_ms!=0L&&teraz-ostatni_ms>3500)"Brak aktualnej próbki F300" else stan
    fun komunikat_paliwa(teraz:Long)=if(zniknie_polecenie_ms!=0L&&teraz>=zniknie_polecenie_ms)"" else tekst_polecenia
    fun zlec_paliwo(benzyna:Boolean):Boolean{
        val s=polaczenie?:return false
        if(!s.zlec_paliwo(benzyna))return false
        tekst_polecenia="Przełączanie…";zniknie_polecenie_ms=0
        return true
    }
    fun zakoncz(powod:String){
        token++;polaczenie?.stop();polaczenie=null;wznawianie=false
        tekst_polecenia="";zniknie_polecenie_ms=0;ostatni_ms=0;byly_pomiary=false;stan=powod
    }
    fun oczekuj_na_wznowienie(){wznawianie=true;stan="Łączenie Bluetooth…";zapisz("Ponowne połączenie")}
    fun rozpocznij(kontekst:Context,d:BluetoothDevice,wznowienie:Boolean=false,koniec:(Boolean,String)->Unit){
        if(polaczenie!=null)return
        zakoncz("Łączenie Bluetooth…")
        od_ms=SystemClock.elapsedRealtime()
        if(!wznowienie){
            generacja++
            historia.wyczysc();ident=null;profil=null
            poczatek_dziennika.clear();dziennik.clear();pominiete=0
        }
        tekst_grup="Sprawdzam grupy pomiarowe"
        zapisz("BRC Android 32 0.7.6 | F300–F303")
        val baza=BazaProfili(kontekst.applicationContext)
        liczba_profili=baza.liczba.toString()+" / "+baza.z_profilem
        val t=token
        fun wykonaj(akcja:()->Unit){zegar.post{if(token==t)akcja()}}
        val p=Polaczenie(d,baza,
            {id,p->wykonaj{if(ident!=null&&ident!=id){historia.wyczysc();generacja++};ident=id;profil=p;zapisz("PROFIL "+id.firmware+" "+(p?.skrot?:"brak"))}},
            {s->wykonaj{stan=s;zapisz(s)}},
            {s->wykonaj{zapisz(s)}},
            {p->wykonaj{
                val teraz=SystemClock.elapsedRealtime();ostatni_ms=teraz;byly_pomiary=true
                historia.dodaj(18,Punkt(teraz,p.czas,p.napiecie,p.raw_v))
                historia.dodaj(8,Punkt(teraz,p.czas,p.temperatura,p.raw_t.toLong()))
                stan="Połączono z ECU"
                zapisz("RAW: VBAT="+p.raw_v+"; TH2O="+p.raw_t+"; zegar="+p.czas)
            }},
            {w->wykonaj{
                val teraz=SystemClock.elapsedRealtime();byly_pomiary=true
                for(p in w.pola)historia.dodaj(p.pole.id,Punkt(teraz,w.czas,p.fizyczna,p.raw))
                zapisz("GRUPA czas="+w.czas+" "+w.pola.joinToString(" "){it.pole.id.toString()+"="+it.raw})
            }},
            {s->wykonaj{if(tekst_grup!=s){tekst_grup=s;zapisz(s)}}},
            {s->wykonaj{tekst_polecenia=Komunikaty.paliwo(s);zniknie_polecenie_ms=SystemClock.elapsedRealtime()+4000;zapisz(s)}},
            {s->wykonaj{zapisz(s);val byly=byly_pomiary;zakoncz(Komunikaty.koniec(s,byly));koniec(byly,s)}})
        polaczenie=p;wznawianie=false;p.start()
    }
}
