package pl.brc.mini
import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.*
import android.view.WindowManager
import android.widget.*

import android.graphics.drawable.GradientDrawable
import android.view.View
import android.text.TextWatcher
import android.text.Editable

class EkranMini:Activity(){
    private var jezyk=Jezyk.PL
    private var motyw=Motyw.SPORT
    private val tlo get()=motyw.tlo
    private val panel get()=motyw.panel
    private val czerwony get()=motyw.akcent
    private val akcent get()=motyw.stan
    private val jasny get()=motyw.tekst
    private val szary get()=motyw.opis
    private val stan_surowy get()=StanSesji.stan
    private var duze_wykresy=false
    private fun tr(s:String)=jezyk.tekst(s)
    private fun ustaw_stan(s:String){StanSesji.komunikat(s);odswiez_stan(SystemClock.elapsedRealtime())}
    private fun odswiez_stan(teraz:Long){val t=tr(Komunikaty.stan(StanSesji.stan_aktualny(teraz)));if(stan.text.toString()!=t)stan.text=t}
    private var szczegoly=false
    private fun dialog()=AlertDialog.Builder(android.view.ContextThemeWrapper(this,if(motyw.jasny)android.R.style.Theme_Material_Light_Dialog_Alert else android.R.style.Theme_Material_Dialog_Alert))
    private fun ustawienia(){
        napis("Ustawienia wyglądu",20,true)
        dodaj(guzik(tr("Język")+"  ·  "+jezyk.nazwa){dialog().setTitle(tr("Wybierz język")).setSingleChoiceItems(Jezyk.entries.map{it.nazwa}.toTypedArray(),jezyk.ordinal){dlg,i->
            jezyk=Jezyk.entries[i];getPreferences(MODE_PRIVATE).edit().putString("jezyk",jezyk.kod).apply();dlg.dismiss();buduj()
        }.setNegativeButton(tr("Anuluj"),null).show()})
        dodaj(guzik(tr("Motyw")+"  ·  "+motyw.nazwa){dialog().setTitle(tr("Wybierz motyw")).setSingleChoiceItems(Motyw.entries.map{it.nazwa}.toTypedArray(),motyw.ordinal){dlg,i->
            motyw=Motyw.entries[i];getPreferences(MODE_PRIVATE).edit().putString("motyw",motyw.name).apply();dlg.dismiss();buduj()
        }.setNegativeButton(tr("Anuluj"),null).show()})
        dodaj(guzik("Własny kokpit"){wybierz_kokpit()})
        dodaj(Switch(this).apply{text=tr("Szczegóły parametrów");setTextColor(jasny);isChecked=szczegoly;setOnCheckedChangeListener{_,b->szczegoly=b;getPreferences(MODE_PRIVATE).edit().putBoolean("szczegoly",b).apply()}})
    }
    private fun wybierz_kokpit(){
        if(pola.isEmpty()){Toast.makeText(this,tr("Wybierz parametry po rozpoznaniu ECU."),Toast.LENGTH_SHORT).show();return}
        val robocze=podstawowe.toMutableSet()
        dialog().setTitle(tr("Wybierz parametry kokpitu")).setMultiChoiceItems(pola.map{tr(it.nazwa)+" · "+it.jednostka}.toTypedArray(),BooleanArray(pola.size){pola[it].id in robocze}){_,i,b->
            if(b)robocze.add(pola[i].id)else robocze.remove(pola[i].id)
        }.setNegativeButton(tr("Anuluj"),null).setNeutralButton(tr("Przywróć domyślne")){_,_->
            podstawowe=profil?.glowne().orEmpty();zapisz_kokpit();pokaz(0)
        }.setPositiveButton(tr("Zastosuj")){_,_->
            podstawowe=podstawowe.filter{it in robocze}+pola.map{it.id}.filter{it in robocze&&it !in podstawowe};zapisz_kokpit();pokaz(0)
        }.show()
    }
    private fun zapisz_kokpit(){ident?.let{getPreferences(MODE_PRIVATE).edit().putString("kokpit_"+it.sprzet+"_"+it.firmware,podstawowe.joinToString(",")).apply()}}
    private lateinit var kolumna:LinearLayout
    private lateinit var stan:TextView
    private lateinit var przycisk:Button
    private lateinit var panel_paliwa:LinearLayout
    private lateinit var przelacznik:PrzelacznikBrc
    private lateinit var opis_paliwa:TextView
    private lateinit var opis_poziomu:TextView
    private var poprzedni_panel:String?=null
    private lateinit var opis_polecenia:TextView
    private fun wybierz_paliwo(){
        if(sesja==null)return
        val id=ident?:return
        if(!PoleceniePaliwa.profil(id))return
        val zadanie=StanPaliwa.zadanie(probka_symbolu(4,"Commutatore",SystemClock.elapsedRealtime())?.raw)?:return
        if(StanSesji.zlec_paliwo(zadanie)){
            poprzedni_panel=null
            odswiez_panel(SystemClock.elapsedRealtime())
        }
    }
    private fun tabliczka():LinearLayout=LinearLayout(this).apply{
        orientation=LinearLayout.VERTICAL
        background=GradientDrawable().apply{setColor(0xFFB91D2B.toInt());cornerRadius=dp(7).toFloat()}
        setPadding(dp(4),dp(4),dp(4),dp(4))
        val pole=LinearLayout(this@EkranMini).apply{
            orientation=LinearLayout.VERTICAL;gravity=android.view.Gravity.CENTER
            background=GradientDrawable().apply{setColor(Color.WHITE);setStroke(dp(1),Color.BLACK);cornerRadius=dp(3).toFloat()}
            setPadding(dp(8),dp(2),dp(8),dp(2))
        }
        pole.addView(etykieta("BRC",22,true,0xFFB91D2B.toInt()).apply{gravity=android.view.Gravity.CENTER;setPadding(0,0,0,0);setTypeface(Typeface.DEFAULT,Typeface.BOLD_ITALIC)})
        pole.addView(etykieta("GAS EQUIPMENT",7,true,Color.BLACK).apply{gravity=android.view.Gravity.CENTER;setPadding(0,0,0,0)})
        addView(pole)
    }
    private fun zbuduj_panel():LinearLayout=LinearLayout(this).apply{
        orientation=LinearLayout.HORIZONTAL;gravity=android.view.Gravity.CENTER_VERTICAL;background=ksztalt(panel,12)
        setPadding(dp(9),dp(4),dp(9),dp(4))
        przelacznik=PrzelacznikBrc(this@EkranMini).apply{setOnClickListener{wybierz_paliwo()}}
        addView(przelacznik,LinearLayout.LayoutParams(dp(106),dp(106)))
        val opisy=LinearLayout(this@EkranMini).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),0,0,0)}
        opis_paliwa=etykieta("—",15,true);opisy.addView(opis_paliwa)
        opis_poziomu=etykieta("—",12,false,szary);opisy.addView(opis_poziomu)
        opis_polecenia=etykieta("",11,false,szary);opisy.addView(opis_polecenia)
        addView(opisy,LinearLayout.LayoutParams(0,-2,1f))
    }
    private fun probka_symbolu(id:Int,symbol:String,teraz:Long):Punkt?{
        if(sesja==null)return null
        val p=profil?.definicje?.singleOrNull{it.pole.id==id&&it.symbol==symbol}?.pole?:return null
        if(p.bajty!=1||p.gain!=1.0||p.offset!=0.0||p.kwadrat)return null
        if(p.znak!=(id==4))return null
        return StanSesji.aktualny(id,teraz)
    }
    private fun odswiez_panel(teraz:Long){
        if(!::panel_paliwa.isInitialized)return
        przycisk.visibility=if(!StanSesji.aktywna)View.VISIBLE else View.GONE
        panel_paliwa.visibility=if(sesja==null)View.GONE else View.VISIBLE
        if(sesja==null){poprzedni_panel=null;return}
        val tekst_polecenia=StanSesji.komunikat_paliwa(teraz)
        val status=StanPaliwa.status(probka_symbolu(5,"STATUSAlim",teraz)?.raw)
        val zadanie=StanPaliwa.zadanie(probka_symbolu(4,"Commutatore",teraz)?.raw)
        val led=StanPaliwa.kontrolki(probka_symbolu(96,"DatiACommutatore",teraz),probka_symbolu(97,"BlinkACommutatore",teraz))
        val mozna=ident?.let{PoleceniePaliwa.profil(it)}==true&&zadanie!=null&&sesja?.polecenie_oczekuje()!=true
        przelacznik.ustaw(status,led,(teraz/500)%2==0L)
        val klucz="$status/$zadanie/$led/$mozna/$tekst_polecenia"
        if(poprzedni_panel==klucz)return
        poprzedni_panel=klucz
        przelacznik.isEnabled=mozna
        przelacznik.contentDescription=tr("Przełącznik LPG")+" · "+tr(if(zadanie==true)"Zażądaj benzyny" else "Zażądaj gazu")
        opis_polecenia.visibility=if(tekst_polecenia.isNotEmpty())View.VISIBLE else View.GONE
        opis_polecenia.text=tr(tekst_polecenia)
        val s=when(status){Paliwo.BENZYNA->"Benzyna";Paliwo.GAZ->"Gaz";Paliwo.PRZELACZANIE->"Przełączanie";else->"Paliwo nieustalone"}
        opis_paliwa.text=tr(s)
        opis_poziomu.text=tr(when{led==null->"Poziom LPG: brak danych";led.rezerwa->"Poziom LPG: rezerwa";else->"Poziom LPG"})
    }
    private lateinit var przewijanie:ScrollView
    private lateinit var zakladki:LinearLayout
    private val sesja get()=StanSesji.polaczenie
    private var generacja_widoku=-1
    private var aktywny=false
    private var ekran=0
    private var filtr=""
    private val historia get()=StanSesji.historia
    private val widoki=mutableMapOf<Int,TextView>()
    private val wykresy=mutableMapOf<Int,WykresKanal>()
    private val wybrane=linkedSetOf<Int>()
    private var profil:ProfilOdczytu?=null
    private var ident:Tozsamosc?=null
    private var pola:List<Pole> = emptyList()
    private var podstawowe:List<Int> = emptyList()
    private lateinit var profil_etykieta:TextView
    private val surowe_widoki=mutableMapOf<Int,TextView>()
    private fun ustaw_profil(id:Tozsamosc,p:ProfilOdczytu?){
        ident=id;profil=p
        pola=p?.pola().orEmpty();podstawowe=p?.glowne().orEmpty()
        getPreferences(MODE_PRIVATE).getString("kokpit_"+id.sprzet+"_"+id.firmware,null)?.let{s->podstawowe=s.split(",").mapNotNull{it.toIntOrNull()}.filter{x->pola.any{it.id==x}}.distinct()}
        pauza_ms=null;zamrozone=emptyMap();wybrane.clear();filtr=""
        val klucz="kanaly_"+id.firmware
        val domyslne=podstawowe.take(3).joinToString(",")
        getPreferences(MODE_PRIVATE).getString(klucz,domyslne).orEmpty().split(",").mapNotNull{it.toIntOrNull()}.filter{x->pola.any{it.id==x}}.take(4).forEach{wybrane.add(it)}
        profil_etykieta.text=id.sprzet+"  •  "+id.firmware
        pokaz(ekran)
    }
    private var okno_ms=30000L
    private var pauza_ms:Long?=null
    private var zamrozone=mapOf<Int,List<Punkt>>()
    private val zegar=Handler(Looper.getMainLooper())
    private val odswiez=object:Runnable{
        override fun run(){
            val teraz=SystemClock.elapsedRealtime()
            synchronizuj()
            odswiez_stan(teraz)
            odswiez_widok(teraz)
            if(aktywny)zegar.postDelayed(this,250)
        }
    }
    private fun synchronizuj(){
        val id=StanSesji.ident;val p=StanSesji.profil
        if(generacja_widoku==StanSesji.generacja&&id==ident&&p===profil)return
        generacja_widoku=StanSesji.generacja
        if(id!=null)ustaw_profil(id,p)
        else{
            ident=null;profil=null;pola=emptyList();podstawowe=emptyList();wybrane.clear()
            pauza_ms=null;zamrozone=emptyMap();filtr=""
            profil_etykieta.text=tr(if(sesja==null)"ECU — oczekiwanie na identyfikację" else "ECU — identyfikacja")
            pokaz(ekran)
        }
    }
    private fun dp(n:Int)=(n*resources.displayMetrics.density).toInt()
    private fun ksztalt(kolor:Int,rog:Int=14)=GradientDrawable().apply{setColor(kolor);cornerRadius=dp(rog).toFloat();if(kolor==panel)setStroke(dp(1),motyw.linia)}
    private fun etykieta(s:String,r:Int,gruby:Boolean=false,barwa:Int=jasny)=TextView(this).apply{
        text=tr(s);textSize=r.toFloat();setTextColor(barwa)
        if(gruby)setTypeface(Typeface.DEFAULT,Typeface.BOLD)
        setPadding(0,dp(4),0,dp(4))
    }
    private fun napis(s:String,r:Int=14,gruby:Boolean=false,barwa:Int=jasny){kolumna.addView(etykieta(s,r,gruby,barwa))}
    private fun guzik(s:String,glowny:Boolean=false,akcja:()->Unit)=Button(this).apply{
        text=tr(s);isAllCaps=false;textSize=14f;setTextColor(if(glowny)motyw.na_akcencie else jasny)
        background=ksztalt(if(glowny)czerwony else panel,10)
        minHeight=dp(46);setPadding(dp(6),dp(8),dp(6),dp(8));setOnClickListener{akcja()}
    }
    private fun dodaj(v:View){kolumna.addView(v,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(10)})}
    override fun onCreate(savedInstanceState:Bundle?){
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val ustaw=getPreferences(MODE_PRIVATE)
        jezyk=Jezyk.z_kodu(ustaw.getString("jezyk",null));motyw=Motyw.z_kodu(ustaw.getString("motyw",null));szczegoly=ustaw.getBoolean("szczegoly",false)
        buduj()
    }
    private fun buduj(){
        window.statusBarColor=tlo;window.navigationBarColor=tlo
        window.decorView.systemUiVisibility=if(motyw.jasny) View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR else 0
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(tlo)}
        val naglowek=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(6),dp(14),dp(5))}
        val belka=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=android.view.Gravity.CENTER_VERTICAL}
        val znak=tabliczka()
        belka.addView(znak)
        val tytul=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(9),0,0,0)}
        tytul.addView(etykieta("ANDROID 32",23,true).apply{setPadding(0,0,0,0)})
        tytul.addView(etykieta(tr("NIEZALEŻNA DIAGNOSTYKA"),10,true,szary).apply{setPadding(0,0,0,0)})
        belka.addView(tytul,LinearLayout.LayoutParams(0,-2,1f));naglowek.addView(belka)
        profil_etykieta=etykieta(ident?.let{it.sprzet+"  •  "+it.firmware}?:tr(if(sesja==null)"ECU — oczekiwanie na identyfikację" else "ECU — identyfikacja"),13,true,akcent)
        naglowek.addView(profil_etykieta)
        stan=etykieta(tr(Komunikaty.stan(stan_surowy)),12,false,szary).apply{minHeight=dp(24)}
        naglowek.addView(stan)
        przycisk=guzik("Wybierz adapter Bluetooth",true){if(sesja==null)wybierz()}
        naglowek.addView(przycisk,LinearLayout.LayoutParams(-1,dp(46)))
        panel_paliwa=zbuduj_panel();poprzedni_panel=null
        naglowek.addView(panel_paliwa,LinearLayout.LayoutParams(-1,-2))
        odswiez_panel(SystemClock.elapsedRealtime())
        root.addView(naglowek)
        przewijanie=ScrollView(this).apply{isFillViewport=true}
        kolumna=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(10),dp(14),dp(12))}
        przewijanie.addView(kolumna)
        root.addView(przewijanie,LinearLayout.LayoutParams(-1,0,1f))
        zakladki=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setPadding(dp(8),dp(6),dp(8),dp(8))}
        root.addView(zakladki)
        setContentView(root)
        // Kanały zostaną dobrane dopiero po identyfikacji ECU.
        pokaz(ekran)
    }
    private fun pokaz(n:Int){
        ekran=n;widoki.clear();surowe_widoki.clear();wykresy.clear();kolumna.removeAllViews();zakladki.removeAllViews()
        listOf("Kokpit","Parametry","Wykresy","Narzędzia").forEachIndexed{i,s->
            zakladki.addView(guzik(s,i==n){pokaz(i)}.apply{textSize=11f;maxLines=2},LinearLayout.LayoutParams(0,dp(48),1f).apply{marginStart=dp(2);marginEnd=dp(2)})
        }
        when(n){
            0->{
                for(wiersz in podstawowe.mapNotNull{id->pola.find{it.id==id}}.chunked(2)){
                    val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
                    for(p in wiersz)r.addView(karta(p,false),LinearLayout.LayoutParams(0,-2,1f).apply{marginEnd=dp(4);marginStart=dp(4)})
                    if(wiersz.size==1)r.addView(View(this),LinearLayout.LayoutParams(0,1,1f))
                    dodaj(r)
                }
            }
            1->{
                val szukaj=EditText(this).apply{hint=tr("Szukaj nazwy lub ID");setSingleLine(true);setText(filtr);setTextColor(jasny);setHintTextColor(szary)}
                dodaj(szukaj)
                val lista=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};dodaj(lista)
                fun odfiltruj(){
                    lista.removeAllViews();widoki.clear();surowe_widoki.clear()
                    val q=filtr.trim()
                    for(p in pola.filter{q.isEmpty()||it.nazwa.contains(q,true)||tr(it.nazwa).contains(q,true)||it.id.toString()==q})
                        lista.addView(karta(p,true),LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(6)})
                    odswiez_widok(SystemClock.elapsedRealtime())
                }
                szukaj.addTextChangedListener(object:TextWatcher{
                    override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
                    override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){filtr=s.toString();odfiltruj()}
                    override fun afterTextChanged(s:Editable?){}
                });odfiltruj()
            }
            2->{
                dodaj(guzik(tr("Wybierz kanały")+" ("+wybrane.size+"/4)",true){wybierz_kanaly()})
                val r=LinearLayout(this)
                r.addView(guzik(if(pauza_ms==null)"Pauza" else "Wznów"){
                    if(pauza_ms==null){val teraz=SystemClock.elapsedRealtime();pauza_ms=teraz;zamrozone=wybrane.associateWith{historia.okno(it,teraz,120000)}}
                    else{pauza_ms=null;zamrozone=emptyMap()};pokaz(2)
                },LinearLayout.LayoutParams(0,dp(46),1f).apply{marginEnd=dp(4)})
                r.addView(guzik("Wyczyść"){historia.wyczysc();pauza_ms=null;zamrozone=emptyMap();pokaz(2)},LinearLayout.LayoutParams(0,dp(46),1f));dodaj(r)
                val okna=LinearLayout(this)
                for(s in listOf(10,30,60,120))okna.addView(guzik("$s s",okno_ms==s*1000L){okno_ms=s*1000L;pokaz(2)},LinearLayout.LayoutParams(0,dp(42),1f).apply{marginEnd=dp(3)})
                dodaj(okna)
                dodaj(guzik(if(duze_wykresy)"Normalny widok" else "Powiększ wykresy"){duze_wykresy=!duze_wykresy;pokaz(2)})
                val kolory=motyw.kanaly()
                wybrane.forEachIndexed{i,id->
                    val p=pola.single{it.id==id}
                    val blok=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;background=ksztalt(panel);setPadding(dp(10),dp(8),dp(10),dp(8))}
                    blok.addView(etykieta(tr(p.nazwa)+" ["+p.jednostka+"]",15,true,kolory[i]))
                    widoki[id]=etykieta("—",20,true).also{blok.addView(it)}
                    val w=WykresKanal(this,kolory[i],motyw.linia,szary,tr("Brak próbek"),jezyk.locale);wykresy[id]=w;blok.addView(w,LinearLayout.LayoutParams(-1,dp(if(duze_wykresy)300 else 160)))
                    dodaj(blok)
                }
                if(wybrane.isEmpty())napis("Wybierz przynajmniej jeden kanał.")
            }
            else->{
                ustawienia()
                napis("Eksport",20,true)
                dodaj(guzik("Kopiuj pomiary CSV"){kopiuj(historia.csv(pola,SystemClock.elapsedRealtime()))})
                dodaj(guzik("Kopiuj raport diagnostyczny"){kopiuj(raport())})
                dodaj(guzik("O programie"){dialog().setTitle("BRC Android 32").setMessage("0.7.6\n\n"+tr("Niezależna aplikacja diagnostyczna, niepowiązana z producentem.")+"\n\n"+tr("Tryb lokalny · brak Internetu, konta i telemetrii")).setPositiveButton("OK",null).show()})

            }
        }
        przewijanie.scrollTo(0,0);odswiez_widok(SystemClock.elapsedRealtime())
    }
    private fun karta(p:Pole,pelna:Boolean):LinearLayout=LinearLayout(this).apply{
        orientation=LinearLayout.VERTICAL;background=ksztalt(panel);setPadding(dp(12),dp(9),dp(12),dp(9))
        val nazwa=etykieta(p.nazwa,if(pelna)14 else 13,false,szary)
        if(!pelna){nazwa.minLines=2;nazwa.maxLines=2}
        addView(nazwa)
        val wartosc=etykieta("—",if(pelna)23 else 25,true)
        wartosc.setSingleLine(true);wartosc.setAutoSizeTextTypeUniformWithConfiguration(13,if(pelna)23 else 25,1,android.util.TypedValue.COMPLEX_UNIT_SP)
        addView(wartosc,LinearLayout.LayoutParams(-1,dp(42)));widoki[p.id]=wartosc
        if(pelna&&szczegoly){
            addView(etykieta("ID "+p.id+" · "+p.jednostka,11,false,szary))
            surowe_widoki[p.id]=etykieta("RAW —",11,false,szary).also{addView(it)}
        }
    }
    private fun format(p:Pole,w:Punkt?):String{
        val v=w?.wartosc?:return "— "+p.jednostka
        val fmt=when(p.jednostka){"rpm","mbar"->"%.0f";"°C","degC"->"%.1f";"V","ms","%"->"%.2f";"-"->if(v==kotlin.math.floor(v))"%.0f" else "%.3f";else->"%.5g"}
        return String.format(jezyk.locale,fmt,v)+" "+p.jednostka
    }
    private fun odswiez_widok(teraz:Long){
        odswiez_panel(teraz)
        val koniec=pauza_ms?:teraz
        for((id,w) in widoki){
            val p=pola.single{it.id==id}
            val probka=if(ekran==2&&pauza_ms!=null)zamrozone[id]?.lastOrNull() else StanSesji.aktualny(id,teraz)
            val s=format(p,probka);if(w.text.toString()!=s)w.text=s
            val raw="RAW "+(probka?.raw?.toString()?:"—");surowe_widoki[id]?.let{if(it.text.toString()!=raw)it.text=raw}
        }
        if(ekran==2)for((id,w) in wykresy){
            val d=if(pauza_ms!=null)zamrozone[id].orEmpty().filter{it.ms in koniec-okno_ms..koniec} else historia.okno(id,koniec,okno_ms)
            w.ustaw(d,koniec,okno_ms)
        }
    }
    private fun wybierz_kanaly(){
        val robocze=wybrane.toMutableSet()
        val lista=pola
        dialog().setTitle(tr("Wybierz maksymalnie 4 kanały"))
            .setMultiChoiceItems(lista.map{tr(it.nazwa)+" · "+it.jednostka}.toTypedArray(),BooleanArray(lista.size){lista[it].id in robocze}){dialog,i,zaznaczony->
                if(zaznaczony&&robocze.size>=4){(dialog as AlertDialog).listView.setItemChecked(i,false);Toast.makeText(this,tr("Maksymalnie 4 kanały"),Toast.LENGTH_SHORT).show()}
                else if(zaznaczony)robocze.add(lista[i].id)else robocze.remove(lista[i].id)
            }.setNegativeButton(tr("Anuluj"),null).setPositiveButton(tr("Zastosuj")){_,_->
                wybrane.clear();wybrane.addAll(robocze);pauza_ms=null;zamrozone=emptyMap()
                ident?.let{getPreferences(MODE_PRIVATE).edit().putString("kanaly_"+it.firmware,wybrane.joinToString(",")).apply()};pokaz(2)
            }.show()
    }
    private fun kopiuj(s:String){
        (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText("BRC Mini",s))
        Toast.makeText(this,tr("Skopiowano"),Toast.LENGTH_SHORT).show()
    }
    private fun raport()=StanSesji.raport()
    override fun onStart(){
        super.onStart();aktywny=true;StanSesji.log_ekranu("Activity onStart");synchronizuj();zegar.post(odswiez)
    }
    override fun onStop(){
        aktywny=false;zegar.removeCallbacks(odswiez);StanSesji.log_ekranu("Activity onStop");super.onStop()
    }
    @Suppress("DEPRECATION")
    override fun onBackPressed(){
        StanSesji.zakoncz("Rozłączono")
        stopService(Intent(this,UslugaEcu::class.java))
        finishAndRemoveTask()
    }
    override fun onDestroy(){
        zegar.removeCallbacks(odswiez);StanSesji.log_ekranu("Activity onDestroy; finishing="+isFinishing)
        super.onDestroy()
    }
    @SuppressLint("MissingPermission")
    private fun wybierz(){
        if(Build.VERSION.SDK_INT>=31&&checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT),7);return
        }
        val a=getSystemService(BluetoothManager::class.java)?.adapter
        if(a==null||!a.isEnabled){ustaw_stan("Włącz Bluetooth w ustawieniach telefonu");return}
        val lista=a.bondedDevices.sortedBy{it.name?:it.address}
        if(lista.isEmpty()){ustaw_stan("Najpierw sparuj swój adapter Bluetooth w ustawieniach telefonu");return}
        dialog().setTitle(tr("Wybierz adapter")).setItems(lista.map{it.name?:it.address}.toTypedArray()){_,i->polacz(lista[i])}.show()
    }
    override fun onRequestPermissionsResult(r:Int,p:Array<out String>,g:IntArray){
        super.onRequestPermissionsResult(r,p,g)
        if(r==7){if(g.firstOrNull()==PackageManager.PERMISSION_GRANTED)wybierz()else ustaw_stan("Brak uprawnienia Bluetooth")}
    }
    private fun polacz(d:BluetoothDevice){
        if(!aktywny||StanSesji.aktywna)return
        ustaw_stan("Łączenie Bluetooth…")
        try{
            startForegroundService(Intent(this,UslugaEcu::class.java).putExtra(UslugaEcu.URZADZENIE,d))
        }catch(e:Exception){ustaw_stan("Nie udało się połączyć")}
    }
}
