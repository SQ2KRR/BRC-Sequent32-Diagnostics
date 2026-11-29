package pl.brc.mini
import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.os.SystemClock
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean

internal class Polaczenie(private val urzadzenie:BluetoothDevice,private val baza:BazaProfili,private val profil:(Tozsamosc,ProfilOdczytu?)->Unit,private val status:(String)->Unit,private val log:(String)->Unit,
    private val pomiar:(ProtokolMini.Pomiar)->Unit,private val grupa:(ProbkaGrupy)->Unit,private val stan_grup:(String)->Unit,private val wynik_paliwa:(String)->Unit,private val koniec:(String)->Unit){
    private class OdpowiedzUjemna(val nrc:Int):Exception("NRC %02X".format(nrc))
    private class BrakOdpowiedzi(val liczba_rx:Int,opis:String):Exception(opis)
    private val anulowano=AtomicBoolean(false)
    private data class Zlecenie(val benzyna:Boolean,val ms:Long)
    private val kolejka=java.util.concurrent.atomic.AtomicReference<Zlecenie?>(null)
    private val zajete=AtomicBoolean(false)
    fun polecenie_oczekuje()=zajete.get()
    fun zlec_paliwo(benzyna:Boolean):Boolean{
        if(anulowano.get()||!zajete.compareAndSet(false,true))return false
        kolejka.set(Zlecenie(benzyna,SystemClock.elapsedRealtime()))
        return true
    }
    fun anuluj_polecenie(){if(kolejka.getAndSet(null)!=null)zajete.set(false)}
    @Volatile private var socket:BluetoothSocket?=null
    @Volatile private var watek:Thread?=null
    fun stop(){anulowano.set(true);anuluj_polecenie();watek?.interrupt();val s=socket;Thread{runCatching{s?.close()}}.start()}
    @SuppressLint("MissingPermission")
    fun start(){
        val pracownik=Thread{
            var etap="Bluetooth"
            try{
                fun otworz(proba:Int,stabilizacja:Long):BluetoothSocket{
                    check(!anulowano.get())
                    etap="Bluetooth"
                    val s=urzadzenie.createRfcommSocketToServiceRecord(UUID.fromString("00001101-0000-1000-8000-00805F9B34FB"))
                    socket=s
                    check(!anulowano.get())
                    val t=SystemClock.elapsedRealtime()
                    s.connect()
                    log("SPP próba "+proba+" połączono po "+(SystemClock.elapsedRealtime()-t)+" ms; stabilizacja "+stabilizacja+" ms")
                    status("Bluetooth połączony — nawiązuję sesję ECU")
                    Thread.sleep(stabilizacja)
                    check(!anulowano.get())
                    return s
                }
                var s=otworz(1,InicjalizacjaKLine.PIERWSZA_STABILIZACJA_MS)
                var wej=s.inputStream;var wyj=s.outputStream
                var plan:List<Grupa>?=null
                fun zapytaj(nazwa:String,d:ByteArray,paliwo:Boolean=false):ByteArray{
                    etap=nazwa;if(!paliwo&&!nazwa.startsWith("Odczyt F3")&&!nazwa.startsWith("Rozszerzenie"))status(nazwa)
                    check(!anulowano.get())
                    val b=ByteArray(512)
                    val granica=SystemClock.elapsedRealtime()+200
                    while(wej.available()>0&&SystemClock.elapsedRealtime()<granica&&!anulowano.get()){
                        val n=wej.read(b,0,minOf(b.size,wej.available()));if(n<=0)break
                        log("RX przed TX "+ProtokolMini.hex(b.copyOf(n)))
                    }
                    val lokalny=plan
                    val definicja=lokalny?.singleOrNull{d.contentEquals(it.definicja())}
                    val ack:((ByteArray)->Boolean)?=definicja?.let{g->{v:ByteArray->g.ack(v)}}
                    val odb=if(!paliwo)ProtokolMini.Odbior(d,ack)else null
                    val odb_paliwa=if(paliwo)PoleceniePaliwa.Odbior(d)else null
                    fun surowe()=odb?.surowe?:checkNotNull(odb_paliwa).surowe
                    fun dodaj(bajty:ByteArray)=odb?.dodaj(bajty)?:checkNotNull(odb_paliwa).dodaj(bajty)
                    val tx=if(paliwo)ProtokolMini.ramka(d,PoleceniePaliwa::dozwolone) else if(lokalny==null)ProtokolMini.ramka(d) else ProtokolMini.ramka(d){q->lokalny.any{q.contentEquals(it.definicja())||q.contentEquals(it.odczyt())}};log("TX "+ProtokolMini.hex(tx));wyj.write(tx);wyj.flush()
                    val poczatek=SystemClock.elapsedRealtime()
                    var termin=poczatek+InicjalizacjaKLine.LIMIT_RX_MS
                    var pending=0
                    val pozytywne=mutableListOf<ByteArray>()
                    var ostatni_rx=poczatek
                    while(!anulowano.get()&&SystemClock.elapsedRealtime()<termin){
                        val ile=wej.available()
                        if(ile<=0){
                            if(pozytywne.isNotEmpty()&&SystemClock.elapsedRealtime()-ostatni_rx>=40){
                                log("RX "+ProtokolMini.hex(surowe()))
                                if(pozytywne.size!=1)error("Niejednoznaczna odpowiedź")
                                Thread.sleep(30)
                                return pozytywne.single()
                            }
                            Thread.sleep(5);continue
                        }
                        val n=wej.read(b,0,minOf(ile,b.size));if(n<0)error("Koniec strumienia");if(n==0)continue
                        ostatni_rx=SystemClock.elapsedRealtime()
                        for(r in dodaj(b.copyOf(n))){
                            if(r[0]==0x7F.toByte()){
                                if(r[2]!=0x78.toByte()){log("RX "+ProtokolMini.hex(surowe()));throw OdpowiedzUjemna(r[2].toInt() and 255)}
                                if(++pending>2)error("Zbyt wiele odpowiedzi oczekujących NRC 78")
                                termin=minOf(poczatek+10000,ostatni_rx+5000)
                            } else if(pozytywne.none{it.contentEquals(r)})pozytywne.add(r)
                        }
                    }
                    log("RX "+ProtokolMini.hex(surowe()))
                    throw BrakOdpowiedzi(surowe().size,"Brak jednoznacznej odpowiedzi ECU ("+surowe().size+" B)"+if(d.contentEquals(ProtokolMini.definicja()))". Sprawdź, czy adapter przekazuje definicję 2C." else "")
                }
                val start=ProtokolMini.start()
                val odpowiedz_start=try{
                    zapytaj("1/5 Inicjalizacja K-Line",start)
                }catch(e:BrakOdpowiedzi){
                    if(!InicjalizacjaKLine.ponow(1,start,e.liczba_rx,anulowano.get()))throw e
                    log("Inicjalizacja: 0 B; zamykam SPP przed jedną nową próbą")
                    status("1/5 Ponowne połączenie Bluetooth")
                    s.close();socket=null
                    Thread.sleep(InicjalizacjaKLine.PRZERWA_SPP_MS)
                    s=otworz(2,InicjalizacjaKLine.DRUGA_STABILIZACJA_MS)
                    wej=s.inputStream;wyj=s.outputStream
                    zapytaj("1/5 Inicjalizacja K-Line (próba 2)",start)
                }
                check(ProtokolMini.zgodny_typ(odpowiedz_start)){"Niezgodny typ protokołu (oczekiwano 14229 typ 1)"}
                val surowe_id=zapytaj("2/5 Identyfikacja ECU",ProtokolMini.identyfikacja())
                val id=IdentyfikacjaEcu.odczytaj(surowe_id)?:error("Niezgodny format identyfikacji")
                val dobrany=baza.dobierz(id)
                profil(id,dobrany)
                check(dobrany!=null&&dobrany.skrot!=null){"Brak dokładnego profilu dla "+id.sprzet+" / "+id.firmware}
                status("Rozpoznano "+id.firmware)
                var ostatni_stan_ms:Long?=null
                fun publikuj_grupe(w:ProbkaGrupy){
                    val p=w.pola.singleOrNull{it.pole.id==4&&it.pole.bajty==1&&it.pole.znak}
                    if(p!=null&&dobrany.definicje.any{it.pole.id==4&&it.symbol=="Commutatore"&&it.pole.adres==p.pole.adres})
                        ostatni_stan_ms=SystemClock.elapsedRealtime()
                    grupa(w)
                }
                fun obsluz_paliwo(){
                    val z=kolejka.getAndSet(null)?:return
                    try{
                        val teraz=SystemClock.elapsedRealtime()
                        if(!PoleceniePaliwa.profil(id)||teraz-z.ms !in 0..5000L||
                            ostatni_stan_ms?.let{teraz-it in 0..12000L}!=true||anulowano.get()){
                            wynik_paliwa("Nie wysłano: brak aktualnego stanu lub upłynął czas");return
                        }
                        val ack=zapytaj("FDCE",PoleceniePaliwa.zadanie(z.benzyna),true)
                        check(PoleceniePaliwa.ack(ack))
                        wynik_paliwa("ACK FDCE odebrany — sprawdź stan paliwa")
                    }catch(e:Exception){
                        if(anulowano.get())throw e
                        wynik_paliwa("FDCE bez potwierdzenia — "+(e.message?:"błąd")+". Nie ponawiano.")
                    }finally{zajete.set(false)}
                }
                if(!dobrany.d08){
                    val grupy=dobrany.plan()
                    check(grupy.isNotEmpty()){"Brak zgodnego planu odczytu"}
                    plan=grupy
                    val aktywne=mutableListOf<Grupa>()
                    val czasy=mutableMapOf<Int,Int>()
                    val czekajace=grupy.toMutableList()
                    var rozszerzaj=true
                    var licznik=0
                    while(!anulowano.get()){
                        if(czekajace.isNotEmpty()&&rozszerzaj){
                            val g=czekajace.removeAt(0)
                            try{
                                val ack=zapytaj("Rozszerzenie definicja F30"+g.numer,g.definicja())
                                check(g.ack(ack)){"Brak potwierdzenia definicji"}
                                aktywne.add(g)
                            }catch(e:Exception){
                                if(anulowano.get()||aktywne.isEmpty())throw e
                                rozszerzaj=false;stan_grup("Dodatkowa grupa odrzucona: "+(e.message?:"błąd"))
                            }
                        }
                        check(aktywne.isNotEmpty()){"Nie ma aktywnej grupy"}
                        val g=aktywne[licznik++%aktywne.size]
                        try{
                            val w=g.pomiar(zapytaj("Odczyt F30"+g.numer,g.odczyt()))?:error("Nieprawidłowa długość grupy")
                            val st=czasy.put(g.numer,w.czas)
                            if(st!=null&&ProtokolMini.delta_czasu(st,w.czas) in 1..12000){
                                publikuj_grupe(w);status("Odczyt ECU • profil do potwierdzenia")
                            }
                        }catch(e:Exception){
                            if(anulowano.get()||g.numer==0)throw e
                            aktywne.remove(g);rozszerzaj=false;stan_grup("F30"+g.numer+" niedostępna: "+(e.message?:"błąd"))
                        }
                        if(rozszerzaj)stan_grup("Grupy: "+aktywne.size+"/"+grupy.size+" · odczyt eksperymentalny")
                        obsluz_paliwo()
                        Thread.sleep(350)
                    }
                    return@Thread
                }
                check(ProtokolMini.zgodny_ecu(surowe_id)){"Niezgodna identyfikacja D08"}
                // Odczyt zastanej grupy nie nadaje znaczenia jej bajtom. Jest kontrolą łącza.
                val stara_dlugosc=try{
                    val baza=zapytaj("3/5 Kontrola F300 przed definicją",ProtokolMini.odczyt())
                    (baza.size-3).also{log("F300 przed definicją: "+it+" B danych")}
                }catch(e:OdpowiedzUjemna){
                    if(e.nrc!=0x31)throw e
                    log("F300 przed definicją: NRC 31, brak dostępnej grupy");null
                }
                val def=zapytaj("4/5 Definicja dwóch pomiarów F300",ProtokolMini.definicja())
                check(ProtokolMini.zezwol_na_odczyt(def,stara_dlugosc)){"Brak jednoznacznego potwierdzenia definicji: "+ProtokolMini.hex(def)}
                log("ACK definicji: "+ProtokolMini.hex(def)+"; odczyt pozostaje F300")
                status("5/5 Definicja przyjęta — odczyt F300")
                var poprzedni:ProtokolMini.Pomiar?=null
                var nieaktualne=0
                val aktywne_grupy=mutableListOf<Grupa>()
                val ostatnie_grup=mutableMapOf<Int,Int>()
                val oczekujace=GrupyD08.grupy.toMutableList()
                var rozszerzenie_zablokowane=false
                var licznik_podstaw=0
                while(!anulowano.get()){
                    val d=zapytaj("Odczyt F300",ProtokolMini.odczyt())
                    val p=ProtokolMini.pomiar(d)?:error("Definicja potwierdzona "+ProtokolMini.hex(def)+", ale F300 ma "+(d.size-3)+" B zamiast 10 B. Dane: "+ProtokolMini.hex(d))
                    val stary=poprzedni
                    if(stary!=null){
                        val delta=ProtokolMini.delta_czasu(stary.czas,p.czas)
                        if(delta in 1..10000){nieaktualne=0;pomiar(p)}
                        else {
                            log("Próbka wstrzymana: delta zegara ECU "+delta+" ms")
                            if(++nieaktualne>=3)error("F300 odpowiada, ale licznik ECU nie potwierdza świeżych próbek")
                        }
                    }
                    poprzedni=p
                    // Najpierw dwa poprawne podstawowe odczyty. Potem jedna nowa grupa na obieg.
                    if(stary!=null&&nieaktualne==0){
                        licznik_podstaw++
                        if(oczekujace.isNotEmpty()&&!rozszerzenie_zablokowane){
                            val g=oczekujace.removeAt(0)
                            try{
                                val ack=zapytaj("Rozszerzenie definicja F30"+g.numer,g.definicja())
                                check(g.ack(ack)){"Niepotwierdzona definicja"}
                                log("ACK F30"+g.numer+": "+ProtokolMini.hex(ack))
                                aktywne_grupy.add(g)
                            }catch(e:Exception){
                                if(anulowano.get())throw e
                                rozszerzenie_zablokowane=true
                                stan_grup("F30"+g.numer+" niedostępna: "+(e.message?:"błąd")+". F300 nadal odczytywana.")
                            }
                        }
                        if(aktywne_grupy.isNotEmpty()){
                            val g=aktywne_grupy[(licznik_podstaw-1)%aktywne_grupy.size]
                            try{
                                val d2=zapytaj("Odczyt F30"+g.numer,g.odczyt())
                                val w=g.pomiar(d2)?:error("Niezgodna długość F30"+g.numer+": "+(d2.size-3)+" / "+g.dlugosc+" B")
                                val st=ostatnie_grup.put(g.numer,w.czas)
                                if(st!=null&&ProtokolMini.delta_czasu(st,w.czas) in 1..12000)publikuj_grupe(w)
                                if(!rozszerzenie_zablokowane)stan_grup("Grupy dodatkowe: "+aktywne_grupy.size+"/3 · skale do potwierdzenia")
                            }catch(e:Exception){
                                if(anulowano.get())throw e
                                aktywne_grupy.remove(g);rozszerzenie_zablokowane=true
                                stan_grup("F30"+g.numer+" niedostępna: "+(e.message?:"błąd")+". F300 nadal odczytywana.")
                            }
                        }
                    }
                    obsluz_paliwo()
                    Thread.sleep(350)
                }
            }catch(e:Exception){if(!anulowano.get())koniec(etap+": "+(e.message?:"Błąd połączenia"))}
            finally{runCatching{socket?.close()};socket=null}
        }.apply{isDaemon=true;name="BRC-Mini"}
        watek=pracownik;pracownik.start()
    }
}
