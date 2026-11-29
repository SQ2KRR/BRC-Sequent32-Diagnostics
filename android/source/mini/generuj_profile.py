"""Minimalne definicje odczytu z istniejącego archiwum."""
import json, zipfile, pathlib, sys, collections, math, re
root=pathlib.Path(sys.argv[1])
typy={"UBYTE":(1,False),"SBYTE":(1,True),"UWORD":(2,False),"SWORD":(2,True),"ULONG":(4,False),"SLONG":(4,True)}
etykiety={"Commutatore":"Przełącznik LPG","STATUSAlim":"Stan zasilania","P1":"Ciśnienie gazu P1","Map_UI":"Ciśnienie MAP","TH2O":"Temperatura cieczy","TGAS":"Temperatura gazu","LivelloGas":"Sygnał poziomu gazu","TotTonInjB":"Czas wtrysku benzyny","TotTonInjG":"Czas wtrysku gazu","Rpm_UI":"Obroty silnika","LAMBDA1":"Sonda lambda 1","LAMBDA2":"Sonda lambda 2","ALIMVBAT":"Napięcie zasilania ECU","ALIMS":"Napięcie ALIMS","KEY":"Napięcie KEY","DeltaP":"Różnica ciśnień","Timems":"Zegar ECU","DTC_Cnt":"Licznik usterek","EngineStatus":"Stan silnika","PBaro":"Ciśnienie barometryczne","IAT":"Temperatura powietrza"}
priorytet=["ALIMVBAT","TH2O","Rpm_UI","P1","Map_UI","DeltaP","TGAS","TotTonInjB","TotTonInjG","LivelloGas","LAMBDA1","STATUSAlim"]
def pole(p):
    i=p["id_brc"]; n,znak=typy[p["typ_danych"]]; c=p["konwersja"]; a=p["adres_ecu"]; nazwa=p["nazwa"]
    if p["kolejnosc_bajtow"]!="MSB_FIRST" or not 0<a<=0x7fffffff or not 0<=i<=65535:return None
    kw=c["rodzaj"]=="FORM"
    if kw:
        if c["wzor"].replace(" ","")!="(pow(X,2)/1024)-273":return None
        gain,offset=1/1024,-273
    elif c["rodzaj"]=="RAT_FUNC":
        w={k:float(v) for k,v in c["wspolczynniki"].items()}
        if not (w["a"]==w["d"]==w["e"]==0 and w["b"]!=0 and w["f"]!=0):return None
        gain,offset=w["f"]/w["b"],-w["c"]/w["b"]
    else:return None
    if not all(map(math.isfinite,(gain,offset))):return None
    um=p["jednostka"]
    if um=="mV" and nazwa in ("LAMBDA1","LAMBDA2","ALIMVBAT","ALIMS","KEY"):gain/=1000;offset/=1000;um="V"
    return [i,etykiety.get(nazwa,nazwa),a,n,znak,um,gain,offset,kw,nazwa]
with zipfile.ZipFile(root/"BRC_Android_32_1_1_0_540_RC1_Projekt.zip") as z:
    indeksy=[n for n in z.namelist() if n.endswith("/dane540/indeks.json")]
    assert len(indeksy)==1
    indeks=json.loads(z.read(indeksy[0])); assert indeks["wersja_formatu"]==1 and not indeks["transmisja_dozwolona"]
    wynik=[];cache={};stat=collections.Counter()
    for kod,x in sorted(indeks["firmware"].items()):
        sprzet=x["kod_sprzetu"];sha=x["profil_sha256"]
        assert re.fullmatch(r"[A-Z0-9]{14}",kod) and re.fullmatch(r"[A-Z0-9]{8}",sprzet)
        if x["profil_dostepny"] and sha not in cache:
            nazwy=[n for n in z.namelist() if n.endswith("/"+sha+"/pomiary.json")]
            assert len(nazwy)==1
            rekordy=json.loads(z.read(nazwy[0]))["rekordy"]
            kand=[r["dane"]["definicja"] for r in rekordy if r["dane"]["definicja"]["odczyt_mozliwy_po_weryfikacji"]]
            ids=collections.Counter(p["id_brc"] for p in kand)
            pola=[]
            for p in kand:
                v=pole(p) if ids[p["id_brc"]]==1 else None
                if v is not None:pola.append(v)
            pola.sort(key=lambda p:(priorytet.index(p[9]) if p[9] in priorytet else 1000,p[0]))
            cache[sha]=[len(rekordy),len(kand),pola]
        gotowy=bool(x["profil_dostepny"] and x["linia_k"] and x["iso14229"])
        wynik.append([kod,sprzet,x["opis_ecu"],sha if gotowy else None])
        stat["kody"]+=1;stat["z_profilem"]+=gotowy
    assert stat["kody"]==196 and stat["z_profilem"]==139 and len(cache)==111
    for k,hw,opis,sha in wynik:
        if sha:
            pola=cache[sha][2]
            zegar=[p for p in pola if p[9]=="Timems" and p[3]==2 and not p[4] and p[5]=="ms" and p[6]==1 and p[7]==0 and not p[8]]
            if len(zegar)==1 and len(pola)>2:stat["kandydaci"]+=1
    out=root/"mini/app/src/main/assets";out.mkdir(parents=True,exist_ok=True)
    (out/"profile_odczyt.json").write_text(json.dumps({"wersja":1,"firmware":wynik,"profile":cache},ensure_ascii=False,separators=(",",":"),allow_nan=False),encoding="utf-8")
print(dict(stat),"unikalne profile",len(cache))
